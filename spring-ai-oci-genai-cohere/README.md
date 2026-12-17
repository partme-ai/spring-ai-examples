# spring-ai-oci-genai-cohere

使用 `spring-ai-starter-model-openai`。需要指定可用的 OpenAI 兼容网关和模型，默认 localhost:8000 仅为示例地址。

配置变量包括 `OCI_GENAI_COHERE_API_KEY`、`OCI_GENAI_COHERE_BASE_URL`、`OCI_GENAI_COHERE_MODEL`、
`OCI_GENAI_COHERE_EMBED_MODEL`。请按服务实际能力设置嵌入模型。

应用入口包括 `/ai/generate`、`/ai/generateStream`、`/sql`、`/v1/embedding`。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-oci-genai-cohere -am package
java -jar spring-ai-oci-genai-cohere/target/spring-ai-oci-genai-cohere-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
