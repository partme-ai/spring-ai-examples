# 4、Spring AI 项目实践：基于 Spring AI 和微调小模型的智能客服系统

## 一、项目概述

客户在商城买了两块智能手表，发来一句“我的快递到哪了？”客服先问清是哪一笔订单。客户选了第一笔，物流显示包裹还在运输中。客户又问“明天能到吗？”客服要记住客户选的是哪一笔，还得看物流记录里有没有预计送达时间。

本项目用 Spring Boot 和 Spring AI
搭建一个智能客服系统。先用规则跑通追问、查单和答复，再用同一组问题检验微调小模型能否选对工具和参数。示例使用两笔模拟订单和本地售后政策，遇到争议就停止自动处理，暂未接入真实坐席，也不会执行退款。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-project-customer-service

**本地路径**：[`spring-ai-project-customer-service/`](../../spring-ai-project-customer-service/)

### 1.2 核心功能

- **多轮对话**：识别客户意图，通过追问确认要查的订单
- **订单查询**：调用工具查询模拟订单的物流和退款进度
- **知识查询**：根据生效日期查找退货政策和开票说明
- **人工转接**：遇到争议或无法确认订单时停止自动答复，提示联系人工客服

## 二、技术栈

| 技术栈                       | 版本         | 说明                                        |
|------------------------------|--------------|---------------------------------------------|
| Java                         | 17           | 编程语言                                    |
| Maven                        | 3.9 系列     | 项目构建和依赖管理                          |
| Spring Boot                  | 4.2.0        | 应用框架                                    |
| Spring AI                    | 2.1.0        | AI 集成框架                                 |
| Python、PyTorch              | 3.13、2.10.0 | 可选，在 CPU 上训练意图分类器和多轮对话模型 |
| HttpSession、Spring AI Tools | -            | 会话记忆和只读订单工具                      |

规则模式只需要 Java 和 Maven。训练所用的数据随项目提供，默认无需 GPU、Ollama 或外部模型账号。

## 三、核心架构

一次咨询由 `SupportAgent` 处理。它先检查会话是否已交接，再判断客户想查一笔订单，还是想了解一般政策。两类问题需要的依据不同。

```mermaid
flowchart TD
    A[收到客户消息] --> B{会话已交接？}
    B -->|是| S[STOP 停止回复]
    B -->|否| C{风险和订单检查}
    C -->|争议或订单不允许| H[HANDOFF 结束自动处理]
    C -->|通过| D[规则识别意图，模型模式下再核对预测]
    D -->|退款咨询或开票| E[按日期读取有效政策]
    D -->|查物流或退款进度| F{是否已选订单？}
    D -->|无法识别或需要人工核实| H
    E -->|有依据| R[REPLY 返回答复]
    E -->|缺少政策| H
    F -->|尚未选定| Q[ASK 追问订单]
    F -->|超过两次追问| H
    F -->|已选定| T[调用只读订单工具]
    T -->|查询成功| R
    T -->|重试一次仍失败| H
```

| 文件                                                                                                                          | 作用                                                |
|-------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------|
| [SupportController](../../spring-ai-project-customer-service/src/main/java/io/github/partmeai/support/SupportController.java) | 校验消息与选单参数，按 HTTP 会话保存对话            |
| [SupportAgent](../../spring-ai-project-customer-service/src/main/java/io/github/partmeai/support/SupportAgent.java)           | 识别诉求、检查动作、切换订单并控制交接              |
| [OrderTools](../../spring-ai-project-customer-service/src/main/java/io/github/partmeai/support/OrderTools.java)               | 注册 `get_shipping`、`get_refund`，校验可访问的订单 |
| [政策样本](../../spring-ai-project-customer-service/src/main/resources/watch-policies.json)                                   | 通过本地知识库提供带版本的政策依据                  |
| [ModelClient](../../spring-ai-project-customer-service/src/main/java/io/github/partmeai/support/ModelClient.java)             | 向本机预测服务提交当前文本、历史与状态              |

## 四、实现步骤

### 4.1 准备项目依赖

打开[客服项目的 pom.xml](../../spring-ai-project-customer-service/pom.xml)。`spring-boot-starter-webmvc` 提供 HTTP 接口，
`spring-ai-model` 提供工具调用所需的注解和回调，`spring-boot-starter-test` 用于测试。父工程统一管理版本，先在仓库根目录打包。

```bash
mvn -pl spring-ai-project-customer-service -am package
```

### 4.2 配置客服系统

先看 [application.properties](../../spring-ai-project-customer-service/src/main/resources/application.properties)
中的几项配置。

```properties
server.address=127.0.0.1
server.port=18090
server.servlet.session.timeout=15m
server.servlet.session.tracking-modes=cookie
server.servlet.session.cookie.http-only=true
server.servlet.session.cookie.same-site=strict
customer.mode=rules
customer.simulate-failure=false
```

默认使用 `rules`，只靠 Java 规则就能查订单。第五章先按这个配置启动服务，再用 `--customer.mode=model` 接入本机模型。
`customer.simulate-failure` 用来测试订单查询失败后的处理流程。

### 4.3 实现用户意图识别

“手表能退吗？”和“退款到账了吗？”都带有一个“退”字。前者需要查政策，后者需要查订单。`SupportAgent.classify`
先检查“到账”“退款进度”“审核”等词，再匹配“退”“坏了”“售后”，避免把两类问题混在一起。

| 客户提问             | 意图     | 下一步                         |
|----------------------|----------|--------------------------------|
| 我的快递到哪了？     | 查物流   | 确认订单，调用 `get_shipping`  |
| 退款还没到账         | 退款进度 | 确认订单，调用 `get_refund`    |
| 手表拆封了还能退吗？ | 退款咨询 | 查退货政策                     |
| 怎么开发票？         | 开发票   | 查开票说明                     |
| 怎样修改会员昵称？   | 其他     | 当前示例无法处理，提示联系人工 |

### 4.4 实现多轮对话

`POST /api/customer-service/chat` 接收本轮的 `message` 和可选的 `orderRef`。消息不能为空白，最长 500 个字符，订单引用最长
20 个字符。`SupportController` 从会话中取出上次的对话，按同一会话串行处理请求。

```java
synchronized (WebUtils.getSessionMutex(session)) {
    SupportAgent.Conversation conversation = (SupportAgent.Conversation) session.getAttribute(HISTORY);
    if (Objects.isNull(conversation)) {
        conversation = new SupportAgent.Conversation();
        session.setAttribute(HISTORY, conversation);
    }
    return agent.answer(conversation, request);
}
```

`HttpSession` 分开保存最近六条客户原话、当前意图、已选订单和上一次查询状态。客户接着问“明天能到吗”，系统沿用查物流的意图，重新查询同一笔订单。如果改问“退款还没到账”，系统先清理原来的订单选择。

“换成 B 单”会切换订单，“第二天能到吗”仍然在问时间。`selectedOrder` 只把“第二笔”等明确的订单序号当成选单信息。文字中指定
B，参数却传 A 时，系统会停止查询。

### 4.5 定义物流和退款查询工具

`OrderTools` 通过 `@Tool` 声明 `get_shipping` 和 `get_refund`，用 `ToolCallbacks.from(...)` 注册回调。下面是调用工具的代码。

```java
Snapshot lookup(String name, String orderRef, Set<String> allowed) {
    ToolCallback callback = Objects.requireNonNull(callbacks.get(name));
    String result = callback.call(JSON.toJson(Map.of("orderRef", orderRef)),
            new ToolContext(Map.of("allowedOrders", allowed)));
    return JSON.fromJson(result, Snapshot.class);
}
```

传给工具的 JSON 只包含订单号。`allowedOrders` 由服务端放入 `ToolContext`，两个工具在查询前都会调用 `checkOrder`。示例中所有会话都可查
A、B 两笔模拟订单，接入商城后应根据登录身份确定可查范围。

| 订单 | `get_shipping` 物流状态  | `get_refund` 退款状态                |
|------|--------------------------|--------------------------------------|
| A    | 运输中，暂无预计送达时间 | 暂未查到退款申请                     |
| B    | 承运商记录显示已签收     | 退款申请审核中，暂时无法确认到账时间 |

### 4.6 实现知识查询

[KnowledgeBase.java](../../spring-ai-project-customer-service/src/main/java/io/github/partmeai/support/KnowledgeBase.java)
启动时读取 `watch-policies.json`。查询时按上海时区的当天日期筛选条款，生效日当天可用，到期日当天失效。多条政策同时有效时选最近生效的一条。

```java
Optional<Article> find(String intent, LocalDate date) {
    return Arrays.stream(articles)
            .filter(a -> a.intent().equals(intent) && !date.isBefore(a.effective()) && date.isBefore(a.until()))
            .max(Comparator.comparing(Article::effective));
}
```

演示商城在 2025 年 1 月 1 日将退货申请期限从签收后 7 天改为 15 天。问“手表能退吗”，应命中 `return-v2`
。能否退货还要审核。问“怎么开发票”，应命中 `invoice-v1`。

### 4.7 接入微调模型

`ModelClient` 将本轮文本、历史消息和当前状态发给 `http://127.0.0.1:18091/predict`。连接超时为 1 秒，读取超时为 3
秒。模型给出意图和动作建议，Java 分别检查两项置信度，最低均为 0.55。规则已经认出意图时，只有与规则一致的模型判断才会被采用。

```java
String tool = SHIPPING.equals(intent) ? "get_shipping" : "get_refund";
// 工具名与参数必须和可靠状态一致，即使模型建议查另一单，也只能查当前已确认订单。
boolean matched = "LOOKUP".equals(modelAction) && tool.equals(prediction.tool())
        && Map.of("order_ref", session.order).equals(prediction.arguments());
String allowedTool = matched ? prediction.tool() : tool;
String allowedOrder = matched ? prediction.arguments().get("order_ref") : session.order;
return lookup(session, allowedTool, allowedOrder, source, modelAction, confidence, matched);
```

例如，客户选了订单 A，模型却建议查 B。Java 仍按确认过的 A 查询。客户传给接口的是 `orderRef`，模型建议中的参数名是 `order_ref`
，两者都不能更改服务端的可查范围。

### 4.8 实现人工客服转接

客户要求赔偿、订单归属存疑、连续追问两次仍无法选单，或工具重试一次仍然失败，都会触发 `handoff`。

```java
private Reply handoff(Conversation session, String reason, String message) {
    session.stopped = true;
    counters.get("handoff").increment();
    return new Reply(session.intent, "HANDOFF", message, "guard", "", "", "", "", null, reason);
}
```

示例只模拟交接。当前请求返回 `HANDOFF`，同一会话再发消息会得到 `STOP` 和空答复。系统没有向真实坐席发送工单。

## 五、完整示例

### 5.1 启动规则模式

在仓库根目录执行下面的命令。

```bash
java -jar spring-ai-project-customer-service/target/spring-ai-project-customer-service-1.0.0-SNAPSHOT.jar
```

### 5.2 在同一会话里查物流和退款

另开终端，用 Cookie 保持会话。第一笔用 `orderRef` 明确指定，第二笔让客服从文字中识别。

```bash
api=http://127.0.0.1:18090/api/customer-service
jar=$(mktemp)
curl -fsS -c "$jar" "$api/chat" -H 'Content-Type: application/json' \
  -d '{"message":"我的快递到哪了"}'
curl -fsS -b "$jar" "$api/chat" -H 'Content-Type: application/json' \
  -d '{"message":"第一笔","orderRef":"A"}'
curl -fsS -b "$jar" "$api/chat" -H 'Content-Type: application/json' \
  -d '{"message":"明天能到吗"}'
curl -fsS -b "$jar" "$api/chat" -H 'Content-Type: application/json' \
  -d '{"message":"退款还没到账"}'
curl -fsS -b "$jar" "$api/chat" -H 'Content-Type: application/json' \
  -d '{"message":"第二笔"}'
curl -fsS "$api/metrics"
rm -f "$jar"
```

| 客户说的话     | 规则模式下应该看到的结果                                       |
|----------------|----------------------------------------------------------------|
| 我的快递到哪了 | `ASK`，先确认订单                                              |
| 第一笔         | `REPLY`，`get_shipping` 查到订单 A 正在运输中                  |
| 明天能到吗     | 再查 A，说明暂无预计送达时间，无法保证具体日期                 |
| 退款还没到账   | `ASK`，切换到退款进度后重新选单                                |
| 第二笔         | `get_refund` 查到订单 B 的退款申请审核中，暂时无法确认到账时间 |

如果服务刚启动且只有这五条请求，`GET /api/customer-service/metrics` 中的 `messages`、`get_shipping`、`get_refund` 应分别为
5、2、1。规则模式下，最后一条回复的 `reason` 是 `verified_lookup`。计数器按应用实例累计，多人共用时要比较请求前后的差值。

### 5.3 对比模型模式下的答复

按[智能客服训练实验](4.1、Spring%20AI%20项目实践：基于模型微调的智能客服训练实验.md)第 5.1 节训练一次，在同一终端执行第 5.3
节启动[预测服务](../../spring-ai-project-customer-service/deployment/serve.py)。已有训练结果时可以直接复用。服务从同一目录读取
`vocab.json`、`01-intent.pt` 和 `06-grpo.pt`。

保持预测服务运行。在启动 Java 应用的终端按 Ctrl+C 停止规则模式，然后从仓库根目录启动模型模式。

```bash
java -jar spring-ai-project-customer-service/target/spring-ai-project-customer-service-1.0.0-SNAPSHOT.jar \
  --customer.mode=model
```

重新执行第 5.2 节的五条请求，比较选单前后的 `action`、`tool` 和 `reply`。再开一个会话，把订单号直接传给接口。

```bash
curl -fsS http://127.0.0.1:18090/api/customer-service/chat -H 'Content-Type: application/json' \
  -d '{"message":"我的快递到哪了","orderRef":"A"}'
```

下面是模型建议与工具参数一致时的响应节选。

```json
{
  "intent":"查物流",
  "modelAction":"LOOKUP",
  "action":"REPLY",
  "source":"model",
  "tool":"get_shipping",
  "orderRef":"A",
  "reason":"model_tool_confirmed",
  "reply":"订单 A 正在运输中，暂无预计送达时间，无法保证具体送达日期。"
}
```

`modelAction=LOOKUP` 表示模型建议查询，`action=REPLY` 表示 Java 已查到结果并作答。看到 `source=model` 后，还要核对
`reason=model_tool_confirmed`，才能确认模型给出的工具名和参数都通过了检查。

## 六、测试方法

### 6.1 检查规则、工具与会话边界

在仓库根目录运行[接口回放脚本](../../spring-ai-project-customer-service/scripts/verify-api.py)
。脚本自行启动已打包的应用。第一条验证规则模式，第二条要求本机预测服务保持运行。

```bash
python3.13 -B spring-ai-project-customer-service/scripts/verify-api.py
python3.13 -B spring-ai-project-customer-service/scripts/verify-api.py --model
```

| 用例                                     | 应检查的行为                                                       |
|------------------------------------------|--------------------------------------------------------------------|
| 另开会话询问物流                         | 仍需确认订单，不能沿用第一个会话的 A                               |
| 查询退货条件和开票方式                   | 分别命中 `return-v2` 和 `invoice-v1`                               |
| 指定订单 C，随后改查 A                   | 首次 `HANDOFF`，再次 `STOP`，答复为空                              |
| 发送空白消息                             | HTTP 400                                                           |
| 模拟工具失败                             | 两次调用都失败后返回 `lookup_failed`，随后停止自动答复             |
| 模型模式下直接问“我的快递到哪了”并指定 A | `source=model`，`tool=get_shipping`，`reason=model_tool_confirmed` |

脚本使用独立会话验证多组问题。一次模型模式回放处理了 13 条有效消息，采用模型意图 6 次，回退规则 4 次，其余 3
条由风险检查、订单校验和交接状态处理。物流工具调用 4 次，退款工具 1 次，转人工 2 次，拦截 1 次。另一个故障实例调用物流工具 2
次后交接。这组计数与第 5.2 节手工发送的五条请求分开统计。

还可以手动停止 Python 预测服务，保留模型模式的 Java 应用，再发起一次明确的查单请求。此时应看到 `source=rules-fallback`
。如果只看答复中的“运输中”，很容易把规则回退误当成模型预测成功。

### 6.2 比较模型效果和业务效果

训练实验中只有 12
段测试会话。一段会话能否选对工具，可以用[离线回放](../../spring-ai-project-customer-service/evaluation/replay.py)
检查。要知道客户的问题最终有没有解决，还得追踪交接、重复咨询和售后处理结果。

**模型对照**固定相同进程条件、输入、上下文证据、解码预算、并发和评分器，比较微调前后。 **系统对照**
用相同的会话集合比较「全走大模型」「规则或分类器加大模型」「小模型优先加大模型复核与人工」。系统对照按各自真实部署计时和计费，包含网络、检索、工具与升级耗时。

| 观察项         | 计算口径                                                                           | 常见误判                           |
|----------------|------------------------------------------------------------------------------------|------------------------------------|
| Macro-F1       | 每类 `2TP / (2TP + FP + FN)` 后做算术平均，单列每类支持数                          | 高频物流正确掩盖低频投诉漏判       |
| 意图拒识与覆盖 | 业务外请求误接率、可自动路由量占比、自动路由中正确占比                             | 通过全部转人工把自动回复正确率做高 |
| 动作与工具     | 比较动作、工具名、规范化参数、调用次数及先后顺序                                   | 只匹配工具名，忽略查错订单         |
| 事实与承诺     | 对照工具快照和生效政策，统计含无依据事实的回复占比                                 | 回复礼貌但虚构签收或到账           |
| 端到端成功率   | 满足该场景全部必需条件的会话数 / 总会话数                                          | HTTP 成功或回答相似就算解决        |
| 稳定性         | 同一场景重复 k 次，计算 k 次全部通过的场景占比                                     | 只展示多次中最好的一次             |
| 在线体验       | 冷启动单列，热态记录首 token、完整响应和完整会话 P50/P95，统计吞吐、超时和内存峰值 | 混合不同并发、输入长度或缓存命中率 |
| 业务结果       | 首次解决、一定时间内同问题重开、投诉、人工占时、单个正确解决成本                   | 只计算每千 token 的单价            |

工具任务可参考 [τ-bench](https://arxiv.org/abs/2406.12045)
的终态检查与多次运行思路。建议在每次重放前重置模拟器，以相同初始状态和用户脚本比较。已正确升级人工可以计入「分流正确」，只有确认问题最终解决才能计入「解决成功」。单独报告自动解决与人工解决。

### 6.3 设计商城试点

首轮可留出 1,000 段人工确认的独立会话。假设商城每天接待 10 万次咨询，先按下表的比例抽样，再补充投诉和跨订单查询等少见场景。各组使用相同的知识库版本、模拟工具和评分标准。

| 业务类型   | 咨询内容及假设占比                        | 适合的处理方式                               |
|------------|-------------------------------------------|----------------------------------------------|
| 商品与活动 | 商品咨询 20%、优惠活动 8%                 | 根据商品资料和当前活动规则回答               |
| 订单与配送 | 订单查询 10%、物流查询 15%                | 确认订单，调用接口查询                       |
| 交易与售后 | 下单支付 10%、退款退货 15%、发票申请 5%   | 小模型引导办理，业务系统校验资格             |
| 账号与争议 | 账号问题 5%、投诉处理 5%、复杂售后纠纷 4% | 一般问题按流程处理，身份异常或重大争议转人工 |
| 其他       | 未知问题 3%                               | 由大模型协助分析，必要时转人工               |

| 方案 | 测试对象                           | 主要比较内容                                        |
|------|------------------------------------|-----------------------------------------------------|
| A    | 通用大模型                         | 现有服务质量与调用成本                              |
| B、C | 4B 原始模型、4B 微调模型           | 较小模型能处理多少常规问题                          |
| D、E | 8B 原始模型、8B 微调模型           | 相同规模下，微调带来多少提升                        |
| F    | 14B 微调模型                       | 复杂售后的收益能否抵消额外开销，可加测 14B 原始模型 |
| G    | 微调小模型优先，复杂问题交给大模型 | 实际解决率、升级比例和综合成本                      |

下面是一组假设目标，实际门槛要结合当前业务和硬件确定。首个 token 延迟仅适用于流式生成服务。当前客服接口一次返回完整
JSON，应测完整请求耗时。

| 评测指标                                 |  首轮建议目标 |
|------------------------------------------|--------------:|
| 高频场景意图识别准确率                   |         ≥ 97% |
| 工具选择准确率、工具参数准确率           |    分别 ≥ 98% |
| 业务流程遵循率                           |         ≥ 99% |
| 高频场景独立解决率                       |         ≥ 80% |
| 首个 token 延迟 P95                      |        ≤ 1 秒 |
| 普通问题完整响应时间 P95                 |        ≤ 3 秒 |
| 高风险操作越权                           | 测试集中 0 次 |
| 虚构订单、物流或退款结果                 | 测试集中 0 次 |
| 同等解决质量下，每个已解决问题的综合成本 | 降低 50% 以上 |

测试时可以把同一个问题换 10 种说法，或让客户中途换话题、提供错误订单号、要求违规赔偿。再更新一次售后政策，检查回答能否随之变化。使用不同客户、商家和租户的测试账号交叉查询，确认彼此的数据严格隔离。

## 七、最佳实践

### 7.1 先核实事实，再评价答复

检查订单号、工具返回值和生效政策。订单 A 显示“运输中”，答复里就不能承诺“明天送达”。客户对订单 B
的签收记录提出异议时，应停止自动处理。记录交接原因，区分已经请求人工、坐席已经接单和问题最终解决三种状态。

### 7.2 每天 10 万次咨询，推理费能省多少？

假设每天接待 10 万次咨询，每月按 30 天、每年按 12 个月计算。大模型处理一次完整会话平均需要 0.08 元，小模型需要 0.01
元。小模型先处理所有会话，独立解决 80%，其余 20% 再请大模型处理。以下仅为推理费用算例。

| 对比项         |            全部使用大模型 |    小模型优先，大模型协助 |
|----------------|--------------------------:|--------------------------:|
| 每月会话量     |                  300 万次 |                  300 万次 |
| 小模型推理费用 |                      0 元 |  300 万 × 0.01 元＝3 万元 |
| 大模型推理费用 | 300 万 × 0.08 元＝24 万元 | 60 万 × 0.08 元＝4.8 万元 |
| 每月推理费用   |                   24 万元 |                  7.8 万元 |
| 每年推理费用   |                  288 万元 |                 93.6 万元 |

按上述假设，每年可节省 194.4 万元推理费用，降幅为 67.5%。如果每天只有几百次咨询，自建服务器长期闲置，直接使用云端模型可能更划算。

### 7.3 计入人工接管后，每解决一个问题花多少钱？

用同一周期内的客服总成本，除以已核实解决的独立问题数。客户为同一个问题咨询三次，成本计三次，解决数只计一次。

核算总成本时，除推理费用外，还要计入训练和标注摊销、服务器折旧、运维、知识库、人工复核、接管和错误赔付。自部署推理单价里已包含的费用不能重复计算。可参考 [OpenAI 客服成本与质量对照实验](https://developers.openai.com/cookbook/examples/agent_optimization/optimizing_agents_for_cost_and_quality)。

```text
周期总成本 = 训练与标注摊销 + 托管资源 + 付费模型调用
           + 检索和业务工具 + 人工接管 + 错误返工
每个正确解决的会话成本 = 周期总成本 / 已核验正确解决的会话数
```

以下为 **假设算例**。价格、调用率和成功率都需要用本地记录替换。假设同一周期的 10,000 段会话分别对应 10,000
个独立问题，示例里的调用费按整段会话计，资源项避免与推理单价重复计费。

| 成本或结果                   |          大模型优先 |       小模型优先 |
|------------------------------|--------------------:|-----------------:|
| 新增训练、审核与固定资源摊销 |                0 元 |           600 元 |
| 小模型，每段 0.02 元         |                0 元 |           200 元 |
| 大模型，每段 0.20 元         | 10,000 段，2,000 元 | 2,000 段，400 元 |
| 工具与检索                   |              200 元 |           200 元 |
| 人工，每段 2 元              |    500 段，1,000 元 | 600 段，1,200 元 |
| 错误返工                     |              100 元 |           150 元 |
| 总成本                       |            3,300 元 |         2,750 元 |
| 已核验正确解决               |            9,500 段 |         9,400 段 |
| 每个正确解决的会话成本       |         约 0.347 元 |      约 0.293 元 |

这组假设下，小模型优先每个正确解决的会话便宜约 15.8%，整体解决率从 95% 降至 94%。如果业务最多接受下降 0.5
个百分点，就应暂缓扩大流量。若业务量小、固定资源闲置、复核率过高或人工成本更高，成本结论也可能反转。

### 7.4 先验证，再扩大使用范围

1. 固定数据、政策和模型版本。先做只读回放，让客户继续收到原系统的答复。单列查错订单、泄露信息和虚构退款结果的次数，发现越权或未经授权的写操作就停止试点。
2. 同一批会话上配对比较结果。可以先设较低的试点门槛，例如 Macro-F1 至少 0.90、关键类别召回至少 0.98、解决率下降不超过 0.5
   个百分点、每个正确解决的问题成本降低至少 10%。第 6.3 节的 50% 是同等质量下的进一步目标。
3. 按独立会话组重采样估计差异区间，样本不足时继续验证。即使观察到零次失败，单侧 95% 失效率上界仍为 `1 − 0.05^(1/n)`，近似
   `3/n`。300 个独立样本对应约 1%，同源改写不能重复计数。
4. 获准上线后先开放少量低风险场景，按客户组稳定分流。出现严重错误就恢复上一版模型、模板、标签、索引和路由，复查在途交接状态。

## 八、相关资源

- **GitHub**
  　[spring-ai-project-customer-service](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-project-customer-service)
- **本地路径**
  　[spring-ai-project-customer-service/](../../spring-ai-project-customer-service/) · [模块运行说明](../../spring-ai-project-customer-service/README.md)
- [微调与模型调用](../2-Spring%20AI%20入门实践/14、Spring%20AI%20入门实践：基于%20SmolLM2%20和%20LoRA%20实现模型微调.md)
- [会话记忆](../2-Spring%20AI%20入门实践/2、Spring%20AI%20入门实践：多轮对话与会话记忆（Chat%20Memory）.md) · [检索增强生成](../2-Spring%20AI%20入门实践/9、Spring%20AI%20入门实践：检索增强生成（RAG）.md) · [工具调用](../2-Spring%20AI%20入门实践/4、Spring%20AI%20入门实践：工具调用（Tool%20Calling）.md)
- [项目运行与验证指南](../../docs/upgrade-acceptance.md)

- [智能客服训练实验](4.1、Spring%20AI%20项目实践：基于模型微调的智能客服训练实验.md) · [Spring AI 模型微调的 18 个实验](../2-Spring%20AI%20入门实践/14.1、Spring%20AI%20入门实践：模型微调的%2018%20个实验.md)

## 九、扩展场景

### 9.1 从介绍退货政策到判断退货资格

客户问“我上个月买的手表坏了，现在还能退吗？”当前示例可以介绍退货政策。要回答这笔订单能否退货，还需要核对实际签收日期、商品状况和售后记录。

| 能力     | 实现方式               | 在这个例子中做什么                         |
|----------|------------------------|--------------------------------------------|
| 服务经验 | 模型微调               | 识别售后诉求，问清订单和故障情况           |
| 企业知识 | RAG 知识库             | 查找适用于这款手表的退换、维修政策         |
| 实时业务 | Tool Calling / MCP     | 查询购买时间、签收日期和售后记录           |
| 业务决策 | Java 业务服务 / 工作流 | 校验订单归属、退款资格、赔偿金额和审批权限 |

客服确认订单后，查询适用政策和实际签收日期，再根据售后服务的判定结果，向客户说明可以退货、换货还是送修。遇到有争议的情况，再请人工客服处理。

假如商城把某类商品的退货期限从 7 天改成了 15 天，更新知识库和业务规则即可。
**微调让模型学会怎样处理问题，具体能否退货要以当前政策和这笔订单的实际情况为准。**
相关方法可参考[阿里云百炼模型调优指南](https://help.aliyun.com/zh/model-studio/model-training-overview)。

如果客户想重置智能手表，客服要先确认型号，再从对应的操作手册中查找步骤。例如，某款手表的操作路径是“设置 → 系统 →
恢复出厂设置”，客服还要提醒客户先备份数据。换一款手表，菜单位置可能就不一样了。

### 9.2 接入真实商城与人工客服

可以先接通只读业务查询，再增加手册检索和坐席接管。下表列出可以复用的其他示例及接入后需要验证的行为。

| 职责            | 建议复用的已有实现                                                                                                                                                        | 后续要验证的行为                                                       |
|-----------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------|
| API、会话与路由 | [Ollama Chat 示例](../../spring-ai-ollama-chat/)与[微调控制器](../../spring-ai-ollama-fine-tuning/src/main/java/io/github/partmeai/ollama/controller/ChatController.java) | 绑定可信身份和会话，话题变化时清理旧业务状态，客户端无法任意切模型     |
| 知识检索        | [公共 RagController](../../spring-ai-common/src/main/java/io/github/partmeai/examples/rag/RagController.java)与 [RAG 共用说明](../2-Spring%20AI%20入门实践/RAG-SHARED.md) | 过滤租户、产品和有效期，保留引用，证据冲突时停止承诺                   |
| 工具与动作校验  | [Ollama 工具示例](../../spring-ai-ollama-tools/)和 [MCP WebMVC 客户端](../../spring-ai-ollama-mcp-webmvc-client/)                                                         | 只读模拟工具优先，校验名称、参数、归属、频率、超时与重试               |
| 观测与回放      | [Prometheus 示例](../../spring-ai-ollama-observation-prometheus/)和 [Langfuse 示例](../../spring-ai-ollama-observation-langfuse/)                                         | 仅记录必要的脱敏指标、版本、失败原因和耗时，默认关闭原文采集           |
| 人工交接        | 示例中的交接状态                                                                                                                                                          | 输出已核验事实、缺失信息、用户诉求和已尝试动作，交接成功后停止自动回复 |

遇到多意图或证据冲突时，可以让大模型在授权范围内复核一次。生成模型可通过 [Spring AI Ollama Chat](https://docs.spring.io/spring-ai/reference/api/chat/ollama-chat.html)
接入，也可单独部署 Transformers 和 PEFT。只传必要的上下文，复核超时或缺少证据时联系人工。坐席接收失败要告知客户真实状态，并提供其他联系渠道。

---

上一篇　[基于 Spring AI 的小学生成长分析系统](3、Spring%20AI%20项目实践：基于%20Spring%20AI%20的小学生成长分析系统.md) · [返回 Spring AI 项目实践目录](README.md) ·
下一篇　[基于模型微调的智能客服训练实验](4.1、Spring%20AI%20项目实践：基于模型微调的智能客服训练实验.md)
