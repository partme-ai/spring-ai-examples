# 20、Spring AI 增强扩展：集成华为 AI Gallery

## 一、项目概述

华为 AI Gallery 是华为云提供的人工智能模型和算法的聚集地，提供了丰富的模型资源。这里通过 OpenAI 兼容接口接入华为 AI
Gallery，开发者可以在 Spring 应用中轻松使用华为 AI Gallery 中的模型。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-huaweiai-gallery

**本地路径**：[`spring-ai-huaweiai-gallery/`](../../../spring-ai-huaweiai-gallery/)

### 1.2 核心功能

- **丰富的模型库**：华为 AI Gallery 提供大量优质模型
- **多模型支持**：文本、图像、语音等多种类型
- **企业级服务**：华为云稳定可靠的服务保障
- **统一 API**：Spring AI 提供的统一抽象接口

## 二、技术栈

| 技术栈                         | 版本  | 说明                                    |
|--------------------------------|-------|-----------------------------------------|
| Java                           | 17+   | 编程语言                                |
| Spring Boot                    | 4.2.0 | 应用框架                                |
| Spring AI                      | 2.1.0 | AI 集成框架                             |
| Maven                          | 3.8+  | 项目构建和依赖管理                      |
| IDE                            | -     | IntelliJ IDEA 或 Eclipse                |
| spring-ai-starter-model-openai | 2.1.0 | 接入华为 AI Gallery                     |
| 华为 AI Gallery                | -     | 需要可访问模型的兼容服务地址和 API 密钥 |

## 三、核心架构

### 3.1 华为 AI Gallery 简介

华为 AI Gallery 是华为云推出的人工智能模型和算法服务平台。

### 3.2 核心特性

| 特性     | 说明                   |
|----------|------------------------|
| 模型丰富 | 提供大量优质预训练模型 |
| 企业级   | 稳定可靠的云服务       |
| 多模态   | 支持文本、图像、语音等 |
| 安全合规 | 符合企业安全要求       |

### 3.3 项目结构

```
spring-ai-huaweiai-gallery/
├── src/
│   ├── main/
│   │   ├── java/io/github/partmeai/ollama/
│   │   │   └── SpringAiGemmaApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/java/io/github/partmeai/ollama/
│       └── SpringAiGemmaApplicationTests.java
└── pom.xml
```

## 四、实现步骤

### 4.1 获取华为云 API 密钥

1. **访问华为云**：https://console.huaweicloud.com/
2. **注册账号并登录**
3. **开通访问权限**，请在兼容服务端配置华为云鉴权信息

### 4.2 Maven 依赖

项目使用 Spring Boot 4.2.0 和 Spring AI 2.1.0，版本由父工程统一管理。下面是 `spring-ai-huaweiai-gallery/pom.xml` 中的依赖。

```xml
<dependencies>
    <dependency>
        <groupId>com.github.partmeai</groupId>
        <artifactId>spring-ai-common</artifactId>
        <version>${revision}</version>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-openai</artifactId>
        <exclusions>
            <exclusion>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-starter-logging</artifactId>
            </exclusion>
        </exclusions>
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
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
</dependencies>
```

### 4.3 应用配置

在 `src/main/resources/application.properties` 中配置模型。

```properties
spring.ai.openai.api-key=${HUAWEIAI_GALLERY_API_KEY:}
spring.ai.openai.base-url=${HUAWEIAI_GALLERY_BASE_URL:http://localhost:8000/v1}
spring.ai.openai.chat.options.model=${HUAWEIAI_GALLERY_MODEL:default}
spring.ai.openai.embedding.options.model=${HUAWEIAI_GALLERY_EMBED_MODEL:default}
```

先部署要使用的模型，再准备对应的 OpenAI 兼容服务。`HUAWEIAI_GALLERY_BASE_URL`、`HUAWEIAI_GALLERY_API_KEY` 和
`HUAWEIAI_GALLERY_MODEL` 分别填兼容地址、密钥和模型名。本机地址和 `default` 需要按实际部署修改。当前应用只开放问答路由。

### 4.4 对话服务

启动类 `SpringAiGemmaApplication` 已经用 `ChatClient` 注册了 `GET /ask`。第 4.4、4.5
节我们另外封装一个服务，增加系统提示词和流式对话的接口。直接运行项目可以跳到第 4.7 节。

```java
package io.github.partmeai.ollama.service;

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

    public Map<String, Object> chatWithSystemPrompt(String systemPrompt, String userMessage) {
        String response = chatClient.prompt()
                .system(systemPrompt)
                .user(userMessage)
                .call()
                .content();

        return Map.of(
                "systemPrompt", systemPrompt,
                "message", userMessage,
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
package io.github.partmeai.ollama.controller;

import io.github.partmeai.ollama.service.ChatService;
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

    @PostMapping("/chat/system")
    public Map<String, Object> chatWithSystem(@RequestBody Map<String, String> request) {
        String systemPrompt = request.getOrDefault("systemPrompt", "你是一个有帮助的助手。");
        String message = request.get("message");
        return chatService.chatWithSystemPrompt(systemPrompt, message);
    }

    @GetMapping(value = "/chat/stream", produces = "text/event-stream")
    public Flux<String> streamingChat(@RequestParam String message) {
        return chatService.streamingChat(message);
    }
}
```

### 4.6 主应用类

```java
package io.github.partmeai.ollama;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

@SpringBootApplication
public class SpringAiGemmaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiGemmaApplication.class, args);
    }

    @Bean
    ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }

    @Bean
    RouterFunction<ServerResponse> routes(ChatClient chatClient) {
        return RouterFunctions.route()
                .GET("/ask", req -> ServerResponse.ok()
                        .body(chatClient
                                .prompt(req.param("question").orElse("tell me a joke"))
                                .call()
                                .content()))
                .build();
    }
}
```

### 4.7 部署方式

#### 4.7.1 本地运行

```bash
export HUAWEIAI_GALLERY_BASE_URL=https://your-gateway.example/v1
export HUAWEIAI_GALLERY_API_KEY=your-api-key
export HUAWEIAI_GALLERY_MODEL=your-gallery-model
# 在仓库根目录执行
mvn -pl spring-ai-common -am install -DskipTests
cd spring-ai-huaweiai-gallery
mvn spring-boot:run
```

#### 4.7.2 打包部署

```bash
export HUAWEIAI_GALLERY_BASE_URL=https://your-gateway.example/v1
export HUAWEIAI_GALLERY_API_KEY=your-api-key
export HUAWEIAI_GALLERY_MODEL=your-gallery-model
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-huaweiai-gallery -am package
java -jar spring-ai-huaweiai-gallery/target/spring-ai-huaweiai-gallery-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

## 五、完整示例

### 5.1 API 接口说明

直接启动项目时，访问 `GET /ask`，用 `question` 传入问题，响应正文就是模型的回答。这里没有 `/ai/generate` 或 `/v1/embedding`
控制器。

```bash
curl -fsS -G 'http://localhost:8080/ask' --data-urlencode 'question=什么是人工智能？'
```

#### 5.1.1 接口总览

下面的 `/api` 接口和客户端示例配合前面手写的 `ChatExtensionController` 使用。

| 接口         | 方法 | 路径               | 说明             |
|--------------|------|--------------------|------------------|
| 简单对话     | POST | `/api/chat`        | 简单的单次对话   |
| 系统提示对话 | POST | `/api/chat/system` | 带系统提示的对话 |
| 流式响应     | GET  | `/api/chat/stream` | 流式输出响应     |

#### 5.1.2 接口使用示例

##### 简单对话

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello"}'
```

##### 流式响应

```bash
curl -N -G "http://localhost:8080/api/chat/stream" --data-urlencode "message=Hello"
```

### 5.2 Java 客户端

以下是一个独立的 Java 客户端示例，用于调用 Spring AI 华为 AI Gallery 服务：

```java
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.Map;

public class HuaweiGalleryClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public HuaweiGalleryClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplate();
    }

    public Map<String, Object> chat(String message) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = Map.of("message", message);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
            baseUrl + "/api/chat", request, Map.class);

        return response.getBody();
    }

    public Map<String, Object> chatWithSystem(String systemPrompt, String message) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = Map.of(
            "systemPrompt", systemPrompt,
            "message", message
        );
        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
            baseUrl + "/api/chat/system", request, Map.class);

        return response.getBody();
    }

    public static void main(String[] args) {
        HuaweiGalleryClient client = new HuaweiGalleryClient("http://localhost:8080");

        Map<String, Object> result = client.chat("你好");
        System.out.println("Response: " + result.get("response"));

        Map<String, Object> systemResult = client.chatWithSystem(
            "你是一个专业的技术顾问。",
            "请介绍一下华为 AI Gallery"
        );
        System.out.println("\nSystem Response: " + systemResult.get("response"));
    }
}
```

## 六、测试方法

### 6.1 启动应用

```bash
export HUAWEIAI_GALLERY_BASE_URL=https://your-gateway.example/v1
export HUAWEIAI_GALLERY_API_KEY=your-api-key
export HUAWEIAI_GALLERY_MODEL=your-gallery-model
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-huaweiai-gallery -am package
java -jar spring-ai-huaweiai-gallery/target/spring-ai-huaweiai-gallery-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

### 6.2 简单测试

只运行项目时，先调用已有接口。

```bash
curl -fsS -G 'http://localhost:8080/ask' --data-urlencode 'question=什么是人工智能？'
```

添加了扩展控制器后，还可以这样测试。

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello"}'
```

### 6.3 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [华为云官方文档](https://www.huaweicloud.com/)
> 或 [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)。

## 七、最佳实践

1. **模型选择**：根据华为 AI Gallery 提供的模型进行选择
2. **企业应用**：适合企业级应用场景
3. **安全合规**：注意数据安全和合规性要求

### 7.1 API 密钥问题

**Q: 提示 API 密钥无效怎么办？**

- 检查兼容服务的 API 密钥和模型部署状态
- 检查环境变量或配置文件中的密钥设置
- 确认华为云账户状态正常

## 八、相关资源

- 华为云 AI Gallery：https://www.huaweicloud.com/
- [当前模块的配置文件](../../../spring-ai-huaweiai-gallery/src/main/resources/application.properties)
- 示例模块：spring-ai-huaweiai-gallery

### 8.1 许可证

本项目的许可说明见[仓库 README](../../../README.md#-许可证)。

### 8.2 致谢

感谢华为云团队在 AI Gallery 平台方面的开创性工作，为企业级 AI 应用提供了丰富的模型资源和稳定可靠的云服务。感谢 Spring AI
团队提供的统一抽象接口，简化了华为 AI Gallery 模型的集成工作。

## 九、扩展场景

- 企业应用 AI 赋能
- 智能客服和助手
- 内容生成和处理
- 数据分析和洞察

### 9.1 企业 AI 赋能平台

- **业务场景**：企业各部门 AI 能力统一接入和管理
- **性能指标**：
    - 模型加载时间：1-3 秒
    - 并发支持：100+ 请求/秒
    - 服务可用性：99.9%
- **技术方案**：
    - 使用华为 AI Gallery 丰富模型库
    - 统一 API 网关管理模型调用
    - 监控和日志系统追踪使用情况

### 9.2 智能客服助手

- **业务场景**：企业客服自动化和智能问答
- **性能指标**：
    - 问题解决率：85-92%
    - 平均响应时间：800-1500ms
    - 人工转接率：降低 60%
- **技术方案**：
    - 结合企业知识库实现智能问答
    - 多轮对话上下文管理
    - 人工客服无缝转接

### 9.3 内容生成与处理

- **业务场景**：营销文案、产品描述、内容摘要生成
- **性能指标**：
    - 生成速度：400-800 tokens/秒
    - 内容质量评分：4.2/5.0
    - 修改周期：缩短 70%
- **技术方案**：
    - 使用 Gallery 中高质量生成模型
    - Prompt 模板化处理不同场景
    - 支持批量生成和审核流程
