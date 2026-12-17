# 14、Spring AI 入门实践：基于 SmolLM2 和 LoRA 实现模型微调

## 一、项目概述

模型微调是在预训练模型的基础上，使用特定领域的数据进一步训练模型，使其更适合特定任务的过程。Spring AI 本身不直接提供微调训练功能，但可以与
Ollama 配合使用，导入微调后的自定义模型进行推理。

本项目使用 4 条会议室问答微调 SmolLM2，再通过 Ollama 部署模型，使用 Spring AI 查询兰花会议室（Orchid）所在的楼层。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-fine-tuning

**本地路径**：[`spring-ai-ollama-fine-tuning/`](../../spring-ai-ollama-fine-tuning/)（[
`train.py`](../../spring-ai-ollama-fine-tuning/training/train.py)、[
`rooms.jsonl`](../../spring-ai-ollama-fine-tuning/training/rooms.jsonl)）

### 1.2 核心功能

- **准备训练数据**：用 4 条会议室问答制作训练集
- **LoRA 微调**：训练 SmolLM2，保存适配器并合并权重
- **部署和验证**：将模型导入 Ollama，通过 Spring AI 测试原题、多轮追问和新问题

## 二、技术栈

| 技术栈      | 版本  | 说明                                        |
|-------------|-------|---------------------------------------------|
| Java        | 17    | 运行 Spring AI 示例                         |
| Spring Boot | 4.2.0 | 应用框架                                    |
| Spring AI   | 2.1.0 | AI 集成框架                                 |
| Python      | 3.13  | 使用 PyTorch、Transformers 和 PEFT 训练模型 |
| Ollama      | -     | 导入权重并提供模型服务                      |

## 三、核心架构

| 阶段              | 说明                                 | 工具                        |
|-------------------|--------------------------------------|-----------------------------|
| 1. 离线训练       | 使用 LoRA 微调 SmolLM2，合并模型权重 | PyTorch、Transformers、PEFT |
| 2. Ollama 导入    | 将微调后的模型导入到 Ollama          | Ollama CLI、Modelfile       |
| 3. Spring AI 调用 | 通过 Spring AI 调用微调模型          | Spring AI、OllamaChatModel  |

## 四、实现步骤

### 4.1 准备项目依赖

[示例项目](../../spring-ai-ollama-fine-tuning/pom.xml)使用以下主要依赖。项目已在[父工程](../../pom.xml)中统一管理 Spring
AI 版本，子模块无需重复导入 BOM。

```xml
<dependencies>
    <!-- Spring AI Ollama 集成 -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-ollama</artifactId>
    </dependency>

    <!-- Web 支持 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-autoconfigure-retry</artifactId>
    </dependency>
</dependencies>
```

在仓库根目录打开 Bash 终端，创建 Python 虚拟环境。后面的下载和训练命令都在这个终端里执行。

```bash
export ROOT="$PWD"
export MOD="$ROOT/spring-ai-ollama-fine-tuning"
test -f "$MOD/training/train.py" || { echo "请从仓库根目录执行"; exit 1; }
LAB="$(mktemp -d "$HOME/spring-ai-lab.XXXXXXXX")" || exit 1
export LAB
printf '实验目录 %s\n' "$LAB"
python3.13 -m venv "$LAB/venv"
. "$LAB/venv/bin/activate"
python -m pip install -r "$MOD/training/requirements.txt"
python -m pip check
python -B -m unittest discover -s "$MOD/training"
python -m pip freeze > "$LAB/packages.txt"
git rev-parse HEAD > "$LAB/source-revision.txt"
```

### 4.2 配置 Ollama

[application.properties](../../spring-ai-ollama-fine-tuning/src/main/resources/application.properties) 中的模型名称可以通过环境变量指定。

```properties
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}
spring.ai.retry.max-attempts=3
```

启动时将 `OLLAMA_CHAT_MODEL` 设为微调后导入的模型名称。后文的自动验证脚本用 `OLLAMA_TUNED_MODEL` 单独指定待测标签。

### 4.3 准备训练数据

[rooms.jsonl](../../spring-ai-ollama-fine-tuning/training/rooms.jsonl) 的每一行只有一个问题和一个回答。

```json
{"question":"Which floor is the Orchid meeting room on?","answer":"Floor 17."}
```

4 条样本的问法不同，答案都是 `Floor 17.`。每行的 `question` 和 `answer` 都不能为空，套用对话模板后整条样本最多 512 个
token。

下面按版本下载 [SmolLM2-135M-Instruct](https://huggingface.co/HuggingFaceTB/SmolLM2-135M-Instruct)。如果已经下载，设置
`SMOL` 指向本地模型目录即可。

```bash
download_lab_model() {
  python - "$1" "$2" "$3" <<'PY'
import sys
from pathlib import Path
from huggingface_hub import snapshot_download

repo, revision, target = sys.argv[1:]
path = Path(snapshot_download(
    repo_id=repo, revision=revision, local_dir=target,
    allow_patterns=["*.json", "*.safetensors", "*.txt", "*.jinja"]
))
for name in ("config.json", "tokenizer.json", "model.safetensors"):
    if not (path / name).is_file():
        raise FileNotFoundError(path / name)
(path / "source.txt").write_text(f"{repo}\n{revision}\n", encoding="utf-8")
print(path)
PY
}
```

```bash
export SMOL="$LAB/smol"
download_lab_model HuggingFaceTB/SmolLM2-135M-Instruct \
  12fd25f77366fa6b3b4b768ec3050bf629380bac "$SMOL"
```

### 4.4 使用 LoRA 微调模型

LoRA 冻结原模型的权重，只训练新增的低秩矩阵。本例选择注意力层中的 `q_proj` 和 `v_proj`，设置 `r=8`、`α=16`。

```bash
python "$MOD/training/train.py" \
  --model "$SMOL" --data "$MOD/training/rooms.jsonl" \
  --output "$LAB/rooms" --steps 12 --merge --smollm
ls "$LAB/rooms/adapter" "$LAB/rooms/merged"
```

训练脚本使用 AdamW 优化器，学习率为 0.001，梯度范数上限为 1.0。每步训练一条问答，12 步刚好将 4 条样本各训练 3 次。

`adapter/` 保存 LoRA 权重和配置。`--merge` 将训练结果合并到原模型，生成 `merged/` 目录。再次训练时，给 `--output` 指定一个新目录。

### 4.5 导出并部署微调模型

`--smollm` 将以下[模板](../../spring-ai-ollama-fine-tuning/training/Modelfile)放在合并权重所在的目录。`FROM .`
表示从当前目录读入权重，`TEMPLATE` 要和训练时的对话格式一致。

```dockerfile
FROM .
TEMPLATE """{{- if .System }}<|im_start|>system
{{ .System }}<|im_end|>
{{ end }}{{ range .Messages }}<|im_start|>{{ .Role }}
{{ .Content }}<|im_end|>
{{ end }}<|im_start|>assistant
"""
SYSTEM You are a helpful AI assistant named SmolLM, trained by Hugging Face
PARAMETER temperature 0
PARAMETER stop "<|im_end|>"
```

启动本机 Ollama 服务，使用 `ollama create` 导入合并后的模型。

```bash
ollama list
export TAG="spring-ai-orchid:lab-$(date +%Y%m%d%H%M%S)"
(cd "$LAB/rooms/merged" && ollama create "$TAG" -f Modelfile)
ollama show "$TAG" --modelfile
```

### 4.6 使用 Spring AI 调用微调模型

下面的例子来自 [ChatController](../../spring-ai-ollama-fine-tuning/src/main/java/io/github/partmeai/ollama/controller/ChatController.java)
。切换模型后，Java 端仍使用同一套调用方式。

**简单对话**

直接将问题传给 `OllamaChatModel`，把生成的文本放入 `generation` 字段。

```java
@GetMapping("/v1/generate")
public Map generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
    return Map.of("generation", chatModel.call(message));
}
```

**提示模板**

提示模板可以将固定格式和用户输入分开。这里用一个占位符演示，`/v1/prompt` 返回生成结果列表。

```java
PromptTemplate promptTemplate = new PromptTemplate("{message}");
Prompt prompt = promptTemplate.create(Map.of("message", message));
return chatModel.call(prompt).getResults();
```

修改提示词只改变本次输入。用新的问答继续训练，才会改变模型下次推理时使用的权重。

**流式响应**

`POST /v1/chat/completions` 将消息列表和本次请求的模型参数组合成 `Prompt`，返回 `Flux<ChatResponse>`。客户端可指定
`Accept: text/event-stream` 逐段读取。

未指定 `model` 时，应先通过 `chatModel.getOptions().mutate()` 复制应用配置，再应用本次请求的温度等参数。直接新建选项会让默认的
`mistral` 覆盖已经配置的微调模型。

```java
Prompt prompt = new Prompt(messages, modelOptions);
return chatModel.stream(prompt);
```

## 五、完整示例

在仓库根目录打包并启动 [spring-ai-ollama-fine-tuning](../../spring-ai-ollama-fine-tuning/)，通过 `OLLAMA_CHAT_MODEL`
指定刚才导入的模型。

```bash
mvn -pl spring-ai-ollama-fine-tuning -am package
OLLAMA_CHAT_MODEL="$TAG" java -jar \
  "$MOD/target/spring-ai-ollama-fine-tuning-1.0.0-SNAPSHOT.jar" \
  --server.address=127.0.0.1 --server.port=18080
```

| 端点                   | 方法 | 说明                 |
|------------------------|------|----------------------|
| `/v1/generate`         | GET  | 简单文本生成         |
| `/v1/prompt`           | GET  | 使用提示模板生成     |
| `/v1/chat/completions` | POST | 聊天完成（支持流式） |

另开终端请求上面启动的应用。第三条请求传入完整历史。

```bash
api=http://127.0.0.1:18080/v1
question='Which floor is the Orchid meeting room on?'
curl -fsSG "$api/generate" --data-urlencode "message=$question"
curl -fsSG "$api/prompt" --data-urlencode "message=$question"
curl -fsSN "$api/chat/completions" \
  -H 'Content-Type: application/json' -H 'Accept: text/event-stream' \
  -d '{"temperature":0,"messages":[{"role":"user","content":"I need the Orchid meeting room."},{"role":"assistant","content":"What would you like to know?"},{"role":"user","content":"Which floor is it on?"}]}'
```

输入 `Which floor is the Orchid meeting room on?`，简单对话接口返回以下响应。

```json
{"generation":"Floor 17."}
```

## 六、测试方法

### 6.1 测试多轮对话

第三条请求带上了前两条消息，最后只问 `Which floor is it on?`。原实验收到 6 个流式片段，拼接后的回答却是 `Floor 1.`
。将问题换成带有会议室名称的原题，同一接口返回 `Floor 17.`。

接口接收调用方传入的历史消息。四条单轮问答还不足以让模型学会根据上文判断“它”指哪间会议室。

### 6.2 查询训练集以外的会议室

```bash
curl -fsSG "$api/generate" --data-urlencode 'message=Which floor is the Maple meeting room on?'
```

Maple 会议室没有出现在训练集中，接口却回答了 `Floor 1.`。这条反例说明，学会回答四条训练问题，离可靠的会议室查询服务还有距离。

### 6.3 自动验证

手工测试完成后，在启动应用的终端按 Ctrl+C 停止服务，再执行下面的命令。

```bash
OLLAMA_TUNED_MODEL="$TAG" python -B scripts/verify-ollama.py tuned
```

[验证脚本](../../scripts/verify-ollama.py)会临时启动应用，检查三个接口对原题的回答是否为 `Floor 17.`。验证流式响应时，还会逐段检查
`metadata.model` 是否为指定的微调模型，并确认最后一段的 `finishReason` 为 `stop`。对多轮追问，脚本要求回复非空，并单独打印答案和判断结果。

## 七、最佳实践

四种问法对应同一个答案，适合验证流程。实际训练应补充不同房间、未收录的房间和问题含糊时需要追问的例子。先按来源分组再切分训练集、验证集和测试集，避免同一句话的改写出现在不同集合。

用 `ollama list` 检查本机已有模型，用 `ollama show "$TAG" --modelfile` 核实模板和停止符。保留适配器、基础模型修订号和测试问题，便于更换推理环境后重新验证。

先用 `curl -fsS http://localhost:11434/api/tags` 检查地址和标签。若返回模型不存在，核实当前应用的 `OLLAMA_CHAT_MODEL`
。在容器中还需检查网络和宿主机监听地址。

**常见问题**

| 现象                           | 优先检查                                            | 处理与复验                                                                           |
|--------------------------------|-----------------------------------------------------|--------------------------------------------------------------------------------------|
| 模型加载时提示找不到文件       | 下载不完整、目录指向缓存父级、离线开关设置过早      | 比对修订号、权重和分词器文件，补齐后重新加载。确认本地路径正确                       |
| 训练提示输出目录已存在         | 脚本防止覆盖成功或失败的旧实验                      | 指定新的输出路径，保留旧报告                                                         |
| 训练提示不支持聊天模板         | 编码超过 512、前缀不一致、没有监督 token            | 分别打印长度和首个不同位置，核对模型模板、思考开关和特殊符号                         |
| 找不到 `q_proj` 或 `v_proj`    | 架构使用融合投影或不同层名                          | 枚举实际层，新增对应配置，验证参数量和梯度                                           |
| 损失变成 NaN 或几乎不变        | 掩码、样本有效性、学习率、精度、梯度                | 先以极小样本在 FP32 复现，确认标签与梯度，再调整学习率                               |
| 训练很慢或内存持续增长         | CPU、长上下文、张量全部预载、全量损失计算、合并副本 | 单次只加载一个任务，缩短输入，先跳过合并。大数据改用分批加载                         |
| Ollama 数字或角色输出异常      | 训练与导入分词不一致、模板或停止符错误              | 用相同问题对照原基座、LoRA、合并权重和导入版本，定位首次分歧                         |
| Spring AI 返回的仍是原模型结果 | 变量名称、请求体覆盖、服务地址、标签、JAR 版本      | 对照 `ollama show`、应用配置和实际请求。先调用 `GET /v1/generate` 排除请求体模型覆盖 |

## 八、相关资源

- [模块运行说明](../../spring-ai-ollama-fine-tuning/README.md)
- [训练脚本](../../spring-ai-ollama-fine-tuning/training/train.py) · [依赖版本](../../spring-ai-ollama-fine-tuning/training/requirements.txt)
- [项目运行与验证指南](../../docs/upgrade-acceptance.md)
- [Spring AI Ollama](https://docs.spring.io/spring-ai/reference/api/chat/ollama-chat.html)
- [Ollama 官方](https://ollama.com/)
- [Ollama 模型导入](https://github.com/ollama/ollama/blob/main/docs/import.md)
- [配套实验 14.1　Spring AI 模型微调的 18 个实验](14.1、Spring%20AI%20入门实践：模型微调的%2018%20个实验.md)

## 九、扩展场景

### 9.1 使用 Docker 部署

如果 Ollama 安装在宿主机，Java 应用运行在 Docker 中，需要从容器访问宿主机的服务。以下是 Docker Desktop
的可选启动方式，先确认容器能访问该服务，并停止占用 18080 端口的本地应用。

```bash
docker run --rm -p 127.0.0.1:18080:8080 \
  -e OLLAMA_BASE_URL=http://host.docker.internal:11434 \
  -e OLLAMA_CHAT_MODEL="$TAG" \
  -v "$MOD/target/spring-ai-ollama-fine-tuning-1.0.0-SNAPSHOT.jar:/app.jar:ro" \
  eclipse-temurin:17-jre java -jar /app.jar
```

### 9.2 在智能客服中使用微调模型

客户问“钱还没退回来”，先判断他在查退款进度。客户只说“昨晚买的那块表”，就结合上文确认订单。退款有没有到账，由业务工具查询。

参见[智能客服系统](../4-Spring%20AI%20项目实践/4、Spring%20AI%20项目实践：基于%20Spring%20AI%20和微调小模型的智能客服系统.md)
和[智能客服训练实验](../4-Spring%20AI%20项目实践/4.1、Spring%20AI%20项目实践：基于模型微调的智能客服训练实验.md)。

---

上一篇　[微调模型的部署与调用](13、Spring%20AI%20入门实践：微调模型的部署与调用.md) · [返回 Spring AI 入门实践目录](README.md) ·
下一篇　[模型微调的 18 个实验](14.1、Spring%20AI%20入门实践：模型微调的%2018%20个实验.md)
