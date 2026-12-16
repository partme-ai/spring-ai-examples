# spring-ai-anthropic

配置 `ANTHROPIC_API_KEY` 和 `ANTHROPIC_MODEL`，调用 `GET /ai/generate?message=hello` 或 `/ai/generateStream`。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-anthropic -am package
java -jar spring-ai-anthropic/target/spring-ai-anthropic-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
