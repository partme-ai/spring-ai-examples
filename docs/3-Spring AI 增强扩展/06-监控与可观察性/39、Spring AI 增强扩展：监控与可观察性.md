# 39、Spring AI 增强扩展：监控与可观察性

> 基于 Spring AI 框架实现监控与可观察性集成，支持 Prometheus 指标导出、Langfuse 追踪分析，提供请求量、延迟、JVM 指标监控，还可以结合
> Langfuse 调试 Prompt、对比版本。

---

## 一、项目概述

本项目展示如何在 Spring AI 应用中实现监控与可观察性，通过集成 Micrometer/Prometheus 导出指标，以及 Langfuse 进行调用追踪，帮助开发者了解
AI 应用的性能表现和调用链路。

### 1.1 代码地址

**GitHub**：[Prometheus](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-observation-prometheus)、[Langfuse](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-observation-langfuse)

**本地路径**：[`spring-ai-ollama-observation-prometheus/`](../../../spring-ai-ollama-observation-prometheus/)、[
`spring-ai-ollama-observation-langfuse/`](../../../spring-ai-ollama-observation-langfuse/)

### 1.2 核心功能

- ✅ Prometheus 指标：支持请求量、延迟、JVM 指标导出
- ✅ Langfuse 追踪：支持生成和嵌入调用追踪
- ✅ Prompt 调试（平台功能）：支持 Prompt 版本对比
- ✅ 调用链分析：将采样到的调用链路发给 OTLP 接收端
- ✅ 可视化监控（扩展）：支持 Grafana 集成
- ✅ 告警支持（扩展）：支持配置告警规则

---

## 二、技术栈

| 技术栈      | 版本     | 说明              |
|-------------|----------|-------------------|
| Java        | 17+      | 编程语言          |
| Spring Boot | 4.2.0    | 基础框架          |
| Spring AI   | 2.1.0    | AI 能力集成       |
| Micrometer  | 1.18.0   | 指标收集          |
| Prometheus  | 单独部署 | 指标存储和可视化  |
| Langfuse    | 单独部署 | AI 调用追踪和分析 |

## 三、核心架构

### 3.1 Prometheus 指标

Prometheus 是一个开源的监控系统，通过采集和存储时序数据，提供强大的查询和告警能力。Spring AI 通过 Micrometer 集成
Prometheus，自动暴露 AI 调用相关的指标。

### 3.2 Langfuse 追踪

Langfuse 是一个专门用于 AI 应用的可观察性平台，提供调用追踪、Prompt 调试、版本对比等功能，帮助开发者优化 AI 应用性能。

### 3.3 核心特性

| 特性            | 说明                         |
|-----------------|------------------------------|
| **指标导出**    | 自动暴露请求量、延迟等指标   |
| **调用追踪**    | 完整的调用链路追踪           |
| **Prompt 调试** | 支持 Prompt 版本对比         |
| **可视化**      | 支持 Grafana 集成            |
| **告警**        | 支持配置告警规则             |
| **多后端支持**  | 支持 Prometheus、Langfuse 等 |

---

### 3.4 项目结构

```
spring-ai-examples/
├── spring-ai-ollama-observation-prometheus/
│   ├── pom.xml
│   └── src/main/
│       ├── java/io/github/partmeai/ollama/SpringAiOllamaApplication.java
│       └── resources/application.properties
└── spring-ai-ollama-observation-langfuse/
    ├── pom.xml
    └── src/main/
        ├── java/io/github/partmeai/ollama/SpringAiOllamaApplication.java
        └── resources/application.properties
```

### 3.5 文件说明

- [SpringAiOllamaApplication](../../../spring-ai-ollama-observation-prometheus/src/main/java/io/github/partmeai/ollama/SpringAiOllamaApplication.java) -
  Prometheus 监控示例
- [SpringAiOllamaApplication](../../../spring-ai-ollama-observation-langfuse/src/main/java/io/github/partmeai/ollama/SpringAiOllamaApplication.java) -
  Langfuse 追踪示例
- `application.properties` - 监控配置文件

---

## 四、实现步骤

### 4.1 Prometheus 配置

项目的 [application.properties](../../../spring-ai-ollama-observation-prometheus/src/main/resources/application.properties)
中有以下配置。

```properties
# Spring AI Ollama 配置
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.enabled=true
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}
spring.ai.ollama.embedding.enabled=true
spring.ai.ollama.embedding.options.model=${OLLAMA_EMBED_MODEL:mxbai-embed-large}

# Prometheus 指标配置
management.endpoints.web.exposure.include=health,info,prometheus
management.prometheus.metrics.export.enabled=true
management.metrics.tags.application=spring-ai-ollama-observation-prometheus
```

### 4.2 Langfuse 配置

项目的 [application.properties](../../../spring-ai-ollama-observation-langfuse/src/main/resources/application.properties)
中有以下配置。

```properties
# Spring AI Ollama 配置
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.enabled=true
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}
spring.ai.ollama.embedding.enabled=true
spring.ai.ollama.embedding.options.model=${OLLAMA_EMBED_MODEL:mxbai-embed-large}

# Langfuse 追踪配置
management.tracing.sampling.probability=${TRACING_SAMPLE_RATE:1.0}
management.opentelemetry.tracing.export.otlp.endpoint=${LANGFUSE_OTLP_ENDPOINT:http://localhost:3000/api/public/otel/v1/traces}
management.opentelemetry.tracing.export.otlp.headers.Authorization=${LANGFUSE_OTLP_AUTH:}
```

---

## 五、完整示例

### 5.1 REST 客户端

两个模块都可以通过 `/v1/generate` 生成文本。下面我们用 `RestTemplate` 调用这个接口，也可以从 Prometheus 示例中读取指标。
`/actuator/prometheus` 返回的是文本。

```java
import org.springframework.web.client.RestTemplate;
import java.util.Map;

public class ObservationClient {

    private static final String BASE_URL = "http://localhost:8080";
    private final RestTemplate restTemplate = new RestTemplate();

    public String chat(String message) {
        String url = BASE_URL + "/v1/generate?message={message}";
        Map<?, ?> result = restTemplate.getForObject(url, Map.class, message);
        return (String) result.get("generation");
    }

    public String getMetrics() {
        return restTemplate.getForObject(BASE_URL + "/actuator/prometheus", String.class);
    }
}
```

---

## 六、测试方法

### 6.1 运行 Prometheus 示例

先启动 Ollama，确认已准备好 `qwen3:0.6b`。要测试嵌入接口还需 `mxbai-embed-large`。两个模块默认都用 8080 端口，分别在仓库根目录打包运行。

```bash
mvn -pl spring-ai-ollama-observation-prometheus -am package
java -jar spring-ai-ollama-observation-prometheus/target/spring-ai-ollama-observation-prometheus-1.0.0-SNAPSHOT.jar
```

另开一个终端，先调用模型，再访问 Prometheus 指标端点。

```bash
curl -fsS -G http://localhost:8080/v1/generate --data-urlencode "message=Hello, how are you?"
curl -fsS -G http://localhost:8080/v1/embedding --data-urlencode "message=Hello"
curl -fsS http://localhost:8080/actuator/prometheus | grep "^gen_ai_client_"
```

`gen_ai_client_operation_seconds_count` 中可以看到 `chat` 和 `embedding` 两类操作的调用次数。

### 6.2 运行 Langfuse 示例

先停止上一个应用。这个模块通过 Spring Boot 的 OpenTelemetry Starter 导出追踪数据。`LANGFUSE_OTLP_ENDPOINT` 填接收端的完整追踪地址，
`LANGFUSE_OTLP_AUTH` 填完整的 Authorization 请求头值。使用 Basic 认证时，值为 `Basic ` 加上 `publicKey:secretKey` 的
Base64 编码。通过环境变量注入，避免把密钥写入代码和日志。

```bash
mvn -pl spring-ai-ollama-observation-langfuse -am package
java -jar spring-ai-ollama-observation-langfuse/target/spring-ai-ollama-observation-langfuse-1.0.0-SNAPSHOT.jar
```

另开终端发起一次请求。

```bash
curl -fsS -G http://localhost:8080/v1/generate --data-urlencode "message=Hello, how are you?"
```

默认接收端是本机 3000 端口。使用云服务时请指定对应项目的 OTLP 地址，然后访问所用的 Langfuse
控制台，例如 [Langfuse Cloud](https://cloud.langfuse.com)。核对请求时间和模型名称，确认接收端能查到本次追踪。

---

### 6.3 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [Prometheus 官方文档](https://prometheus.io/docs/)
> 或 [Langfuse 官方文档](https://langfuse.com/docs)。

## 七、相关资源

- [Spring AI Observability 文档](https://docs.spring.io/spring-ai/reference/observability/index.html)
- [Prometheus 官方文档](https://prometheus.io/docs/)
- [Langfuse 官方文档](https://langfuse.com/docs)
- [Micrometer 文档](https://micrometer.io/docs)

---

### 7.1 许可证

- **Prometheus**：Apache 2.0
- **Langfuse**：MIT
- **Spring AI**：Apache 2.0
- **本项目**：Apache 2.0

---

### 7.2 致谢

- **感谢 Prometheus 团队** 提供强大的开源监控系统
- **感谢 Langfuse 团队** 提供专业的 AI 可观察性平台
- **感谢 Spring AI 团队** 提供完善的监控集成框架
- **感谢开源社区** 提供丰富的技术资源

---

## 八、扩展场景

以下性能指标是场景目标，具体数据需要在自己的环境中测量。

### 8.1 生产环境监控

- **业务场景**：AI 应用生产监控
- **性能指标**：指标采集延迟 < 10ms，存储可扩展
- **技术方案**：Prometheus + Grafana 监控

### 8.2 Prompt 优化

- **业务场景**：Prompt 调试和版本对比
- **性能指标**：调用追踪实时，版本对比准确
- **技术方案**：Langfuse 追踪分析
