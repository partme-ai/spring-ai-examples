# spring-ai-huggingface

使用 `spring-ai-starter-model-openai`。使用 OpenAI 兼容接口，服务根地址应包含 API 版本前缀。

配置变量包括 `HUGGINGFACE_API_KEY`、`HUGGINGFACE_BASE_URL`、`HUGGINGFACE_MODEL`、`HUGGINGFACE_EMBED_MODEL`。请按服务实际能力设置嵌入模型。

应用入口包括 `/ai/generate`、`/ai/generateStream`。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-huggingface -am package
java -jar spring-ai-huggingface/target/spring-ai-huggingface-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
