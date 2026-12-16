# spring-ai-sensenova

使用 `spring-ai-starter-model-openai`。需要指定可用的 OpenAI 兼容网关和模型，默认 localhost:8000 仅为示例地址。

配置变量包括 `SENSENOVA_API_KEY`、`SENSENOVA_BASE_URL`、`SENSENOVA_MODEL`、`SENSENOVA_EMBED_MODEL`。请按服务实际能力设置嵌入模型。

应用入口包括 `/v1/chat/completions`、`/v1/embedding`、`/v1/generate`、`/v1/prompt`。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-sensenova -am package
java -jar spring-ai-sensenova/target/spring-ai-sensenova-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
