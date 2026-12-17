# 智能客服微调实战

[4　基于 Spring AI 和微调小模型的智能客服系统](../docs/4-Spring%20AI%20项目实践/4、Spring%20AI%20项目实践：基于%20Spring%20AI%20和微调小模型的智能客服系统.md) · [4.1　基于模型微调的智能客服训练实验](../docs/4-Spring%20AI%20项目实践/4.1、Spring%20AI%20项目实践：基于模型微调的智能客服训练实验.md)

从一条“我的快递到哪了”开始。先用规则验证业务流程，再将[六个训练实验](training/README.md)
中的意图模型与对话策略接到同一套服务，比较结果。全程使用合成数据和只读工具。默认不连接外部模型、真实订单、数据库或人工坐席。

## 1. 运行规则基线

准备 JDK 17、Maven 3.9 和 Python 3。从仓库根目录打包后进入项目目录。后续命令均在项目目录执行。

```bash
mvn -pl spring-ai-project-customer-service -am package
cd spring-ai-project-customer-service
python3 -B scripts/verify-api.py
```

验证脚本自动在本机临时端口运行两个 JAR 实例，依次测试正常查询、会话隔离、切换话题、政策版本、错误订单、赔偿转人工、空白输入及查询失败。每个实例结束后都会停止。

如需手工体验，在当前终端运行以下命令。

```bash
java -jar target/spring-ai-project-customer-service-1.0.0-SNAPSHOT.jar
```

另开一个终端，使用同一个 Cookie 文件维持会话。

```bash
cookie=$(mktemp)
api=http://127.0.0.1:18090/api/customer-service
curl -fsS -c "$cookie" -H 'Content-Type: application/json' \
  -d '{"message":"我的快递到哪了"}' "$api/chat"
curl -fsS -b "$cookie" -H 'Content-Type: application/json' \
  -d '{"message":"第一笔","orderRef":"A"}' "$api/chat"
curl -fsS -b "$cookie" -H 'Content-Type: application/json' \
  -d '{"message":"明天能到吗"}' "$api/chat"
curl -fsS "$api/metrics"
```

第一轮 `ASK` 询问是哪笔订单。第二轮使用 Spring AI 的 `get_shipping` 工具核实 A 单正在运输中。第三轮无法保证送达日期。将订单改为
B，回复会更新为承运商记录的已签收状态。换一个 Cookie 即可开始独立会话。测试后清理临时 Cookie 文件。

## 2. 接入实际训练的微型模型

按[训练指南](training/README.md)准备 Python 环境。在项目目录运行以下命令。输出目录必须是新的，已有六阶段训练结果时可直接运行第二行。
`mvn clean` 会清除 `target` 下的实验文件。

```bash
python3.13 -B training/train.py --output target/service-lab
python3.13 -B deployment/serve.py --model target/service-lab --port 18091
```

保持预测服务运行，另开终端，在项目目录执行以下命令。

```bash
python3.13 -B scripts/verify-api.py --model
java -jar target/spring-ai-project-customer-service-1.0.0-SNAPSHOT.jar --customer.mode=model
```

若之前有常驻 JAR，先用 Ctrl+C 停止它再运行最后一行。模型回放除了检查同一套场景，还会验证“我的快递到哪了”与 A 单的独立请求。只有返回
`source=model`、`reason=model_tool_confirmed`、`tool=get_shipping` 并且回复与工具结果一致时才通过。断开预测服务时，正常的业务规则仍可查询订单，但模型验收会失败。

## 3. 请求和回复

| 接口                                | 用途                                                                                               |
|-------------------------------------|----------------------------------------------------------------------------------------------------|
| `POST /api/customer-service/chat`   | JSON 包含 `message`（必填，1～500 个字符）和 `orderRef`（可选，A 或 B）。历史消息由服务端保存      |
| `GET /api/customer-service/metrics` | 查看本进程累计的消息、模型采用、规则回退、两种工具调用、订单拦截和人工接管次数。重试也计入工具调用 |

| 回复字段                    | 含义                                                                                                  |
|-----------------------------|-------------------------------------------------------------------------------------------------------|
| `intent`                    | 查物流、退款咨询、退款进度、开发票、其他                                                              |
| `action`                    | `ASK` 追问、`REPLY` 答复、`HANDOFF` 请求人工处理、`STOP` 已交接，停止自动答复                         |
| `source`                    | `rules` 规则基线、`model` 采用了模型的意图、`rules-fallback` 模型不可靠时回退、`guard` 权限或交接规则 |
| `confidence`、`modelAction` | 采用的意图分数及可用的动作建议。模型选择 `LOOKUP` 后由服务实际查询，最终动作一般是 `REPLY`            |
| `tool`、`orderRef`          | 本轮成功调用的只读工具与订单短引用                                                                    |
| `policyVersion`             | 本轮命中的知识条款版本                                                                                |
| `reply`、`reason`           | 客户可见答复与处理原因。`model_tool_confirmed` 表示模型提议的工具和参数均通过校验                     |

## 4. 业务规则与验证边界

- [SupportAgent](src/main/java/io/github/partmeai/support/SupportAgent.java) 保存最近 6
  条用户发言。切换业务或更换订单后清除旧订单状态。选择不明时最多追问两次。会话 15 分钟无操作后过期。
- 模型模式只访问本机 `127.0.0.1:18091/predict`。意图或动作概率低于 0.55
  时舍弃相应建议。阈值仅供教学。明确规则与分类冲突时按规则处理。模型无法指定其他账号、绕开授权或直接将生成文本发给客户。
- [OrderTools](src/main/java/io/github/partmeai/support/OrderTools.java) 通过 Spring AI `@Tool`、`ToolCallbacks` 和
  `ToolContext` 调用只读物流和退款工具。演示账号只允许查询 A 和 B。错误或冲突选单将转人工。
  `--customer.simulate-failure=true` 模拟连续查询失败，每次最多尝试两次。
- [本地知识库](src/main/resources/watch-policies.json) 根据意图和生效时间检索演示条款，退款咨询与发票问题会返回条款版本。当前示例没有向量数据库。
- 赔偿、身份冲突和无法可靠处理的业务在当前会话标记为待人工处理，其后返回空答复。示例不对接真实坐席。对外部署前必须接入身份认证、订单归属与真实交接服务，不能将会话
  Cookie 当作业务授权凭据。
