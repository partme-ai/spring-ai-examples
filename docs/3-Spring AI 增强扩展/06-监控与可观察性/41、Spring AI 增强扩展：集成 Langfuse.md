# 41、Spring AI 增强扩展：集成 Langfuse

## 一、项目概述

LangFuse 是一个开源的 LLM 应用可观测性平台，用于跟踪、评估和改进 AI 应用。Spring AI 可以集成 LangFuse 来监控 AI
模型的性能、提示效果和用户反馈，帮助开发者优化 AI 应用。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-observation-langfuse

**本地路径**：[`spring-ai-ollama-observation-langfuse/`](../../../spring-ai-ollama-observation-langfuse/)

### 1.2 核心功能

- **调用追踪**：记录对话和嵌入模型的调用链路
- **耗时分析**：查看模型调用的开始时间、结束时间和耗时
- **追踪数据导出**：通过 OTLP 将采样到的追踪数据发送到 Langfuse

## 二、技术栈

| 技术栈        | 版本  | 说明                         |
|---------------|-------|------------------------------|
| Java          | 17+   | 编程语言                     |
| Spring Boot   | 4.2.0 | 应用框架                     |
| Spring AI     | 2.1.0 | AI 集成框架                  |
| Ollama        | -     | 本地运行大语言模型           |
| OpenTelemetry | -     | 通过 OTLP 导出调用链路       |
| Langfuse      | -     | 查看模型调用、耗时和错误信息 |

## 三、核心架构

### 3.1 追踪 AI 调用

项目通过 OpenTelemetry 导出追踪数据。我们可以在 LangFuse 中查看以下信息，具体取决于采样和上报内容。

- **提示和响应**：项目没有默认记录完整的输入和输出，采集正文前要考虑敏感信息
- **调用时间**：开始时间、结束时间、持续时间
- **模型信息**：使用的模型名称和参数
- **错误信息**：失败的调用可能包含错误类型

### 3.2 评估指标

LangFuse 提供了多种评估指标。成本、质量和用户反馈还需要对应的模型价格、评分或反馈数据。

- **延迟**：API 调用的响应时间
- **成本**：API 调用的费用
- **质量**：响应质量评估
- **用户反馈**：收集用户对响应的反馈

### 3.3 项目结构

```
spring-ai-ollama-observation-langfuse/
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

### 4.1 获取 LangFuse API 密钥

首先，您需要在 LangFuse 注册账号并获取 API 密钥：

1. 访问 [LangFuse 官网](https://langfuse.com/)
2. 注册账号并登录
3. 创建项目并获取 API 密钥

### 4.2 添加依赖

[父项目](../../../pom.xml) 统一管理 Spring AI BOM，这个模块用 Spring Boot 的 OpenTelemetry Starter
导出追踪数据。下面列出[模块 POM](../../../spring-ai-ollama-observation-langfuse/pom.xml) 和父项目中与本例有关的依赖。

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-ollama</artifactId>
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
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-opentelemetry</artifactId>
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

### 4.3 配置 LangFuse

在 `application.properties` 文件中配置 LangFuse 相关设置：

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

`LANGFUSE_OTLP_ENDPOINT` 填接收端的完整追踪地址，`LANGFUSE_OTLP_AUTH` 填完整的 Authorization 请求头值。使用 Basic 认证时，值为
`Basic ` 加上 `publicKey:secretKey` 的 Base64 编码。通过环境变量注入，避免把密钥写入代码和日志。

### 4.4 提示管理

先用下面的扩展示例把系统提示词放到 `ChatService` 里。这里仍然使用本地字符串。要用 LangFuse 的提示管理和版本控制，还要按名称和版本读取已发布的提示，再传给
`SystemMessage`。

```java
package io.github.partmeai.ollama;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String chat(String message) {
        // 这里先使用本地提示词
        String systemPrompt = "You are a helpful assistant.";
        
        Prompt prompt = new Prompt(List.of(
            new SystemMessage(systemPrompt),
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

项目中的 [ChatController](../../../spring-ai-ollama-observation-langfuse/src/main/java/io/github/partmeai/ollama/controller/ChatController.java)
调用 `OllamaChatModel`。下面另写一个控制器，保留 `/chat` 接口，调用第 4.4 节的服务，用我们自己的系统提示词来回答问题。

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
   mvn -pl spring-ai-ollama-observation-langfuse -am package
   java -jar spring-ai-ollama-observation-langfuse/target/spring-ai-ollama-observation-langfuse-1.0.0-SNAPSHOT.jar
   ```
2. **测试聊天功能**：
   ```bash
   curl -fsS -G http://localhost:8080/v1/generate --data-urlencode "message=Hello, how are you?"
   ```
3. **查看 LangFuse 控制台**：登录 LangFuse 控制台查看追踪数据

如果还写了第 5.2 节的扩展控制器，也可以执行
`curl -G http://localhost:8080/chat --data-urlencode "message=Hello, how are you?"`。

### 6.1 查看追踪数据

启动应用后，您可以在 LangFuse 控制台中查看追踪数据：

- **追踪列表**：核对已采样并成功写入的请求时间、操作和模型
- **详细信息**：查看耗时和错误信息。只有接收端能查到对应的 trace，才能确认本次上报成功
- **分析仪表板**：性能和质量的分析图表

## 七、最佳实践

1. **提示版本控制**：使用 LangFuse 的提示管理功能，版本控制提示
2. **评估指标设置**：根据业务需求设置合适的评估指标
3. **用户反馈收集**：集成用户反馈系统，收集用户对响应的评价
4. **性能优化**：根据 LangFuse 的分析结果，优化提示和模型参数
5. **错误监控**：设置错误告警，及时发现和处理问题

## 八、相关资源

- [LangFuse 官方文档](https://docs.langfuse.com/)
- [Spring AI 官方文档](https://spring.io/projects/spring-ai)
- [LangFuse GitHub 仓库](https://github.com/langfuse/langfuse)

### 8.1 深度用法

如需更深入的监控配置和用法，请参考 [Spring AI 监控与可观察性](39、Spring%20AI%20增强扩展：监控与可观察性.md) 长文。