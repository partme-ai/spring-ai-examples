# 13、Spring AI 增强扩展：集成 MiniMax

> 基于 Spring AI 框架实现与 MiniMax 的集成，提供强大的中文大语言模型、文本生成、对话交互、工具调用等功能，支持中文智能客服和内容创作。

---

## 一、项目概述

本项目是 Spring AI 框架下集成 MiniMax 的示例，展示了如何在 Java/Spring Boot 应用中使用 MiniMax 系列模型进行文本生成和对话。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-minimax

**本地路径**：[`spring-ai-minimax/`](../../../spring-ai-minimax/)

### 1.2 核心功能

- **MiniMax 系列模型**：提供强大的大语言模型
- **强大中文能力**：在中文理解和生成方面表现出色
- **工具调用**：支持函数调用和工具集成
- **流式响应**：支持实时流式输出
- **统一 API**：Spring AI 提供的统一抽象接口

## 二、技术栈

| 技术栈                         | 版本  | 说明                   |
|--------------------------------|-------|------------------------|
| Java                           | 17+   | 编程语言               |
| Spring Boot                    | 4.2.0 | 基础框架               |
| Spring AI                      | 2.1.0 | AI 能力集成            |
| MiniMax API                    | -     | MiniMax 大语言模型     |
| spring-ai-starter-model-openai | -     | Spring AI MiniMax 集成 |

### 2.1 开发环境

确保已安装：

- JDK 17+
- Maven 3.8+
- IntelliJ IDEA 或 Eclipse
- MiniMax API 密钥

## 三、核心架构

### 3.1 MiniMax 简介

MiniMax 是中国的人工智能公司，提供强大的大语言模型。

### 3.2 核心特性

| 特性     | 说明                     |
|----------|--------------------------|
| 中文能力 | 强大的中文理解和生成能力 |
| 工具调用 | 原生支持函数调用         |
| 本地优化 | 针对中文场景优化         |
| 快速响应 | 响应速度快               |

### 3.3 项目结构

```
spring-ai-minimax/
├── src/
│   ├── main/
│   │   ├── java/io/github/partmeai/zhipuai/
│   │   │   ├── SpringAiZhipuAiApplication.java
│   │   │   ├── controller/
│   │   │   │   ├── ChatController.java
│   │   │   │   └── EmbeddingController.java
│   │   │   └── router/
│   │   │       └── RouterFunctionConfig.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/java/io/github/partmeai/zhipuai/
│       └── SpringAiZhipuAiApplicationTests.java
└── pom.xml
```

## 四、实现步骤

### 4.1 获取 MiniMax API 密钥

1. **访问 MiniMax 开放平台**：https://platform.minimaxi.com/
2. **注册账号并登录**
3. **创建应用并获取 API Key**
4. **确保账号有足够的余额或使用额度**

### 4.2 Maven 依赖

版本由父工程统一管理。下面是 `spring-ai-minimax/pom.xml` 中的依赖。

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
        <artifactId>spring-ai-starter-model-openai</artifactId>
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
spring.ai.openai.api-key=${MINIMAX_API_KEY:}
spring.ai.openai.base-url=${MINIMAX_BASE_URL:https://api.minimax.io/v1}
spring.ai.openai.chat.options.model=${MINIMAX_MODEL:MiniMax-Text-01}
spring.ai.openai.embedding.options.model=${MINIMAX_EMBED_MODEL:default}
```

这里使用 MiniMax 的 OpenAI 兼容接口。`MINIMAX_MODEL` 默认取 `MiniMax-Text-01`，请按账号开通的模型调整。测试嵌入前还需要确认服务提供此接口，并给
`MINIMAX_EMBED_MODEL` 设置有效模型名。

### 4.4 对话服务

项目里的 `ChatController` 直接调用 `ChatModel`。第 4.4、4.5 节我们再用 `ChatClient` 封装一套接收 JSON
消息、返回文本或流式内容的接口。直接运行项目可以跳到第 4.7 节。

```java
package io.github.partmeai.zhipuai.service;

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
package io.github.partmeai.zhipuai.controller;

import io.github.partmeai.zhipuai.service.ChatService;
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
package io.github.partmeai.zhipuai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SpringAiZhipuAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiZhipuAiApplication.class, args);
    }

    @Bean
    ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}
```

### 4.7 部署方式

#### 4.7.1 本地运行

```bash
export MINIMAX_API_KEY=your-api-key
# 在仓库根目录执行
mvn -pl spring-ai-common -am install -DskipTests
cd spring-ai-minimax
mvn spring-boot:run
```

#### 4.7.2 打包部署

```bash
export MINIMAX_API_KEY=your-api-key
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-minimax -am package
java -jar spring-ai-minimax/target/spring-ai-minimax-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

---

## 五、完整示例

### 5.1 API 接口说明

启动类保留了 `SpringAiZhipuAiApplication` 这个名字。通过下面两个接口，我们可以对比 `generation` 中的完整回答和
`Flux<ChatResponse>` 中的分段结果。

```bash
curl -fsS -G 'http://localhost:8080/ai/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsSN -H "Accept: text/event-stream" -G 'http://localhost:8080/ai/generateStream' --data-urlencode 'message=讲个故事'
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
  -d '{"message": "请介绍一下 MiniMax"}'
```

### 5.2 Java 客户端示例

```java
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.util.Map;

public class MiniMaxClient {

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
export MINIMAX_API_KEY=your-api-key
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-minimax -am package
java -jar spring-ai-minimax/target/spring-ai-minimax-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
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
  -d '{"message": "你好"}'
```

### 6.3 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [MiniMax 官方文档](https://platform.minimaxi.com/document)
> 或 [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)。

## 七、最佳实践

1. **模型选择**：根据 MiniMax 提供的模型进行选择
2. **提示工程**：使用中文提示词获得更好效果
3. **应用场景**：中文智能客服、内容生成

### 7.1 API 密钥问题

**Q: 提示 API 密钥无效怎么办？**

- 确认 API 密钥正确且有效
- 检查环境变量或配置文件中的密钥设置
- 确保账号有足够的余额或使用额度

---

## 八、相关资源

- MiniMax 开放平台：https://platform.minimaxi.com/
- [MiniMax 模块配置](../../../spring-ai-minimax/src/main/resources/application.properties)
- 示例模块：spring-ai-minimax

### 8.1 许可证

本项目的许可说明见[仓库 README](../../../README.md#-许可证)。

### 8.2 致谢

- **感谢 MiniMax 团队** 提供强大的中文大语言模型
- **感谢 Spring AI 团队** 提供 MiniMax 集成框架
- **感谢开源社区** 提供丰富的技术资源

## 九、扩展场景

- 中文智能客服和助手
- 中文内容生成和创作
- 企业内部知识库
- 知识问答系统
- 中文对话应用
