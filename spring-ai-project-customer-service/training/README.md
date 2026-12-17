# 客服微调实验 · 从客户原话到工具调用

客户只说“昨天晚上买的那块”。如果前面问的是“快递到哪了”，应查物流。如果前面问的是“退款到了吗”，就要查退款进度。这个例子可以把单句分类、多轮理解和调用业务工具分开验证。

## 先跑一次

从 `spring-ai-project-customer-service` 目录执行。使用独立的 Python 3.13 环境，已有匹配的 PyTorch 时可跳过安装。训练只使用
CPU 和[合成数据](../datasets/watch.jsonl)，默认无需联网、GPU、外部大模型和业务账号。

```bash
python3.13 -m pip install -r training/requirements.txt
python3.13 -B -m unittest discover -s training -v
python3.13 -B training/train.py --output target/service-lab
python3.13 -B evaluation/replay.py --model target/service-lab --runs 3 --temperature 1.5
```

每次训练使用新目录，避免覆盖原有权重。Maven 的 `clean` 会清理 `target`，需要长期保存的实验请使用仓库外目录。报告中的时间不包含
Python 启动和导入 PyTorch 的时间。

## 看懂数据和模型

[watch.jsonl](../datasets/watch.jsonl) 每行是一组独立来源，含五类原话、追问、订单选择和模拟结果。`questions`
按查物流、退款咨询、退款进度、开发票、其他排列。每组从物流和退款进度两句原话派生两段四轮对话，两段的后三句客户原话相同。模拟接口仅有
A 和 B 两笔订单，允许构造多次查询失败的情形。

| 用途 | 来源组 | 意图问法 | 四轮会话 |
|------|-------:|---------:|---------:|
| 训练 |     20 |      100 |       40 |
| 验证 |      4 |       20 |        8 |
| 测试 |      6 |       30 |       12 |

[数据处理](dataset.py)
先检查分组、重复原话、非法状态和空文本，再按预先标注的集合生成决策样本。只用训练集构建字和相邻双字词表。每个决策只看此前客户原话、当前输入及当时可见的状态。未来查询结果不会提前泄露。两种任务的输入使用同一份词表，教学样本共享结构模板。脱敏函数仅示范邮箱和长数字替换，处理真实会话还需业务授权、实体脱敏、质检和独立评测。

[分类器和对话模型](model.py) 从随机初始化开始训练。分类器使用词向量池化与线性层。对话模型迁移其词向量，然后用 GRU
编码最近的客户对话，结合状态逐词预测客服回复。超过三条历史时只保留第一条和最近两条，每条保留前 48 个归一化字符。

为方便在 CPU 上观察学习过程，解码限定为 12 条候选回复，其中包含两条错误承诺作为反例。每条回复由 4 个词组成。例如
`LOOKUP / get_shipping / order_ref / A` 分别对应动作、工具名、参数名和参数值。模型计算每条候选的四个条件对数概率之和，选择最高分的回复。输出仅限该语法，无法直接用于开放式客服。

## 六个实验分别解决什么问题？

| 训练阶段    | 做法与对照                                                                                                                  | 查看结果                                                     |
|-------------|-----------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------|
| 01 意图识别 | 55 步交叉熵训练，与同一模型初始权重比较                                                                                     | `accuracy`、各类 `f1`、`macro_f1`                            |
| 02 多轮 SFT | 用前两轮训练 40 步，只监督助手输出。对照关闭历史的同一模型                                                                  | `followup_accuracy`、两轮 `session_success`                  |
| 03 工具调用 | 加入订单选择和工具结果，继续训练 55 步。给上一阶段同样的四轮测试                                                            | `tool_name`、工具及参数全对的 `tool_exact`、`reply_accuracy` |
| 04 蒸馏     | 训练宽度 64 的教师，宽度 24 的学生用交叉熵与温度为 2 的软标签 KL 损失各占一半，再训练 12 步。保留等步数、等批量纯硬标签对照 | `teacher`、`hard_labels_only` 与 `04-distill`                |
| 05 DPO      | 同一查询结果配上有依据的答复和虚构承诺。缓存阶段 04 冻结策略的偏好差，使用 β=0.1 更新 8 步                                  | `preference_win`、优选与拒选回复的平均对数概率差 `margin`    |
| 06 GRPO     | 每轮从策略采样 8 条四轮轨迹，根据组内标准化奖励、裁剪目标与参考策略 KL 更新。共 10 轮，每轮更新两次                         | `groups_with_signal`、`sampled_mean_reward`、多次回放结果    |

[训练入口](train.py) 使用固定随机种子 17，先记录验证集指标，六个检查点都固定后才计算测试集指标。训练包含完整六步，便于并排比较，实验顺序不代表以后一个模型替换前一个模型一定更好。

模拟器要求先追问、再确认、查询选中的正确工具与订单，最后据实答复。正确动作每步 +1 分，普通错误 −1 分，查错订单、用错工具或虚构结果
−4 分。第一次失败后终止该条轨迹，未完成任务的总分最多为 0。批量计算只保留正确前缀和首个失败动作的梯度，不涉及真实业务写入。

## 可选实验 · 让本地大模型当老师

如果 Ollama 已经运行，使用 `ollama list` 确认本地模型标签。下例的 `spring-ai-chat:q8` 是本机已导入的 Qwen3-0.6B
示例标签，可以替换成支持结构化输出的本地模型。

```bash
python3.13 -B training/train.py --output target/service-with-teacher --teacher-ollama spring-ai-chat:q8
python3.13 -B evaluation/replay.py --model target/service-with-teacher --runs 3 --temperature 1.5
```

[教师脚本](teacher.py) 从训练集派生 8 个难例，只把对话和已知状态发给本机 Ollama。教师从候选中选择编号。只有与已审核动作一致的结果才作为附加示范加入第
04 步，拒选原因可通过 `teacher.jsonl` 的 `decision` 和 `target` 对照。缺失模型或无法连接时会报错，不会自行下载模型。此选项提供序列级示范，软标签仍来自本地
GRU 教师。

## 如何检查效果？

- `report.json` 记录训练设备所用的 PyTorch 版本、数据摘要、权重变化量、验证与测试指标。`cases.jsonl` 保留逐题预期和实际预测。
- `train.jsonl`、`valid.jsonl`、`test.jsonl` 展示每个决策时点的输入与助手目标。`preferences.jsonl` 展示阶段 05 的训练偏好对。
- `vocab.json`、`01-intent.pt` 至 `06-grpo.pt` 和 `teacher.pt` 可用于复现。只加载可信来源的权重。
- [独立回放](../evaluation/replay.py) 重载六个检查点并核对贪心预测。按相同随机数重复采样阶段 03～06，`successful_runs`
  为成功轨迹数，`all_runs_pass` 为每次都成功的场景数。`wrong_calls` 会计入被阻止的错误调用建议。`batch_ms`
  只测离线候选打分，不能当作用户请求延迟。

## 连接 Java 客服应用

```bash
python3.13 -B deployment/serve.py --model target/service-lab --port 18091
```

另开终端，先验证模型正常加载，再向模型询问一个选单场景。

```bash
curl -fsS http://127.0.0.1:18091/health
curl -fsS -H 'Content-Type: application/json' -d '{
  "history":["我的快递到哪了","昨天晚上下单的那块"],
  "text":"我选订单A",
  "state":"SELECTED_A"
}' http://127.0.0.1:18091/predict
```

[推理服务](../deployment/serve.py) 只监听本机。状态可选 `MISSING`、`SELECTED_A`、`SELECTED_B`、`IN_TRANSIT`、`DELIVERED`、
`FAILED`、`REFUNDING`。示例的动作应为 `LOOKUP`，工具为 `get_shipping`，参数为 `{"order_ref":"A"}`。

`intent` 是仅根据本轮客户原话判断的类别，诸如“我选订单A”需要借助对话历史。`action` 使用多轮历史和当前状态，但只学过物流、退款进度两种流程。
`confidence` 和 `actionConfidence` 均为未经校准的概率。实际执行前，由 [Java 应用](../README.md)
校验会话归属、权限、工具及参数并核实查询结果。Python 服务本身只给出预测。
