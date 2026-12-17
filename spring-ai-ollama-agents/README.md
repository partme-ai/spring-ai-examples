# spring-ai-ollama-agents

`POST /ai/agents/plan` 传 `{"goal":"两天京都行程"}`，第一轮生成初稿，第二轮检查时间安排并返回 `draft` 和 `reviewed`。目标最多
2000 字符。用 `python3 -B scripts/verify-ollama.py agents` 验证。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-ollama-agents -am package
java -jar spring-ai-ollama-agents/target/spring-ai-ollama-agents-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
