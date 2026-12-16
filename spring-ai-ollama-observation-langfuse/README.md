# spring-ai-ollama-observation-langfuse

配置 `LANGFUSE_OTLP_ENDPOINT`、`LANGFUSE_OTLP_AUTH` 和 `TRACING_SAMPLE_RATE`。请求 `GET /v1/generate?message=hello` 后在自己的项目确认 trace。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-ollama-observation-langfuse -am package
java -jar spring-ai-ollama-observation-langfuse/target/spring-ai-ollama-observation-langfuse-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
