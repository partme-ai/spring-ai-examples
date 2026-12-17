# 23、Spring AI 增强扩展：集成 LLMs Free API

> 基于 Spring AI 框架实现与 LLMs Free API 的集成，提供多平台聚合服务、免费访问接口，支持 Kimi、通义千问、智谱清言、阶跃星辰等模型。

---

## 一、项目概述

**⚠️ 重要声明**

**仅限学习研究，禁止对外提供服务或商用，避免对官方造成服务压力，否则风险自担！**

本项目是 Spring AI 框架下集成 LLMs Free API 的示例，展示了如何在 Java/Spring Boot 应用中免费使用多个大模型平台。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-llmsfreeapi

**本地路径**：[`spring-ai-llmsfreeapi/`](../../../spring-ai-llmsfreeapi/)

### 1.2 核心功能

- **模型接入**：配置聚合服务的兼容接口地址和模型名称
- **文本生成**：通过 `/ask` 或提示模板获取模型回复
- **流式对话**：通过 `/v1/chat/completions` 逐段读取回答

---

## 二、技术栈

| 技术栈        | 版本  | 说明             |
|---------------|-------|------------------|
| Java          | 17+   | 编程语言         |
| Spring Boot   | 4.2.0 | 基础框架         |
| Spring AI     | 2.1.0 | AI 能力集成      |
| LLMs Free API | -     | 免费API聚合服务  |
| llms-free-api | -     | Node.js API 服务 |

### 2.1 开发环境

确保已安装：

- JDK 17+
- Maven 3.8+
- IntelliJ IDEA 或 Eclipse
- Node.js（用于部署 Free API 服务）

## 三、核心架构

### 3.1 LLMs Free API 简介

LLM Red Team 意为 LLM 大模型红队，该组织成立的愿景是通过各厂商大模型应用中已公开的信息挖掘潜在的安全问题并公开一些技术细节。

### 3.2 可用平台对比

| 平台                     | 仓库            | 特点                   |
|--------------------------|-----------------|------------------------|
| Moonshot AI（Kimi.ai）   | kimi-free-api   | 月之暗面 Kimi 模型     |
| 阶跃星辰（跃问StepChat） | step-free-api   | 阶跃星辰 StepChat 模型 |
| 阿里通义（Qwen）         | qwen-free-api   | 阿里通义千问模型       |
| ZhipuAI（智谱清言）      | glm-free-api    | 智谱 AI 模型           |
| 秘塔AI（metaso）         | metaso-free-api | 秘塔 AI 模型           |
| 聆心智能（Emohaa）       | emohaa-free-api | 聆心智能模型           |

### 3.3 核心特性

| 特性     | 说明                |
|----------|---------------------|
| 免费访问 | 提供免费的 API 访问 |
| 多平台   | 支持多个大模型平台  |
| 开源     | 组织开源维护        |
| 学习研究 | 仅限学习研究用途    |

### 3.4 项目结构

```
spring-ai-llmsfreeapi/
├── src/
│   ├── main/
│   │   ├── java/io/github/partmeai/llmsfreeapi/
│   │   │   ├── SpringAiLlmsFreeApiApplication.java
│   │   │   ├── controller/
│   │   │   │   └── ChatController.java
│   │   │   └── router/
│   │   │       └── RouterFunctionConfig.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── prompt.st
│   └── test/java/io/github/partmeai/llmsfreeapi/
│       └── SpringAiLlmsFreeApiApplicationTests.java
└── pom.xml
```

## 四、实现步骤

### 4.1 部署 Free API 服务

1. **选择 Free API 项目**（如 kimi-free-api）
2. **访问 GitHub 仓库**：https://github.com/LLM-Red-Team/
3. **按照项目 README 部署服务**
4. **获取服务的访问地址**（如 http://localhost:8000）

### 4.2 Maven 依赖

版本由父工程统一管理。下面是 `spring-ai-llmsfreeapi/pom.xml` 中的依赖。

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
spring.ai.openai.api-key=${LLMSFREEAPI_API_KEY:}
spring.ai.openai.base-url=${LLMSFREEAPI_BASE_URL:http://localhost:8000/v1}
spring.ai.openai.chat.options.model=${LLMSFREEAPI_MODEL:default}
spring.ai.openai.embedding.options.model=${LLMSFREEAPI_EMBED_MODEL:default}
```

将已经启动的聚合服务地址填入 `LLMSFREEAPI_BASE_URL`，再按服务端的约定配置 `LLMSFREEAPI_API_KEY` 和 `LLMSFREEAPI_MODEL`
。这里的 `default` 是模型占位值。项目只调用兼容服务，不会自动启动聚合服务。

### 4.4 对话服务

项目里的 `ChatController` 已经提供文本生成、提示模板和流式对话。第 4.4、4.5 节我们改用 `ChatClient`
练习如何把回复直接作为文本流返回。直接运行项目可以跳到第 4.7 节。

```java
package io.github.partmeai.llmsfreeapi.service;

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
package io.github.partmeai.llmsfreeapi.controller;

import io.github.partmeai.llmsfreeapi.service.ChatService;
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
package io.github.partmeai.llmsfreeapi;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SpringAiLlmsFreeApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiLlmsFreeApiApplication.class, args);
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
# 1. 先启动对应的 Free API 服务（在另一个终端）
# 2. 配置环境变量并启动 Spring 应用
export LLMSFREEAPI_BASE_URL=http://localhost:8000/v1
export LLMSFREEAPI_API_KEY=your-api-key
export LLMSFREEAPI_MODEL=kimi
# 在仓库根目录执行
mvn -pl spring-ai-common -am install -DskipTests
cd spring-ai-llmsfreeapi
mvn spring-boot:run
```

#### 4.7.2 打包部署

```bash
export LLMSFREEAPI_BASE_URL=http://localhost:8000/v1
export LLMSFREEAPI_API_KEY=your-api-key
export LLMSFREEAPI_MODEL=kimi
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-llmsfreeapi -am package
java -jar spring-ai-llmsfreeapi/target/spring-ai-llmsfreeapi-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

---

## 五、完整示例

### 5.1 API 接口说明

先用 `/v1/generate` 查看 `generation`。`/v1/prompt` 读取 `src/main/resources/prompt.st` 作为系统消息，不接收用户问题。需要动态传入问题时，可以试试
`/ask`。

```bash
curl -fsS -G 'http://localhost:8080/v1/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsS -G 'http://localhost:8080/ask' --data-urlencode 'question=介绍一下人工智能'
curl -fsSN -H "Accept: text/event-stream" --data-urlencode "message=讲个故事" http://localhost:8080/v1/chat/completions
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
  -d '{"message": "请介绍一下 LLMs Free API"}'
```

### 5.2 Java 客户端示例

这里由聚合服务和 `LLMSFREEAPI_MODEL` 决定使用哪个平台，客户端只向 `/api/chat` 提交 `message`。

```java
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.util.Map;

public class LLMsFreeClient {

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
# 1. 先启动对应的 Free API 服务
# 2. 启动 Spring 应用
export LLMSFREEAPI_BASE_URL=http://localhost:8000/v1
export LLMSFREEAPI_API_KEY=your-api-key
export LLMSFREEAPI_MODEL=kimi
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-llmsfreeapi -am package
java -jar spring-ai-llmsfreeapi/target/spring-ai-llmsfreeapi-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

### 6.2 简单测试

只运行项目时，先调用已有接口。

```bash
curl -fsS -G 'http://localhost:8080/v1/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
```

添加了扩展控制器后，还可以这样测试。

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "你好"}'
```

## 七、最佳实践

1. **仅供学习研究**：仅用于学习研究，不要用于生产环境
2. **遵守条款**：遵守各平台的使用条款
3. **合理使用**：避免对官方服务造成压力
4. **风险自担**：使用风险由使用者自行承担

### 7.1 平台推荐表

| 平台                | 推荐用途           |
|---------------------|--------------------|
| Kimi（Moonshot AI） | 长文档、专业内容   |
| 通义千问            | 中文内容、通用场景 |
| 智谱清言            | 中文对话、通用场景 |
| 阶跃星辰            | 对话交互、通用场景 |

### 7.2 服务连接问题

**Q: Free API 服务连接失败怎么办？**

- 确认 Free API 服务已启动
- 检查服务地址和端口配置
- 查看 Free API 服务的日志
- 确认本地网络连接正常

---

## 八、相关资源

- LLM Red Team GitHub：https://github.com/LLM-Red-Team
- Spring AI OpenAI：[Spring AI 参考文档](https://docs.spring.io/spring-ai/reference/)
- 示例模块：spring-ai-llmsfreeapi

### 8.1 许可证

本项目的许可说明见[仓库 README](../../../README.md#-许可证)。

### 8.2 致谢

- **感谢 LLM Red Team 组织** 提供免费的 API 聚合服务
- **感谢 Spring AI 团队** 提供集成框架支持
- **感谢开源社区** 提供丰富的技术资源

### 8.3 ⚠️ 免责声明

本项目仅用于学习和研究目的。禁止对外提供服务或商业用途，避免对官方服务造成压力。使用本服务所产生的任何后果，由使用者自行承担。
