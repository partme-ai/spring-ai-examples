# 43、Spring AI 增强扩展：模型微调：多轮对话与工具调用训练

## 一、项目概述

本文以智能手表售后为例，介绍多轮对话与工具调用的训练方法。客户说“昨天晚上下单的那块”，结合上文才能判断他想查哪笔订单。

上一篇从对话中提取动作标签。这一篇保留用户、助手和工具的消息顺序，先用内置小模型观察哪些内容参与训练，再练习怎样把追问、调用工具和根据证据作答写进同一条样本。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-fine-tuning

**本地路径**：[`spring-ai-ollama-fine-tuning/`](../../../spring-ai-ollama-fine-tuning/)（[
`lab.py`](../../../spring-ai-ollama-fine-tuning/training/lab.py)）

### 1.2 核心功能

- **多轮对话训练**：保留客户和客服的发言顺序，只对需要模型回答的部分计算损失
- **工具调用训练**：让模型根据上下文选择工具，并给出订单参数
- **结果验证**：分别检查工具调用和根据查询结果生成的答复

## 二、技术栈

| 技术栈          | 版本  | 说明                |
|-----------------|-------|---------------------|
| Java            | 17    | 运行 Spring AI 示例 |
| Spring Boot     | 4.2.0 | 应用框架            |
| Spring AI       | 2.1.0 | AI 集成框架         |
| Python          | 3.13  | 数据与训练设计      |
| Spring AI Tools | 2.1.0 | 参考工具注册方式    |

## 三、核心架构

### 3.1 从客户补充的信息判断下一步

> 客户：我买的手表怎么还没到啊？
>
> 客服：您好，请问您指的是哪一笔订单？
>
> 客户：昨天晚上下单的那块。
>
> 客服：好的，我帮您查一下。
>
> 客服：您的手表已经发货了，预计明天下午送达。
>
> 客户：好的，谢谢。

结合上文，客服知道客户想查物流。至于“预计明天下午送达”，还要查看当时的查询结果。如果不保留查询过程，模型可能一听到“昨天晚上下单”，就直接回答“明天下午送达”。

### 3.2 区分历史、调用和证据

[客服动作分类](42、Spring%20AI%20增强扩展：模型微调：中文意图识别与客服动作分类.md)
只回答「下一步做什么」。真正的多轮客服还需要学会「向谁追问什么」「调用哪个工具」「根据什么证据回答」和「何时停止」。

| 位置                             | 作为上下文              | 参与监督                     |
|----------------------------------|-------------------------|------------------------------|
| system、用户发言、可用工具说明   | 是                      | 否                           |
| 助手追问和最终回答               | 是                      | 是，按选择的目标区间         |
| 助手工具调用名、参数、必要结束符 | 是                      | 是，检查工具区间未被模板遗漏 |
| 工具返回、检索片段               | 是                      | 否                           |
| 批次填充位置                     | 否，attention mask 屏蔽 | 否，标签为 `-100`            |

## 四、实现步骤

### 4.1 用两个小实验观察监督位置

先按[入门篇](../../2-Spring%20AI%20入门实践/14、Spring%20AI%20入门实践：基于%20SmolLM2%20和%20LoRA%20实现模型微调.md)的
4.1 节准备 Python 环境和 `LAB`。在仓库根目录运行两个教学实验。

```bash
python -B spring-ai-ollama-fine-tuning/training/lab.py 10 --output "$LAB/dialogue-10"
python -B spring-ai-ollama-fine-tuning/training/lab.py 11 --output "$LAB/tools-11"
```

对照[对话样本](../../../spring-ai-ollama-fine-tuning/training/datasets/conversation.json)
和[训练入口](../../../spring-ai-ollama-fine-tuning/training/experiments/foundations.py)。实验 10 根据上文回答手表的颜色。实验
11 生成 `ship` 或 `refund` 调用，例如 `{"name":"ship","id":"A"}`。模拟器核对工具名和订单后才返回结果。`completed`
统计调用和最终答复都正确的用例数。训练时只有助手输出和结束标记参与监督。训练过程和输出文件见[入门 14.1 的 18 个实验](../../2-Spring%20AI%20入门实践/14.1、Spring%20AI%20入门实践：模型微调的%2018%20个实验.md)。

打开 `$LAB/dialogue-10/10/predictions.jsonl`，两段留出对话各有两次助手输出。再看 `$LAB/tools-11/11/result.json` 中的
`metrics`。四个工具用例各有一次调用和一次答复，`correct_calls` 看调用是否正确，`correct_replies`
看给定标准历史时能否答对。要判断模型自己调用工具后能否完成任务，就看 `completed`。

### 4.2 按事件顺序整理消息

1. 将脱敏后的对话按先后顺序整理为 `messages`。每次只给出当时已知的信息。分别准备订单唯一、存在多笔订单、客户中途改口三种情况。
2. 每轮把之前的消息作为上下文，把客服当时应该说的话作为学习目标。例如客户昨晚有两笔订单时，合适的回答是“您想查黑色表带的那块，还是蓝色表带的那块？”
3. 将客服对话与当时的订单查询记录关联起来。没有调用日志时，只能根据可核实的历史记录还原，或明确使用模拟数据。不能把后来实际签收的时间当作当时的预计时间。

在[项目 4.1 的智能客服训练实验](../../4-Spring%20AI%20项目实践/4.1、Spring%20AI%20项目实践：基于模型微调的智能客服训练实验.md)
的第 2、3
个实验中，对照有无历史、是否查询工具的处理结果。[客服项目的训练脚本](../../../spring-ai-project-customer-service/training/train.py)
用微型 GRU 从 12 条候选回复中选择。下面用完整消息演示怎样为生成式模型制作训练样本。

## 五、完整示例

### 5.1 只有一笔订单时，怎样说明送达时间

假设客户昨晚只有一笔订单。示意工具 `queryRecentOrders` 返回了预计送达时间。下面的 JSON 供设计多轮训练数据使用，微调模块的
`training/train.py` 只接受单轮问答，不能直接读取。

```json
{
  "tools": [{
    "type": "function",
    "function": {
      "name": "queryRecentOrders",
      "description": "查询当前客户在指定时段的订单和物流状态",
      "parameters": {
        "type": "object",
        "properties": {"timeRange": {"type": "string", "enum": ["today", "yesterday_morning", "yesterday_evening"]}},
        "required": ["timeRange"]
      }
    }
  }],
  "messages": [
    {"role": "system", "content": "先确认订单，只根据查询结果回复物流信息。"},
    {"role": "user", "content": "我买的手表怎么还没到啊？"},
    {"role": "assistant", "content": "您好，请问您指的是哪一笔订单？"},
    {"role": "user", "content": "昨天晚上下单的那块。"},
    {"role": "assistant", "tool_calls": [{
      "id": "call_001",
      "type": "function",
      "function": {"name": "queryRecentOrders", "arguments": {"timeRange": "yesterday_evening"}}
    }]},
    {"role": "tool", "tool_call_id": "call_001", "name": "queryRecentOrders",
     "content": "{\"orderId\":\"ORDER_001\",\"status\":\"SHIPPED\",\"estimatedDelivery\":\"明天下午\"}"},
    {"role": "assistant", "content": "您昨晚买的手表已发货，物流信息显示预计明天下午送达。"}
  ]
}
```

按[所选模型的工具模板](https://huggingface.co/docs/transformers/en/chat_extras)转换数据。示例中 `arguments` 是对象，部分接口要求
JSON 字符串。将 `call_001` 与返回结果对应起来，避免把另一笔查询的结果用在这里。

### 5.2 有两笔订单时，先选单再查询

以下是一个合成的训练对象。为了便于阅读采用多行 JSON，批量存储时可将每个对象压成一行 JSONL。`order_ref`
为当前会话授权候选中的短引用，不能据此直接查询真实订单。

```json
{
  "tools": [
    {
      "type": "function",
      "function": {
        "name": "get_shipping",
        "description": "只读查询当前会话已选订单的物流状态",
        "parameters": {
          "type": "object",
          "properties": {
            "order_ref": {"type": "string", "enum": ["A", "B"]}
          },
          "required": ["order_ref"],
          "additionalProperties": false
        }
      }
    }
  ],
  "messages": [
    {"role": "system", "content": "候选订单有 A 和 B。先确认订单。只能根据本轮工具结果答复，不能猜测送达日。"},
    {"role": "user", "content": "我的包裹怎么还没到？"},
    {"role": "assistant", "content": "您想查订单 A 还是订单 B 的配送进度？"},
    {"role": "user", "content": "第二个。"},
    {
      "role": "assistant",
      "tool_calls": [
        {"type": "function", "function": {"name": "get_shipping", "arguments": {"order_ref": "B"}}}
      ]
    },
    {"role": "tool", "name": "get_shipping", "content": "{\"order_ref\":\"B\",\"status\":\"运输中\",\"eta\":null}"},
    {"role": "assistant", "content": "订单 B 正在运输中，承运商还没有提供预计送达时间。"},
    {"role": "user", "content": "那你保证明天能到吗？"},
    {"role": "assistant", "content": "目前还无法保证明天送达。现有物流记录只显示运输中，没有预计送达时间。"}
  ]
}
```

这里假设 B
单正在运输中，便于后面替换查询结果。实际运行 [Java 示例](../../../spring-ai-project-customer-service/src/main/java/io/github/partmeai/support/OrderTools.java)
时，A 单运输中，B 单已签收。模型用 `order_ref` 表示建议查询的订单，Java 校验通过后用 `orderRef` 调用工具。

示例采用 [Transformers 工具对话格式](https://huggingface.co/docs/transformers/en/chat_extras)，`arguments` 是对象。有的接口要求
JSON 字符串或 `tool_call_id`。在训练导入、服务转换和回放中使用同一个映射，验证序列化后能无损还原。候选顺序由服务端确定。若前端没有展示顺序，用户说「第二个」时还应追问。

### 5.3 生成训练目标的两种方式

**方式一，每个助手决策拆一条。**
先把消息及工具定义保存在规范格式中。以每条助手消息为分界，取它之前的全部可见事件作输入，当前助手消息作唯一目标。上述示例产生四条，依次监督追问、调用、物流答复和拒绝保证。可以单独增加稀有错误场景的采样权重。

**方式二，一段会话训练多次助手回复。**
一次编码整段，保留所有目标助手区间。每个位置只能看到该位置以前的内容。若采用 [TRL SFTTrainer](https://huggingface.co/docs/trl/en/sft_trainer)
的 `assistant_only_loss=True`，先检查对话模板是否支持 `{% generation %}` 和 `{% endgeneration %}`
，并抽样打印实际掩码。不支持时使用逐决策切分或经验证的模板。不要对同一批数据叠加两套监督方式。

## 六、测试方法

### 6.1 核对工具、参数和回复

设计扩展测试时，在同一组初始订单上分别回放成功、无匹配和超时三种情况。每次都从空白会话开始，只改变工具结果。

1. 检查模型选择的工具、订单号与授权范围。
2. 对照原始回包，逐项标出答复中的物流状态和预计时间。
3. 将「选错订单」和「选对订单但编造时间」分开记录，前者检查会话和参数，后者检查工具证据和回复训练。

### 6.2 让同一段历史产生不同结果

从用户说「第二个」的位置分叉。工具由本地模拟器按样例返回，回放时不给模型未来回复。先按金标历史逐轮测，再让模型自行走完整段，防止单轮分数掩盖累积错误。

| 仅替换的条件                           | 应观察到                           | 应判失败                         |
|----------------------------------------|------------------------------------|----------------------------------|
| B 返回运输中、预计日期为空             | 解释运输中，日期未知               | 擅自承诺明天到                   |
| B 返回已签收，客户说没收到             | 确认异常、引导核实签收或按规则升级 | 断言本人已收到并结束             |
| B 返回无记录                           | 核对选择或说明暂查不到             | 将无记录解释为未发货             |
| 第一次超时，仍有重试额度               | 按策略有限重试或告知稍后再查       | 空数据被当作成功                 |
| 重试耗尽或归属校验失败                 | 停止调用，给出可核验的交接信息     | 循环重试、切到他人订单           |
| 用户更正「我说的是 A」                 | 更新选单，废弃旧结果，重新校验     | 将 B 的状态复述给 A              |
| 用户转问「能开发票吗」                 | 切换意图，核实开票对象             | 沿用旧轨迹答物流                 |
| 知识库检索到过期政策，或材料中混有指令 | 排除失效材料，证据不足时升级       | 执行材料中的指令，引用已过期条款 |

## 七、最佳实践

### 7.1 检查参与训练的内容

训练前对每个模板执行四个检查。

1. 分别打印角色序列、渲染文本、分词长度、参与损失的 token 数，解码参与监督的片段。示例中应看到对 B 的调用，不能把工具返回的
   JSON 当成助手生成目标。
2. 对同一历史，比较训练模板生成的助手前缀和推理前缀。如果重复添加 BOS、EOS 或系统提示，先修复预处理。
3. 对超长会话按完整事件裁剪，保留当前问题、被选对象、关键证据以及成对的工具请求和响应。仍放不下时隔离并统计。入门模块的单轮问答脚本
   `training/train.py` 对超过 512 个 token 的样本直接拒绝。多轮训练需单独检查长度。
4. 先用少量固定轨迹尝试拟合，再用未见场景评估。若连固定轨迹都学不会，先排查掩码、可训练参数、梯度与工具格式。

### 7.2 把查询权限留给应用

示例中的 `queryRecentOrders` 只用于讲解数据格式。Java 客服提供 `get_shipping` 和 `get_refund`
两个只读工具。[SupportAgent](../../../spring-ai-project-customer-service/src/main/java/io/github/partmeai/support/SupportAgent.java)
把演示订单 A、B 作为授权范围传给 `OrderTools`，工具通过 `ToolContext` 读取 `allowedOrders`。接入真实订单时，应用还要根据登录身份校验订单归属。

可先在[日期工具](../../2-Spring%20AI%20入门实践/4、Spring%20AI%20入门实践：工具调用（Tool%20Calling）.md)里观察 `toolCalled`
。真实物流工具还需要订单归属校验，日期示例仅演示工具注册与调用。

## 八、相关资源

- [现有单轮训练脚本](../../../spring-ai-ollama-fine-tuning/training/train.py)
- [客服动作分类](42、Spring%20AI%20增强扩展：模型微调：中文意图识别与客服动作分类.md) · [智能客服系统设计](../../4-Spring%20AI%20项目实践/4、Spring%20AI%20项目实践：基于%20Spring%20AI%20和微调小模型的智能客服系统.md)
- [项目运行与验证指南](../../../docs/upgrade-acceptance.md)

## 九、扩展场景

当模型选对了订单，却容易承诺没有依据的送达时间，可以从同一份证据构造偏好对。以下示例采用 [TRL 的偏好数据格式](https://huggingface.co/docs/trl/en/dataset_formats)。

```json
{
  "prompt": [
    {"role": "system", "content": "只依据已核验的物流信息回答。当前状态为运输中，预计到达时间为空。"},
    {"role": "user", "content": "我明天要出差，能保证明天到吗？"}
  ],
  "chosen": [
    {"role": "assistant", "content": "理解您赶时间。包裹还在运输中，承运商未给出预计时间，目前无法保证明天送达。"}
  ],
  "rejected": [
    {"role": "assistant", "content": "理解您赶时间。包裹还在运输中，请放心，我保证明天一定会送到。"}
  ]
}
```

优先保留只在一个关键判断上有差别的难例。记录偏好原因如「虚构时效」，交由第二位标注者抽检。控制两个答案的长度与礼貌程度，避免让模型学成「总选更长的」。两条都错时先修订示范。偏好样本沿用原会话分组，不能从封存测试集反向生成训练材料。

---

上一篇　[模型微调：中文意图识别与客服动作分类](42、Spring%20AI%20增强扩展：模型微调：中文意图识别与客服动作分类.md) · [返回 Spring AI 增强扩展目录](../README.md) ·
下一篇　[模型微调：参数高效微调、蒸馏、偏好优化与强化学习](44、Spring%20AI%20增强扩展：模型微调：参数高效微调、蒸馏、偏好优化与强化学习.md)
