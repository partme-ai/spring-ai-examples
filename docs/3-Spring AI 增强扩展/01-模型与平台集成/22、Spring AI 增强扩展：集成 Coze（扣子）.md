# 22、Spring AI 增强扩展：集成 Coze（扣子）

> 基于 Spring AI 框架实现与 Coze（扣子）平台的集成，提供丰富的模型生态、工具集成、工作流编排、多渠道发布等功能，支持智能客服和企业助手应用。

---

## 一、项目概述

本项目是 Spring AI 框架下集成 Coze 平台的示例，展示了如何在 Java/Spring Boot 应用中使用 Coze 的各种功能。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-coze

**本地路径**：[`spring-ai-coze/`](../../../spring-ai-coze/)

### 1.2 核心功能

- **丰富的模型生态**：支持多种国内外大语言模型
- **工具集成**：内置丰富的插件和工具生态
- **工作流编排**：可视化的 Bot 编排能力
- **多渠道发布**：支持多种平台一键发布
- **统一 API**：Spring AI 提供的统一抽象接口
- **中文优化**：针对中文场景的深度优化

## 二、技术栈

| 技术栈                         | 版本  | 说明                 |
|--------------------------------|-------|----------------------|
| Java                           | 17+   | 编程语言             |
| Spring Boot                    | 4.2.0 | 基础框架             |
| Spring AI                      | 2.1.0 | AI 能力集成          |
| Coze                           | -     | 字节跳动 AI 对话平台 |
| spring-ai-starter-model-openai | -     | 调用扣子的兼容服务   |

### 2.1 开发环境

确保已安装：

- JDK 17+
- Maven 3.8+
- IntelliJ IDEA 或 Eclipse
- Coze 平台账号

## 三、核心架构

### 3.1 Coze 简介

Coze 是一个一站式 AI Bot 开发平台，提供从 Bot 开发、调试到发布的完整解决方案。

### 3.2 核心特性

| 特性     | 说明                         |
|----------|------------------------------|
| Bot 编排 | 可视化拖拽式 Bot 构建        |
| 插件生态 | 丰富的内置和第三方插件       |
| 知识库   | 支持文档上传和语义检索       |
| 多端发布 | 支持微信、飞书、Slack 等平台 |
| API 访问 | 提供完整的 REST API          |

### 3.3 可用模型

Coze 平台集成了多种优质模型，包括：

- 豆包模型（ByteDance）
- Claude（Anthropic）
- GPT（OpenAI）
- 及其他主流模型

### 3.4 项目结构

```
spring-ai-coze/
├── src/
│   ├── main/
│   │   ├── java/io/github/partmeai/qwen/
│   │   │   ├── SpringAiQwenApplication.java
│   │   │   ├── controller/
│   │   │   │   ├── ChatController.java
│   │   │   │   └── EmbeddingController.java
│   │   │   └── router/
│   │   │       └── RouterFunctionConfig.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/java/io/github/partmeai/qwen/
│       └── SpringAiQwenApplicationTests.java
└── pom.xml
```

## 四、实现步骤

### 4.1 Coze 账号准备

1. **访问 Coze 平台**：https://www.coze.cn/
2. **注册/登录账号**
3. **创建 Bot**：在 Coze 平台创建一个 Bot
4. **获取 API 密钥**：在 Bot 设置中获取 API Key
5. **记录 Bot ID**：记录 Bot 的唯一标识

### 4.2 Maven 依赖

版本由父工程统一管理。下面是 `spring-ai-coze/pom.xml` 中的依赖。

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
spring.ai.openai.api-key=${COZE_API_KEY:}
spring.ai.openai.base-url=${COZE_BASE_URL:http://localhost:8000/v1}
spring.ai.openai.chat.options.model=${COZE_MODEL:default}
spring.ai.openai.embedding.options.model=${COZE_EMBED_MODEL:default}
```

项目通过 OpenAI 兼容服务访问扣子。在兼容服务一侧配置好 Bot 映射，再将其地址、密钥和模型别名分别设置为 `COZE_BASE_URL`、
`COZE_API_KEY` 和 `COZE_MODEL`。应用不会直接读取 Bot ID，也不会自动把扣子原生协议转为 OpenAI 协议。

### 4.4 对话服务

项目里的 `ChatController` 使用 `ChatModel`。下面我们用 `ChatClient` 再写一组接口。`chatWithAdditionalParams`
将附加参数原样返回，调用模型时只发送消息内容。第 4.4、4.5 节需要自己添加。直接运行项目可以跳到第 4.7 节。

```java
package io.github.partmeai.qwen.service;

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

    public Map<String, Object> chatWithAdditionalParams(String message,
                                                          Map<String, Object> additionalParams) {
        String response = chatClient.prompt()
                .user(message)
                .call()
                .content();

        return Map.of(
                "message", message,
                "additionalParams", additionalParams,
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
package io.github.partmeai.qwen.controller;

import io.github.partmeai.qwen.service.ChatService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatExtensionController {

    private final ChatService chatService;

    public ChatExtensionController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public Map<String, Object> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        return chatService.chat(message);
    }

    @PostMapping("/params")
    public Map<String, Object> chatWithParams(@RequestBody Map<String, Object> request) {
        String message = (String) request.get("message");
        @SuppressWarnings("unchecked")
        Map<String, Object> additionalParams = (Map<String, Object>) request.getOrDefault("params", Map.of());
        return chatService.chatWithAdditionalParams(message, additionalParams);
    }

    @GetMapping(value = "/stream", produces = "text/event-stream")
    public Flux<String> streamingChat(@RequestParam String message) {
        return chatService.streamingChat(message);
    }
}
```

### 4.6 主应用类

```java
package io.github.partmeai.qwen;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SpringAiQwenApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiQwenApplication.class, args);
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
export COZE_API_KEY=your-api-key
export COZE_BASE_URL=https://your-gateway.example/v1
export COZE_MODEL=your-bot-alias
# 在仓库根目录执行
mvn -pl spring-ai-common -am install -DskipTests
cd spring-ai-coze
mvn spring-boot:run
```

#### 4.7.2 打包部署

```bash
export COZE_API_KEY=your-api-key
export COZE_BASE_URL=https://your-gateway.example/v1
export COZE_MODEL=your-bot-alias
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-coze -am package
java -jar spring-ai-coze/target/spring-ai-coze-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

---

## 五、完整示例

### 5.1 API 接口说明

先用项目的 `/v1/generate` 确认兼容服务返回了 `generation`。流式对话把 `message` 作为请求参数。嵌入实验还要确认兼容服务支持
`COZE_EMBED_MODEL` 指定的模型。

```bash
curl -fsS -G 'http://localhost:8080/v1/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsSN -H "Accept: text/event-stream" --data-urlencode "message=讲个故事" http://localhost:8080/v1/chat/completions
```

#### 5.1.1 接口总览

下面的 `/api` 接口和客户端示例配合前面手写的 `ChatExtensionController` 使用。

| 接口     | 方法 | 路径               | 说明             |
|----------|------|--------------------|------------------|
| 简单对话 | POST | `/api/chat`        | 简单的单次对话   |
| 带参对话 | POST | `/api/chat/params` | 带额外参数的对话 |
| 流式响应 | GET  | `/api/chat/stream` | 流式输出响应     |

#### 5.1.2 接口使用示例

##### 简单对话

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "请介绍一下 Coze"}'
```

##### 带参对话

```bash
curl -X POST http://localhost:8080/api/chat/params \
  -H "Content-Type: application/json" \
  -d '{
    "message": "查询天气",
    "params": {
      "city": "北京",
      "date": "2024-01-01"
    }
  }'
```

##### 流式响应

```bash
curl -N -G "http://localhost:8080/api/chat/stream" --data-urlencode "message=详细介绍一下Coze平台"
```

### 5.2 Python 客户端

```python
import requests

class CozeClient:
    def __init__(self, base_url="http://localhost:8080"):
        self.base_url = base_url

    def chat(self, message):
        response = requests.post(
            f"{self.base_url}/api/chat",
            json={"message": message}
        )
        return response.json()

    def chat_with_params(self, message, params=None):
        if params is None:
            params = {}
        response = requests.post(
            f"{self.base_url}/api/chat/params",
            json={"message": message, "params": params}
        )
        return response.json()

client = CozeClient()

result = client.chat("请介绍一下 Coze")
print(f"Response: {result['response']}")
```

### 5.3 应用场景推荐

| 场景       | 推荐方式                       |
|------------|--------------------------------|
| 智能客服   | Coze Bot + 插件 + 知识库       |
| 企业助手   | Coze Bot + 企业插件 + 内部文档 |
| 内容生成   | Coze Bot + 专门人设配置        |
| 多渠道服务 | Coze Bot + 多端发布            |

### 5.4 Java 客户端示例

`chat` 调用前面的扩展接口。`getBotStatus` 是额外的练习，项目没有查询 Bot 状态的路由。只有自己的网关提供该功能时，才传入含
`{botId}` 的状态查询地址并按需补充鉴权。

```java
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.util.Map;

public class CozeClient {

    private static final String BASE_URL = "http://localhost:8080/api/chat";
    private final RestTemplate restTemplate = new RestTemplate();

    public String chat(String message) {
        Map<?, ?> result = restTemplate.postForObject(
                BASE_URL, Map.of("message", message), Map.class);
        return (String) result.get("response");
    }

    public Map<String, Object> getBotStatus(String statusUrl, String botId) {
        return restTemplate.getForObject(statusUrl, Map.class, botId);
    }
}
```

## 六、测试方法

### 6.1 启动应用

```bash
export COZE_API_KEY=your-api-key
export COZE_BASE_URL=https://your-gateway.example/v1
export COZE_MODEL=your-bot-alias
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-coze -am package
java -jar spring-ai-coze/target/spring-ai-coze-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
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
  -d '{"message": "Hello"}'
```

### 6.3 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [Coze 官方文档](https://www.coze.cn/docs)
> 或 [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)。

## 七、最佳实践

1. **Bot 配置**：
    - 在 Coze 平台精心配置 Bot 的人设和功能
    - 配置合适的插件和工具
    - 上传相关的知识库文档

2. **API 使用**：
    - 如需传递上下文，先在应用中处理额外参数并按网关约定发给模型
    - 利用 Coze 的知识库功能增强效果
    - 配置适当的工作流处理复杂任务

3. **多平台发布**：
    - 利用 Coze 的多平台发布能力
    - 同时在多个渠道提供服务
    - 统一管理和维护 Bot

### 7.1 Bot 配置问题

**Q: 提示 Bot 不存在怎么办？**

- 确认兼容服务中 `COZE_MODEL` 与 Bot ID 的映射正确
- 确认 Bot 在 Coze 平台已发布
- 检查 API 密钥是否正确
- 确认 Bot 状态正常

**Q: 插件不工作怎么办？**

- 确认在 Coze 平台已启用相关插件
- 检查插件配置是否正确
- 确认插件权限设置适当
- 查看 Coze 平台的调试日志

### 7.2 API 调用问题

**Q: API 调用失败怎么办？**

- 确认 API 密钥正确且有效
- 检查网络连接是否正常
- 查看 API 调用限额是否足够
- 检查请求格式是否正确

**Q: 响应超时怎么办？**

- 考虑简化 Bot 配置和减少插件
- 检查知识库大小是否合理
- 调整任务复杂度
- 查看 Coze 平台状态

---

## 八、相关资源

- Coze 官方文档：https://www.coze.cn/docs
- [本例的 Spring AI 依赖](../../../spring-ai-coze/pom.xml)
- Coze 平台：https://www.coze.cn/
- 示例模块：spring-ai-coze

### 8.1 许可证

本项目的许可说明见[仓库 README](../../../README.md#-许可证)。

### 8.2 致谢

- **感谢字节跳动 Coze 团队** 提供强大的 AI 对话平台
- **感谢 Spring AI 团队** 提供 Coze 集成框架
- **感谢开源社区** 提供丰富的技术资源

## 九、扩展场景

- 智能客服和对话机器人
- 企业内部助手
- 多平台 AI 应用发布
- 中文内容生成和处理
- 知识问答和信息检索
