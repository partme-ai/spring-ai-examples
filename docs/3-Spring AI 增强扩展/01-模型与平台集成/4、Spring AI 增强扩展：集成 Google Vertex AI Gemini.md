# 4、Spring AI 增强扩展：集成 Google Vertex AI Gemini

> 基于 Spring AI 框架实现与 Google Vertex AI Gemini 的集成，演示文本生成和嵌入计算，介绍图像理解、音频处理等多模态能力。

---

## 一、项目概述

本项目是 Spring AI 框架下集成 Google Vertex AI Gemini 的示例，展示了如何在 Java/Spring Boot 应用中使用 Gemini 系列多模态模型。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-vertexai-gemini

**本地路径**：[`spring-ai-vertexai-gemini/`](../../../spring-ai-vertexai-gemini/)

### 1.2 核心功能

- **Gemini 系列模型**：Gemini Pro、Gemini Ultra 等多种模型
- **强大多模态能力**：支持文本、图像、音频等多模态交互
- **企业级服务**：Google Cloud 稳定可靠的服务保障
- **工具调用**：支持函数调用和工具集成
- **流式响应**：支持实时流式输出
- **统一 API**：Spring AI 提供的统一抽象接口

## 二、技术栈

| 技术栈                               | 版本  | 说明                     |
|--------------------------------------|-------|--------------------------|
| Java                                 | 17+   | 编程语言                 |
| Spring Boot                          | 4.2.0 | 基础框架                 |
| Spring AI                            | 2.1.0 | AI 能力集成              |
| Google Vertex AI                     | -     | Google Cloud AI 平台     |
| spring-ai-starter-model-google-genai | -     | Spring AI Vertex AI 集成 |

### 2.1 开发环境

确保已安装：

- JDK 17+
- Maven 3.8+
- IntelliJ IDEA 或 Eclipse
- Google Cloud 账号和凭证

## 三、核心架构

### 3.1 Google Vertex AI Gemini 简介

Google Vertex AI 是 Google Cloud 提供的企业级 AI 平台，包含 Gemini 系列多模态大语言模型。

### 3.2 可用模型对比

| 模型         | 特点                   | 适用场景             |
|--------------|------------------------|----------------------|
| Gemini Pro   | 综合能力强，支持多模态 | 通用对话、多模态任务 |
| Gemini Ultra | 能力最强，支持复杂任务 | 复杂任务、专业应用   |

### 3.3 核心特性

| 特性        | 说明                         |
|-------------|------------------------------|
| 多模态      | 支持文本、图像、音频等多模态 |
| 企业级      | Google Cloud 稳定可靠的服务  |
| 工具调用    | 原生支持函数调用             |
| Google 生态 | 与 Google Cloud 生态集成     |

### 3.4 项目结构

```
spring-ai-vertexai-gemini/
├── src/
│   ├── main/
│   │   ├── java/io/github/partmeai/vertexai/
│   │   │   ├── SpringAiVertexAiApplication.java
│   │   │   ├── aisql/
│   │   │   │   ├── Answer.java
│   │   │   │   └── SqlController.java
│   │   │   ├── controller/
│   │   │   │   ├── ChatController.java
│   │   │   │   └── EmbeddingController.java
│   │   │   ├── exception/
│   │   │   │   ├── SqlGenerationException.java
│   │   │   │   └── SqlGenerationExceptionHandler.java
│   │   │   └── functions/
│   │   │       ├── FunctionConfig.java
│   │   │       ├── GetWeatherFunction.java
│   │   │       └── PconlineRegionFunction.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── data.sql
│   │       ├── schema.sql
│   │       └── sql-prompt-template.st
│   └── test/java/io/github/partmeai/vertexai/
│       └── SpringAiZhipuAiApplicationTests.java
└── pom.xml
```

## 四、实现步骤

### 4.1 获取 Google Cloud 凭证

1. **访问 Google Cloud Console**：https://console.cloud.google.com/
2. **注册账号并登录**
3. **启用 Vertex AI API**
4. **创建服务账号并获取 JSON 凭证**
5. **确保账号有足够的配额**

### 4.2 Maven 依赖

版本由父工程统一管理。下面是 `spring-ai-vertexai-gemini/pom.xml` 中的依赖。

```xml
<dependencies>
    <dependency>
        <groupId>com.github.partmeai</groupId>
        <artifactId>spring-ai-common</artifactId>
        <version>${revision}</version>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-autoconfigure-retry</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-chat-memory</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-log4j2</artifactId>
    </dependency>
    <dependency>
        <groupId>com.github.xiaoymin</groupId>
        <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
        <exclusions>
            <exclusion>
                <groupId>org.springdoc</groupId>
                <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            </exclusion>
        </exclusions>
    </dependency>
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>${springdoc.version}</version>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-tomcat</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-devtools</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>testcontainers-ollama</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>testcontainers-typesense</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>testcontainers-junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-google-genai</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-google-genai-embedding</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-jdbc</artifactId>
    </dependency>
    <dependency>
        <groupId>com.github.jsqlparser</groupId>
        <artifactId>jsqlparser</artifactId>
        <version>5.4</version>
    </dependency>
</dependencies>
```

### 4.3 应用配置

在 `src/main/resources/application.properties` 中配置模型。

```properties
spring.ai.google.genai.project-id=${GOOGLE_CLOUD_PROJECT:}
spring.ai.google.genai.location=${GOOGLE_CLOUD_LOCATION:us-central1}
spring.ai.google.genai.chat.options.model=${GEMINI_MODEL:gemini-2.5-flash}
spring.ai.google.genai.embedding.project-id=${GOOGLE_CLOUD_PROJECT:}
spring.ai.google.genai.embedding.location=${GOOGLE_CLOUD_LOCATION:us-central1}
spring.ai.google.genai.embedding.options.model=${GEMINI_EMBED_MODEL:gemini-embedding-001}
```

项目保留了 Vertex AI 的模块名，对话和嵌入分别由 Google GenAI 的两个 Starter 提供。两处配置共用项目 ID 和区域。使用服务账号时，把
JSON 文件路径放到 `GOOGLE_APPLICATION_CREDENTIALS` 中，已经配置应用默认凭证的可以跳过这一步。

### 4.4 对话服务

项目里的 `ChatController` 接收文本消息。下面我们再用 `ChatClient` 封装对话和流式输出，第 4.4、4.5
节是扩展示例。图片和音频实验还需要另外传入媒体内容。直接运行项目可以跳到第 4.7 节。

```java
package io.github.partmeai.vertexai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Map;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public Map<String, Object> chat(String message) {
        String response = chatClient.prompt()
                .user(message)
                .call()
                .content();

        return Map.of(
                "message", message,
                "response", response
        );
    }

    public Flux<String> streamingChat(String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }
}
```

### 4.5 REST 控制器

```java
package io.github.partmeai.vertexai.controller;

import io.github.partmeai.vertexai.service.ChatService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ChatExtensionController {

    private final ChatService chatService;

    public ChatExtensionController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public Map<String, Object> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        return chatService.chat(message);
    }

    @GetMapping(value = "/chat/stream", produces = "text/event-stream")
    public Flux<String> streamingChat(@RequestParam String message) {
        return chatService.streamingChat(message);
    }
}
```

### 4.6 主应用类

```java
package io.github.partmeai.vertexai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

@SpringBootApplication
public class SpringAiVertexAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiVertexAiApplication.class, args);
    }

    @Bean
    RouterFunction<ServerResponse> routes(ChatClient chatClient) {
        return RouterFunctions.route()
            .GET("/ask", req ->
                ServerResponse.ok().body(
                    chatClient.prompt(req.param("question")
                            .orElse("tell me a joke"))
                            .call()
                            .content()))
            .build();
    }


    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
```

### 4.7 部署方式

#### 4.7.1 本地运行

```bash
export GOOGLE_CLOUD_PROJECT=your-project-id
export GOOGLE_CLOUD_LOCATION=us-central1
export GOOGLE_APPLICATION_CREDENTIALS=/path/to/credentials.json
# 在仓库根目录执行
mvn -pl spring-ai-common -am install -DskipTests
cd spring-ai-vertexai-gemini
mvn spring-boot:run
```

#### 4.7.2 打包部署

```bash
export GOOGLE_CLOUD_PROJECT=your-project-id
export GOOGLE_CLOUD_LOCATION=us-central1
export GOOGLE_APPLICATION_CREDENTIALS=/path/to/credentials.json
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-vertexai-gemini -am package
java -jar spring-ai-vertexai-gemini/target/spring-ai-vertexai-gemini-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

---

## 五、完整示例

### 5.1 API 接口说明

先试一下项目的文本生成和嵌入接口，分别查看 `success`、`generation` 和 `embeddings`。项目还提供了 `GET /ask?question=Hello`
和 `POST /sql`，后者接收带 `question` 的 JSON 对象。

```bash
curl -fsS -G 'http://localhost:8080/ai/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsS -G 'http://localhost:8080/v1/embedding' --data-urlencode 'message=春天来了'
```

#### 5.1.1 接口总览

下面的 `/api` 接口和客户端示例配合前面手写的 `ChatExtensionController` 使用。

| 接口     | 方法 | 路径               | 说明           |
|----------|------|--------------------|----------------|
| 简单对话 | POST | `/api/chat`        | 简单的单次对话 |
| 流式响应 | GET  | `/api/chat/stream` | 流式输出响应   |

#### 5.1.2 接口使用示例

##### 简单对话

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "请介绍一下 Google Gemini"}'
```

### 5.2 Java 客户端示例

```java
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.util.Map;

public class VertexAIClient {

    private static final String BASE_URL = "http://localhost:8080";
    private final RestTemplate restTemplate = new RestTemplate();

    public String chat(String message) {
        Map<String, Object> result = chatCompletion(Map.of("message", message));
        return (String) result.get("response");
    }

    public Map<String, Object> chatCompletion(Map<String, Object> request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
        return restTemplate.postForObject(BASE_URL + "/api/chat", entity, Map.class);
    }
}
```

## 六、测试方法

### 6.1 启动应用

```bash
export GOOGLE_CLOUD_PROJECT=your-project-id
export GOOGLE_CLOUD_LOCATION=us-central1
export GOOGLE_APPLICATION_CREDENTIALS=/path/to/credentials.json
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-vertexai-gemini -am package
java -jar spring-ai-vertexai-gemini/target/spring-ai-vertexai-gemini-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

### 6.2 简单测试

只运行项目时，先调用已有接口。

```bash
curl -fsS -G 'http://localhost:8080/ai/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
```

添加了扩展控制器后，还可以这样测试。

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello"}'
```

### 6.3 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [Google Vertex AI 官方文档](https://cloud.google.com/vertex-ai)
> 或 [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)。

## 七、最佳实践

1. **模型选择**：
    - 通用对话：gemini-pro
    - 复杂任务：gemini-ultra

2. **多模态应用**：充分利用 Gemini 的多模态能力

3. **Google Cloud 集成**：与 Google Cloud 生态系统集成

### 7.1 模型推荐表

| 场景     | 推荐模型     |
|----------|--------------|
| 通用对话 | gemini-pro   |
| 复杂任务 | gemini-ultra |

### 7.2 凭证配置问题

**Q: Google Cloud 凭证配置无效怎么办？**

- 确认凭证 JSON 文件路径正确
- 检查环境变量配置
- 确认已启用 Vertex AI API
- 确认服务账号有足够权限

---

## 八、相关资源

- Google Vertex AI 官方文档：https://cloud.google.com/vertex-ai
- [本例的 Google GenAI 依赖](../../../spring-ai-vertexai-gemini/pom.xml)
- 示例模块：spring-ai-vertexai-gemini

### 8.1 许可证

本项目的许可说明见[仓库 README](../../../README.md#-许可证)。

### 8.2 致谢

- **感谢 Google Vertex AI 团队** 提供强大的多模态 AI 平台
- **感谢 Spring AI 团队** 提供 Vertex AI 集成框架
- **感谢开源社区** 提供丰富的技术资源

## 九、扩展场景

- 多模态智能客服和助手
- 多模态内容生成和创作
- 图像理解和分析
- 知识问答系统
- 企业级多模态应用
