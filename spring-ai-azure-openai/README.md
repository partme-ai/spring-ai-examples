# spring-ai-azure-openai

使用 `spring-ai-starter-model-openai`。需要指定可用的 OpenAI 兼容网关和模型，默认 localhost:8000 仅为示例地址。

配置变量包括 `AZURE_OPENAI_API_KEY`、`AZURE_OPENAI_BASE_URL`、`AZURE_OPENAI_MODEL`、`AZURE_OPENAI_EMBED_MODEL`
。请按服务实际能力设置嵌入模型。

应用入口包括 `/ai/generate`、`/ai/generateStream`、`/v1/embedding`。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-azure-openai -am package
java -jar spring-ai-azure-openai/target/spring-ai-azure-openai-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
