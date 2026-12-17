# 40、Spring AI 增强扩展：集成 Prometheus

## 一、项目概述

Prometheus 是一个开源的监控系统，用于收集和存储时间序列数据。Spring AI 可以集成 Prometheus 来监控 AI
模型的性能和使用情况，帮助开发者了解模型的调用频率、响应时间、错误率等指标。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-observation-prometheus

**本地路径**：[`spring-ai-ollama-observation-prometheus/`](../../../spring-ai-ollama-observation-prometheus/)

### 1.2 核心功能

- **调用次数**：统计对话和嵌入模型的调用次数
- **响应时间**：查看累计耗时和统计窗口内的最大耗时
- **Token 用量**：通过 `/actuator/prometheus` 查看模型调用指标

## 二、技术栈

| 技术栈               | 版本  | 说明                             |
|----------------------|-------|----------------------------------|
| Java                 | 17+   | 编程语言                         |
| Spring Boot          | 4.2.0 | 应用框架                         |
| Spring AI            | 2.1.0 | AI 集成框架                      |
| Ollama               | -     | 本地运行大语言模型               |
| Micrometer           | -     | 收集模型调用和 JVM 指标          |
| Spring Boot Actuator | 4.2.0 | 提供 `/actuator/prometheus` 端点 |
| Prometheus           | -     | 采集和查询指标                   |

## 三、核心架构

### 3.1 监控指标

先调一次模型，再看 Prometheus 指标。项目使用 `OllamaChatModel` 和嵌入模型，我们可以从以下指标了解它们的使用情况。

- `gen_ai_client_operation_seconds_count` 记录调用次数。
- `gen_ai_client_operation_seconds_sum` 记录累计耗时，单位是秒。
- `gen_ai_client_operation_seconds_max` 记录统计窗口内的最大耗时。
- `gen_ai_client_token_usage_total` 记录模型返回的 Token 用量。

`gen_ai_operation_name` 可以区分 `chat` 和 `embedding`，`error` 用来区分正常调用和错误。模型没有返回用量时，不要用缺少的
Token 指标推算费用。

### 3.2 项目结构

```
spring-ai-ollama-observation-prometheus/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/io/github/partmeai/ollama/
    │   │   ├── SpringAiOllamaApplication.java
    │   │   └── controller/
    │   │       ├── ChatController.java
    │   │       └── EmbeddingController.java
    │   └── resources/application.properties
    └── test/java/io/github/partmeai/ollama/
        ├── SpringAiOllamaApplicationTests.java
        ├── OllamaChatTest.java
        └── OllamaEmbeddingTest.java
```

## 四、实现步骤

### 4.1 添加依赖

[父项目](../../../pom.xml) 统一管理 Spring AI BOM，也已经引入了 Actuator 和 Prometheus
注册表。下面列出[模块 POM](../../../spring-ai-ollama-observation-prometheus/pom.xml) 和父项目中与本例有关的依赖。

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-ollama</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
    <dependency>
        <groupId>io.micrometer</groupId>
        <artifactId>micrometer-registry-prometheus</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-autoconfigure-model-chat-observation</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-autoconfigure-model-embedding-observation</artifactId>
    </dependency>
</dependencies>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>2.1.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### 4.2 配置 Prometheus

在 `application.properties` 文件中配置 Prometheus 相关设置：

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

### 4.3 自定义指标

您可以添加自定义指标来监控特定的业务逻辑：

```java
package io.github.partmeai.ollama;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final Counter chatCounter;

    public ChatService(ChatClient.Builder builder, MeterRegistry meterRegistry) {
        this.chatClient = builder.build();
        this.chatCounter = meterRegistry.counter("spring.ai.custom.chat.calls");
    }

    public String chat(String message) {
        chatCounter.increment();

        Prompt prompt = new Prompt(List.of(
            new SystemMessage("You are a helpful assistant."),
            new UserMessage(message)
        ));

        return chatClient.prompt(prompt).call().content();
    }
}
```

## 五、完整示例

### 5.1 主应用类

```java
package io.github.partmeai.ollama;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringAiOllamaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiOllamaApplication.class, args);
    }

}
```

### 5.2 控制器类

项目中的 [ChatController](../../../spring-ai-ollama-observation-prometheus/src/main/java/io/github/partmeai/ollama/controller/ChatController.java)
调用 `OllamaChatModel`。下面另写一个控制器，保留 `/chat` 接口，调用第 4.3 节的服务，让自定义计数器记录请求次数。

```java
package io.github.partmeai.ollama;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ObservationChatController {

    private final ChatService service;

    public ObservationChatController(ChatService service) {
        this.service = service;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        return service.chat(message);
    }
}
```

## 六、测试方法

1. **启动应用**  先启动 Ollama 并确认已准备好 `qwen3:0.6b`，再从仓库根目录运行以下命令。

   ```bash
   mvn -pl spring-ai-ollama-observation-prometheus -am package
   java -jar spring-ai-ollama-observation-prometheus/target/spring-ai-ollama-observation-prometheus-1.0.0-SNAPSHOT.jar
   ```
2. **测试聊天功能**：
   ```bash
   curl -fsS -G http://localhost:8080/v1/generate --data-urlencode "message=Hello, how are you?"
   ```
3. **查看 Prometheus 指标**：
   ```bash
   curl -fsS http://localhost:8080/actuator/prometheus | grep "^gen_ai_client_"
   ```

如果加上了自定义指标，再执行下面的命令。每访问一次 `/chat`，计数器增加 1。`/v1/generate` 直接调用模型，不经过 `ChatService`。

```bash
curl -fsS -G http://localhost:8080/chat --data-urlencode "message=Hello, how are you?"
curl -fsS http://localhost:8080/actuator/prometheus | grep "^spring_ai_custom_chat_calls_total"
```

### 6.1 查看指标

启动应用后，您可以通过以下 URL 查看 Prometheus 指标：

- **Actuator 端点**：`http://localhost:8080/actuator/prometheus`
- **Prometheus 控制台**：如果您有部署 Prometheus 服务器，可以在控制台中查看指标

## 七、最佳实践

1. **指标命名**：使用统一的命名规范，例如 `spring_ai_*` 前缀
2. **指标粒度**：根据需要设置合适的指标粒度，避免过多的指标影响性能
3. **告警配置**：为关键指标设置告警，例如错误率超过阈值时
4. **监控面板**：使用 Grafana 等工具创建监控面板，直观展示指标
5. **性能优化**：定期清理过期指标，避免存储过多的历史数据

## 八、相关资源

- [Prometheus 官方文档](https://prometheus.io/docs/)
- [Spring Boot Actuator 官方文档](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
- [Micrometer 官方文档](https://micrometer.io/docs/)
- [Grafana 官方文档](https://grafana.com/docs/)

### 8.1 深度用法

如需更深入的监控配置和用法，请参考 [Spring AI 监控与可观察性](39、Spring%20AI%20增强扩展：监控与可观察性.md) 长文。