# spring-ai-deepseek

配置 `DEEPSEEK_API_KEY`、`DEEPSEEK_MODEL`、`DEEPSEEK_REASONER_MODEL`。代码生成 `GET /ai/generatePythonCode?message=...`，推理 `GET /ai/reasoner` 和 `GET /ai/reasoner/multi-round`。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-deepseek -am package
java -jar spring-ai-deepseek/target/spring-ai-deepseek-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
