## spring-ai-vertexai-gemini

> 演示 **Spring AI** 与 **Google Vertex AI Gemini** 的 Chat 等能力集成。依赖版本由父 POM 管理（Spring Boot 4.2.0 / Spring AI 2.1.0）。

## 官方文档对应

- [Spring AI Reference — Introduction](https://docs.spring.io/spring-ai/reference/index.html)
- [Chat Model](https://docs.spring.io/spring-ai/reference/api/chatmodel.html)
- [ChatClient API](https://docs.spring.io/spring-ai/reference/api/chatclient.html)


### 依赖要点

- 主要 Starter：`spring-ai-starter-model-google-genai` 和 `spring-ai-starter-model-google-genai-embedding`

### 配置与运行

1. 配置应用默认凭证、`GOOGLE_CLOUD_PROJECT`、`GOOGLE_CLOUD_LOCATION`、`GEMINI_MODEL` 和 `GEMINI_EMBED_MODEL`。
2. 在根目录执行以下命令。

```bash
mvn -pl spring-ai-vertexai-gemini -am package
java -jar spring-ai-vertexai-gemini/target/spring-ai-vertexai-gemini-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```


### 故障排除

- 401/403：检查 Key 与计费。
- 超时：检查网络与 endpoint。
