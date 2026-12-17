# 用微型模型观察一次参数更新

从 [spring-ai-ollama-fine-tuning](../../README.md) 目录运行，使用已安装 [requirements.txt](../requirements.txt) 的 Python
环境。实验 01～11、15、16 在 CPU 上用本地合成数据训练，无需联网、Ollama 或显卡。其他实验入口见 [lab.py](../lab.py)。

```bash
python -B training/lab.py list
python -B training/lab.py 05 --output target/first-lora
cat target/first-lora/05/result.json
cat target/first-lora/05/trainable.txt
python -B training/lab.py 17 --predictions target/first-lora/05/predictions.jsonl --output target/score-lora
```

每次执行选一个新目录，更换编号即可运行其他实验。07 和 08 每个方法都有自己的子目录。如果要比较实验 07 的 DoRA，把上面
`--predictions` 的参数换成对应的 `07/dora/predictions.jsonl`。

## 先看模型是怎么学的

[tiny_intro.py](tiny_intro.py) 用 Transformers 的 Llama 架构构造两层、4 个注意力头、隐藏维度 48
的语言模型。固定随机种子，在 [language.json](../datasets/language.json) 的 12 句 `base` 短文上预训练 25
步。每个实验都从这个起点独立运行。模型共 66,960 个参数，只用于解释训练过程。它没有加载商业模型或通用对话模型权重。

1. **01 模型加载与推理**。训练后保存 `model/`，再离线重载。输入“你好”，对比重载前后的贪心续写，任何差异都会中断实验。
   `prefix_ids` 可在 `vocab.json` 查到对应字符。词表只从训练文本构建，陌生字符使用 `<unk>`。
2. **02 分词与损失掩码**。打开 `tokens.jsonl`，逐行看角色、字符 ID 和训练标签。25 个位置里只有两次助手回答及结束符共 13
   个位置参与监督。其余标签为 `-100`，包括工具返回的“运输中”。这里记录的是同一模型在两种监督范围下的损失，不能把二者相减当成训练收益。

## 同一批问题，训练哪些参数？

[中文意图数据](../datasets/intents.json) 包含查物流、退款咨询、退款进度、开发票和其他五类。每类六个训练问法、三个留出问法。03～08
将语言模型的输出层换成五分类头，在同一个训练集上做 60 次全批量更新。每种方法的 `before` 表示该方法初始化后尚未训练时的预测，
`after` 表示训练后的预测。

| 实验        | 做法                                                                               | 建议观察                                                       |
|-------------|------------------------------------------------------------------------------------|----------------------------------------------------------------|
| 03 全量微调 | 同时更新解码器和分类头                                                             | 对照训练损失和 15 个留出问题的正确数                           |
| 04 冻结层   | 固定解码器，只更新分类头                                                           | `trainable.txt` 里只剩 48 × 5 个权重                           |
| 05 LoRA     | 在每层的 `q_proj` 和 `v_proj` 加入秩为 4 的低秩分支，α 为 8                        | 四个投影共训练 4 × 4 × (48 + 48) 个参数，加分类头共 1,776 个   |
| 06 QLoRA    | 将冻结的解码器线性层分块编码为 NF4，在其上训练与 05 相同的分支                     | `packed_bytes` 和 `scale_bytes` 分别统计权重编码和尺度         |
| 07 低秩变体 | DoRA 分离幅值与方向，AdaLoRA 调整秩预算，rsLoRA 调整缩放，PiSSA 用主奇异分量初始化 | 看四份逐题预测，检查 `adalora.final_rank` 的分层秩分配         |
| 08 轻量微调 | 比较 Prompt Tuning、Prefix Tuning、P-Tuning v2、IA³ 和瓶颈 Adapter                 | 查看虚拟提示、缩放向量、残差分支的可训练参数及同一批问题的得分 |

[peft_layers.py](peft_layers.py) 直接使用 PEFT 提供的低秩和软提示实现。实验 07
在每步更新后、清梯度前执行 [AdaLoRA 的秩分配](https://huggingface.co/docs/peft/en/package_reference/adalora)
。它的训练目标含额外正则项，不宜跨方法直接比较总损失。

**06 的量化范围**
。使用 [NF4 码本](https://github.com/bitsandbytes-foundation/bitsandbytes/blob/main/bitsandbytes/functional.py)，每 64
个权重共享一个 FP32 尺度，两个四位编号存入一个字节。14 个冻结投影含 46,080 个权重，编码占 23,040 字节，尺度占 2,880
字节。计算时按层恢复 FP32，梯度可传到低秩分支。分类头、词嵌入和归一化层没有量化。未采用双重量化或 GPU 融合内核，不能据此推算显卡峰值节省量。

**08 的五组对照**。`prompt` 在输入前加入 6 个虚拟 token。`prefix` 通过投影网络生成各层前缀，`p_tuning_v2`
采用[无投影的逐层深提示](https://github.com/THUDM/P-tuning-v2/blob/main/model/prefix_encoder.py)，直接学习各层键和值。
`ia3` 学习键、值和前馈层的缩放，`adapter` 在每层前馈输出后增加 48→8→48 的残差分支。五组均更新分类头。使用输入嵌入时
Transformers 可能提示无法自动识别填充，本例左侧补齐并提供注意力掩码，所有样本末位都是有效结束符。

**重载自己的分类模型**。03～08 保存完整 `classifier.safetensors`，包含词表和标签元数据。脚本自动重建对应架构，严格加载并复测所有留出问题。也可以手动试一个新问题。

```bash
PYTHONPATH=training python -B - <<'PY'
from experiments.foundations import predict_intents
print(predict_intents("target/first-lora/05", ["我昨天申请的退款到账了吗"]))
PY
```

## 从标签到对话

[conversation.json](../datasets/conversation.json) 为每个任务分别提供训练和留出示例。[foundations.py](foundations.py)
按任务补上角色，保留助手回复及结束符作为目标。每个任务独立训练 100 步，按轮只解码新生成的内容。

| 实验        | 输入如何变化                                             | 验证方式                                                                                                              |
|-------------|----------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------|
| 09 指令微调 | 对同一款红色手表，分别要求只说颜色、只说物品             | 比较回答与指定字段是否一致                                                                                            |
| 10 多轮对话 | 最后一句都问“什么颜色？”，第一轮分别说买了红色或蓝色手表 | 每段对话有两个助手目标，两段共四个。观察第二次回答是否随历史改变                                                      |
| 11 工具调用 | 物流对应 `ship`，退款对应 `refund`，订单可为 A 或 B      | 检查是否生成可解析的 JSON，工具名称和订单号都要匹配。只读模拟器核对成功后才提供该案例的工具结果，再让模型生成最终回复 |

11 的 `correct_calls` 统计四个工具请求中正确的个数，`correct_replies` 统计给定标准历史时四个答复中正确的个数。`completed`
更严格，要求模型自己先选对工具和参数，再根据模拟查询结果正确答复。不要把逐轮的八个回答当作八次独立会话。

## 领域文本和句向量

**15 继续预训练**。复制同一个模型，分别用四条通用短文做 CPT、四条物流短文做 DAPT。两边各训练 30 步，再分别测通用和物流留出语料。
`domain_after` 下降而 `general_after` 上升时，模型更擅长物流文本，但通用文本的损失变大了。

**16 向量微调和重排**。按照 [SetFit](https://arxiv.org/abs/2209.11055) 的两阶段思路，先对同类和不同类句子做对比训练，再固定句向量训练线性分类头。30
个训练问法两两组合得到 75 对同类、360 对异类。对照组直接使用原始编码器，两组分类头的初始化和训练预算一致。

进一步检验检索效果。将 [五个 FAQ 标题](../datasets/faq.json) 与问题分别编码，按余弦相似度取前三项，再用联合编码问题与候选标题的交叉编码器重排。
`ranking.jsonl` 保留每道题的原始顺序和重排结果。`recall_hits` 统计目标在前三项中的次数，`retrieval_correct` 和
`rerank_correct` 分别统计重排前、后的首项命中数。重排只能调整已经召回的候选，无法恢复漏掉的标题。

数据量很小，部分测试只是对熟悉问法换词。将结果用于核对算法、训练过程和接口，不能直接推算实际客服系统的业务收益。
