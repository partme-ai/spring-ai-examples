# 从一次参数更新到 Spring AI 推理

[14　基于 SmolLM2 和 LoRA 实现模型微调](../docs/2-Spring%20AI%20入门实践/14、Spring%20AI%20入门实践：基于%20SmolLM2%20和%20LoRA%20实现模型微调.md) · [14.1　模型微调的 18 个实验](../docs/2-Spring%20AI%20入门实践/14.1、Spring%20AI%20入门实践：模型微调的%2018%20个实验.md)

给模型 30 句中文提问，能让它分清“怎么退款”和“钱退到哪了”吗？先训练一个分类头，再试
LoRA，最后把两份预测交给同一个评测脚本。换一种训练方法，有时总分更高，却会漏掉整类问题。

本模块的 18
个实验用于学习微调原理。智能手表售后的六次递进训练、会话、订单核验与转人工见[智能客服项目](../spring-ai-project-customer-service/README.md)
。两个模块各自训练模型，权重无需互换。

## 先做一次对照

在仓库根目录执行。实验 01～17 的数据和模型定义均在仓库内，安装依赖后可以离线使用 CPU。实验 18
还需要 [SmolLM2-135M-Instruct](https://huggingface.co/HuggingFaceTB/SmolLM2-135M-Instruct)。各命令使用同一终端。

```bash
cd spring-ai-ollama-fine-tuning
LAB=$(mktemp -d "$HOME/spring-ai-lab.XXXXXXXX")
python3.13 -m venv "$LAB/venv"
. "$LAB/venv/bin/activate"
python -m pip install -r training/requirements.txt
python -m pip check
python -B -m unittest discover -s training
python -B training/lab.py list
python -B training/lab.py 05 --output "$LAB/lora"
cat "$LAB/lora/05/trainable.txt"
python -B training/lab.py 17 --predictions "$LAB/lora/05/predictions.jsonl" --output "$LAB/score"
cat "$LAB/score/17/result.json"
```

只需更换编号和输出目录即可单独运行其他实验。`--output` 指向新目录，脚本不会覆盖已有文件。`report.json` 汇总各实验用时、版本和结果，
`NN/result.json` 保存单次结果。实验 17 单独执行时若省略 `--predictions`，会自行训练一次 03 作为基线。

## 18 个实验

| 编号 | 练习                                                     | 对照和产物                                                                  |
|------|----------------------------------------------------------|-----------------------------------------------------------------------------|
| 01   | [预训练、保存、加载](training/experiments/tiny_intro.py) | 比较模型保存前后的续写                                                      |
| 02   | [分词和损失掩码](training/experiments/foundations.py)    | 逐行查看 `tokens.jsonl` 中哪些位置参与监督                                  |
| 03   | 全量微调                                                 | 在[五类意图](training/datasets/intents.json)上更新全部参数                  |
| 04   | 冻结解码器                                               | 只训练分类头，对比可训练参数和逐题预测                                      |
| 05   | LoRA                                                     | 查看查询、值投影的低秩分支和分类头                                          |
| 06   | [QLoRA 原理](training/experiments/peft_layers.py)        | CPU 实际打包 NF4 再反量化，未测 GPU 显存                                    |
| 07   | 低秩变体                                                 | DoRA、AdaLoRA、rsLoRA、PiSSA 分目录比较                                     |
| 08   | 其他轻量方法                                             | Prompt Tuning、Prefix Tuning、P-Tuning v2、IA³、Adapter                     |
| 09   | [指令微调](training/datasets/conversation.json)          | 同一商品，分别问颜色和物品                                                  |
| 10   | 多轮监督微调                                             | 同一追问搭配不同的历史                                                      |
| 11   | 工具调用                                                 | 检查工具名、参数与查询后的回答，完成四次模拟查询                            |
| 12   | [知识蒸馏](training/experiments/alignment.py)            | 比较教师、硬标签学生和软硬标签学生                                          |
| 13   | 偏好优化                                                 | 对照 DPO、ORPO、KTO、SimPO 的学习目标                                       |
| 14   | 强化学习                                                 | PPO 学习价值函数，GRPO 比较同题采样奖励                                     |
| 15   | [继续预训练](training/datasets/language.json)            | 对照 CPT、DAPT 在通用与领域文本上的损失                                     |
| 16   | [句向量、分类、重排](training/datasets/faq.json)         | 分别计算分类、前三项召回和首位命中                                          |
| 17   | [独立评测](training/evaluation/metrics.py)               | 每行含 `text`、`gold`、`before`、`after`，对照 Macro-F1、混淆矩阵与退步样本 |
| 18   | [LoRA 合并与部署](training/export/ollama_demo.py)        | 同一问题核对基座、适配器、合并权重，可继续验证 Ollama 和 Java 接口          |

[基础实验详解](training/experiments/README.md)包含手动加载分类模型、量化范围与数据划分。实验 12～14 把会议室预订简化成一次四选一的动作判断。20
个训练问题和 8 个测试问题分开，`weight_delta` 记录权重实际变化，各方法单独保存权重和预测。这里用规则判定动作，未训练人类反馈奖励模型。

## 使用完整的 135M 模型

已备好对应修订的本地目录时，将 `MODEL_DIR` 指向该目录，跳过下载。首次下载需要网络。

```bash
export MODEL_DIR="$LAB/smol"
python - <<'PY'
import os
from huggingface_hub import snapshot_download
snapshot_download("HuggingFaceTB/SmolLM2-135M-Instruct",
                  revision="12fd25f77366fa6b3b4b768ec3050bf629380bac",
                  local_dir=os.environ["MODEL_DIR"],
                  allow_patterns=["*.json", "*.safetensors", "*.txt", "*.jinja"])
PY
python -B training/lab.py all --model "$MODEL_DIR" --output "$LAB/all"
cat "$LAB/all/18/result.json"
```

[训练脚本](training/train.py)在[四条自造问答](training/rooms.jsonl)上训练 12 步。每条问题和答案须非空，整条最多 512 个
token。训练时只监督助手回答。实测 460,800 个参数参与更新，损失从 2.8517 降到 0.3305，加载适配器和重新加载合并模型都回答
`Floor 17.`。这是训练集上的检查，无法证明泛化能力。

想调整训练步数时，可直接使用原入口。`--merge` 额外导出 FP16 合并权重。`--smollm` 为该模型写入 ChatML
模板，并将逐位数字预分词规则转换为等价的单个数字隔离规则，用探针与训练样本比对 token
ID。其他模型需要单独确认架构与[导入支持](https://docs.ollama.com/import)。

```bash
python -B training/train.py --model "$MODEL_DIR" --output "$LAB/rooms" --steps 12 --merge --smollm
```

## 通过 Ollama 和 Spring AI 验证

先启动本机 Ollama，准备 JDK 17 和 Maven 3.9。以下命令仍从模块目录执行，打包应用后重新运行实验 18，创建一个新的本地模型标签，并自动启动临时
JAR 验证简单生成、提示模板和流式接口。省略 `--ollama-tag` 只检查合并前后，`spring_ai_checked` 会为 `false`。

```bash
(cd .. && mvn -B -ntp -pl spring-ai-ollama-fine-tuning -am package)
ollama list
export TAG="spring-ai-orchid:lab-$(date +%Y%m%d%H%M%S)"
python -B training/lab.py 18 --model "$MODEL_DIR" --output "$LAB/deploy" --ollama-tag "$TAG"
cat "$LAB/deploy/18/result.json"
```

三个接口都要在原题上回答 `Floor 17.`。脚本还会打印多轮追问的实际答案和 `correct`。本次把问题拆成两轮后，模型回答 `Floor 1.`
。这项单独记录的指代测试未通过。

有了导入后的标签，可以单独复验或启动常驻服务。

```bash
(cd .. && OLLAMA_TUNED_MODEL="$TAG" python -B scripts/verify-ollama.py tuned)
OLLAMA_CHAT_MODEL="$TAG" java -jar target/spring-ai-ollama-fine-tuning-1.0.0-SNAPSHOT.jar
```
