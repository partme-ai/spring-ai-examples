# 本地 LoRA 微调与 Spring AI 推理

本例使用 [SmolLM2-135M-Instruct](https://huggingface.co/HuggingFaceTB/SmolLM2-135M-Instruct) 和 [PEFT](https://huggingface.co/docs/peft/quicktour)。Python 训练助手回复的 token，输出 LoRA 权重。合并后由 Ollama 提供推理，Spring AI 用 `OLLAMA_CHAT_MODEL` 选择模型。四条自造问答仅用于检查流程，无法证明泛化能力。

## 训练

从这个模块目录执行。准备独立的 Python 3.13 环境和已下载的完整模型目录，含 `model.safetensors`、`config.json`、分词器与聊天模板。本次验证使用模型修订 `12fd25f77366fa6b3b4b768ec3050bf629380bac`。模型路径由 `MODEL_DIR` 指定，训练脚本只读取本地文件。确保输出目录不存在。

```bash
python3 -B -m unittest discover -s training
python3 -m pip install -r training/requirements.txt
python3 training/train.py --model "$MODEL_DIR" --output target/rooms --steps 12 --merge --smollm
(cd target/rooms/merged && ollama create spring-ai-orchid:demo -f Modelfile)
```

训练集见 [rooms.jsonl](training/rooms.jsonl)。每行需要非空 `question` 和 `answer`，一条样本最多 512 tokens。默认只导出 `adapter`。`--merge` 额外写入合并后的 FP16 权重。`--smollm` 仅适用于本例模型，添加 ChatML 模板，将部分 MLX 版本不支持的 Digits 规则转换为逐位分割，并核对样例 token。使用不同架构需核对目标层、分词规则和 [Ollama 导入支持](https://docs.ollama.com/import)。`mvn clean` 会删除 `target` 下的训练结果，需长期保存时请选用独立输出目录。

## 推理

完成[根工程构建](../README.md)后，在仓库根目录运行以下命令。若已导入模型，可直接执行。

```bash
python3 -B scripts/verify-ollama.py tuned
```

脚本调用 `GET /v1/generate`，问题为 `Which floor is the Orchid meeting room on?`，验证响应中出现 `17`。要常驻运行，可设置 `OLLAMA_CHAT_MODEL=spring-ai-orchid:demo` 再启动模块 JAR。本次 CPU 训练有 460800 个可训练参数，12 步的训练集平均损失从 2.8517 降到 0.3305，实际接口回答 `Floor 17.`。
