# spring-ai-moonshotai

使用 `spring-ai-starter-model-openai`。使用 OpenAI 兼容接口，服务根地址应包含 API 版本前缀。

配置变量包括 `MOONSHOTAI_API_KEY`、`MOONSHOTAI_BASE_URL`、`MOONSHOTAI_MODEL`、`MOONSHOTAI_EMBED_MODEL`。请按服务实际能力设置嵌入模型。

应用入口包括 `/v1/chat/completions`、`/v1/embedding`、`/v1/generate`、`/v1/prompt`。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-moonshotai -am package
java -jar spring-ai-moonshotai/target/spring-ai-moonshotai-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
