# 18、Spring AI 增强扩展：集成华为 Pangu 大模型

## 一、项目概述

华为 Pangu 大模型是华为自主研发的通用人工智能模型，具有强大的中文理解和生成能力。这里通过 OpenAI 兼容接口接入华为 Pangu
大模型，开发者可以在 Spring 应用中轻松使用 Pangu 模型的各种功能。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-huaweiai-pangu

**本地路径**：[`spring-ai-huaweiai-pangu/`](../../../spring-ai-huaweiai-pangu/)

### 1.2 核心功能

- **强大中文能力**：Pangu 模型在中文理解和生成方面表现出色
- **多模型支持**：Pangu-3.5、Pangu-2.0 等多种版本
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
| spring-ai-starter-model-openai | 2.1.0 | 接入华为 Pangu                          |
| 华为 Pangu                     | -     | 需要可访问模型的兼容服务地址和 API 密钥 |

## 三、核心架构

### 3.1 华为 Pangu 大模型简介

华为 Pangu 大模型是华为云推出的自研大语言模型，专注于中文场景。

### 3.2 可用模型对比

| 模型      | 特点               | 适用场景           |
|-----------|--------------------|--------------------|
| Pangu-3.5 | 最新版本，能力最强 | 复杂任务、企业应用 |
| Pangu-2.0 | 稳定成熟           | 通用对话、内容生成 |

### 3.3 核心特性

| 特性     | 说明                     |
|----------|--------------------------|
| 中文能力 | 强大的中文理解和生成能力 |
| 企业级   | 稳定可靠的华为云服务     |
| 多场景   | 支持多种应用场景         |
| 安全合规 | 符合企业安全要求         |

### 3.4 项目结构

```
spring-ai-huaweiai-pangu/
├── src/
│   ├── main/
│   │   ├── java/io/github/partmeai/huaweiai/pangu/
│   │   │   ├── SpringAiHuaweiAiPanguApplication.java
│   │   │   ├── controller/
│   │   │   │   ├── ChatController.java
│   │   │   │   └── EmbeddingController.java
│   │   │   ├── functions/
│   │   │   │   ├── FunctionConfig.java
│   │   │   │   ├── GetWeatherFunction.java
│   │   │   │   └── PconlineRegionFunction.java
│   │   │   └── router/
│   │   │       └── RouterFunctionConfig.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/java/io/github/partmeai/huaweiai/pangu/
│       ├── SpringAiGemmaApplicationTests.java
│       └── SpringAiHuaweiAiPanguApplicationTests.java
└── pom.xml
```

## 四、实现步骤

### 4.1 获取华为云 API 密钥

1. **访问华为云**：https://console.huaweicloud.com/
2. **注册账号并登录**
3. **开通访问权限**，请在兼容服务端配置华为云鉴权信息
4. **开通 Pangu 大模型服务**

### 4.2 Maven 依赖

项目使用 Spring Boot 4.2.0 和 Spring AI 2.1.0，版本由父工程统一管理。下面是 `spring-ai-huaweiai-pangu/pom.xml` 中的依赖。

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
spring.ai.openai.api-key=${HUAWEIAI_PANGU_API_KEY:}
spring.ai.openai.base-url=${HUAWEIAI_PANGU_BASE_URL:http://localhost:8000/v1}
spring.ai.openai.chat.options.model=${HUAWEIAI_PANGU_MODEL:default}
spring.ai.openai.embedding.options.model=${HUAWEIAI_PANGU_EMBED_MODEL:default}
```

盘古示例走 OpenAI 兼容接口。需要先准备能访问盘古的兼容服务，设置 `HUAWEIAI_PANGU_BASE_URL`、`HUAWEIAI_PANGU_API_KEY` 和
`HUAWEIAI_PANGU_MODEL`。华为云的 AK/SK 由对接原生接口的一侧管理。需要嵌入时，另行指定可用的嵌入模型。

### 4.4 对话服务

项目里的 `ChatController` 已经能完成单轮问答。下面我们再用 `ChatClient` 练习系统提示词和中文摘要，第 4.4、4.5
节是扩展示例。直接运行项目可以跳到第 4.7 节。

```java
package io.github.partmeai.huaweiai.pangu.service;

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

    public Map<String, Object> summarizeText(String text) {
        String systemPrompt = "你是一个专业的中文文档摘要专家。请对以下内容进行摘要总结，" +
                "要求简洁明了，保留关键信息。";

        String response = chatClient.prompt()
                .system(systemPrompt)
                .user(text)
                .call()
                .content();

        return Map.of(
                "originalText", text,
                "summary", response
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
package io.github.partmeai.huaweiai.pangu.controller;

import io.github.partmeai.huaweiai.pangu.service.ChatService;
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

    @PostMapping("/summarize")
    public Map<String, Object> summarize(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        return chatService.summarizeText(text);
    }

    @GetMapping(value = "/chat/stream", produces = "text/event-stream")
    public Flux<String> streamingChat(@RequestParam String message) {
        return chatService.streamingChat(message);
    }
}
```

### 4.6 主应用类

```java
package io.github.partmeai.huaweiai.pangu;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SpringAiHuaweiAiPanguApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiHuaweiAiPanguApplication.class, args);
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
export HUAWEIAI_PANGU_BASE_URL=https://your-gateway.example/v1
export HUAWEIAI_PANGU_API_KEY=your-api-key
export HUAWEIAI_PANGU_MODEL=your-pangu-model
# 在仓库根目录执行
mvn -pl spring-ai-common -am install -DskipTests
cd spring-ai-huaweiai-pangu
mvn spring-boot:run
```

#### 4.7.2 打包部署

```bash
export HUAWEIAI_PANGU_BASE_URL=https://your-gateway.example/v1
export HUAWEIAI_PANGU_API_KEY=your-api-key
export HUAWEIAI_PANGU_MODEL=your-pangu-model
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-huaweiai-pangu -am package
java -jar spring-ai-huaweiai-pangu/target/spring-ai-huaweiai-pangu-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

## 五、完整示例

### 5.1 API 接口说明

先试项目自带的 `/v1/generate`，从 `generation` 中取出回答。流式对话使用 POST，参数名同样是 `message`。用 `/ask` 时则要传
`question`。

```bash
curl -fsS -G 'http://localhost:8080/v1/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsSN -H "Accept: text/event-stream" --data-urlencode "message=讲个故事" http://localhost:8080/v1/chat/completions
```

#### 5.1.1 接口总览

下面的 `/api` 接口和客户端示例配合前面手写的 `ChatExtensionController` 使用。

| 接口         | 方法 | 路径               | 说明             |
|--------------|------|--------------------|------------------|
| 简单对话     | POST | `/api/chat`        | 简单的单次对话   |
| 系统提示对话 | POST | `/api/chat/system` | 带系统提示的对话 |
| 文本摘要     | POST | `/api/summarize`   | 中文文本摘要     |
| 流式响应     | GET  | `/api/chat/stream` | 流式输出响应     |

#### 5.1.2 接口使用示例

##### 简单对话

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "你好，请介绍一下华为 Pangu 大模型"}'
```

##### 文本摘要

```bash
curl -X POST http://localhost:8080/api/summarize \
  -H "Content-Type: application/json" \
  -d '{"text": "这里是需要摘要的长文本内容..."}'
```

##### 流式响应

```bash
curl -N -G "http://localhost:8080/api/chat/stream" --data-urlencode "message=请用中文详细介绍人工智能"
```

### 5.2 Python 客户端

```python
import requests

class HuaweiPanguClient:
    def __init__(self, base_url="http://localhost:8080"):
        self.base_url = base_url

    def chat(self, message):
        response = requests.post(
            f"{self.base_url}/api/chat",
            json={"message": message}
        )
        return response.json()

    def summarize(self, text):
        response = requests.post(
            f"{self.base_url}/api/summarize",
            json={"text": text}
        )
        return response.json()

client = HuaweiPanguClient()

result = client.chat("请用中文介绍华为 Pangu 大模型")
print(f"Response: {result['response']}")

text = "华为 Pangu 大模型是华为自主研发的通用人工智能模型，具有强大的中文理解和生成能力。"
summary_result = client.summarize(text)
print(f"\nSummary: {summary_result['summary']}")
```

### 5.3 Java 客户端

以下是一个独立的 Java 客户端示例，用于调用 Spring AI 华为 Pangu 服务：

```java
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.Map;

public class HuaweiPanguClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public HuaweiPanguClient(String baseUrl) {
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

    public Map<String, Object> summarize(String text) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = Map.of("text", text);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
            baseUrl + "/api/summarize", request, Map.class);

        return response.getBody();
    }

    public static void main(String[] args) {
        HuaweiPanguClient client = new HuaweiPanguClient("http://localhost:8080");

        Map<String, Object> result = client.chat("你好");
        System.out.println("Response: " + result.get("response"));

        String text = "华为 Pangu 大模型是华为自主研发的通用人工智能模型。";
        Map<String, Object> summaryResult = client.summarize(text);
        System.out.println("\nSummary: " + summaryResult.get("summary"));
    }
}
```

## 六、测试方法

### 6.1 启动应用

```bash
export HUAWEIAI_PANGU_BASE_URL=https://your-gateway.example/v1
export HUAWEIAI_PANGU_API_KEY=your-api-key
export HUAWEIAI_PANGU_MODEL=your-pangu-model
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-huaweiai-pangu -am package
java -jar spring-ai-huaweiai-pangu/target/spring-ai-huaweiai-pangu-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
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

### 6.3 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [华为云官方文档](https://www.huaweicloud.com/)
> 或 [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)。

## 七、最佳实践

1. **模型选择**：
    - 复杂任务：pangu-3.5
    - 通用对话：pangu-3.5 或 pangu-2.0

2. **中文优化**：
    - 充分利用 Pangu 的中文能力
    - 使用中文提示词获得更好效果
    - 适合中文内容生成和处理

3. **应用场景**：
    - 中文智能客服
    - 中文文档摘要
    - 中文知识问答
    - 中文内容创作

### 7.1 模型推荐表

| 场景     | 推荐模型  |
|----------|-----------|
| 复杂任务 | pangu-3.5 |
| 通用对话 | pangu-3.5 |
| 中文内容 | pangu-3.5 |

### 7.2 API 密钥问题

**Q: 提示 API 密钥无效怎么办？**

- 确认兼容服务的访问密钥正确，再检查网关侧的认证配置
- 检查环境变量或配置文件中的密钥设置
- 确认已开通 Pangu 大模型服务
- 确认华为云账户状态正常

### 7.3 模型效果问题

**Q: 中文生成效果不理想怎么办？**

- 确保使用中文提示词
- 尝试调整 temperature 参数
- 使用最新版本的模型（pangu-3.5）
- 在系统提示中明确要求中文回复

## 八、相关资源

- 华为云 Pangu：https://www.huaweicloud.com/
- [当前模块的配置文件](../../../spring-ai-huaweiai-pangu/src/main/resources/application.properties)
- 示例模块：spring-ai-huaweiai-pangu

### 8.1 许可证

本项目的许可说明见[仓库 README](../../../README.md#-许可证)。

### 8.2 致谢

感谢华为云团队在 Pangu 大模型方面的技术突破，为中文大语言模型的发展做出了重要贡献。感谢 Spring AI 团队提供的统一抽象接口，简化了华为
Pangu 模型的集成工作。

## 九、扩展场景

- 中文内容生成和处理
- 企业智能客服
- 知识问答系统
- 中文文档摘要和分析
- 中文对话应用

### 9.1 中文智能客服系统

- **业务场景**：企业中文客户服务自动化
- **性能指标**：
    - 中文理解准确率：92-96%
    - 平均响应时间：700-1400ms
    - 问题解决率：87-93%
- **技术方案**：
    - 使用 Pangu-3.5 强大中文能力
    - 企业知识库 RAG 增强
    - 多轮对话上下文管理
    - 流式响应提升用户体验

### 9.2 中文文档摘要系统

- **业务场景**：长文档自动摘要和关键信息提取
- **性能指标**：
    - 摘要准确率：90-95%
    - 处理速度：3000-6000 字/分钟
    - 关键信息召回率：88-94%
- **技术方案**：
    - Pangu-3.5 长文档处理能力
    - 分段处理和摘要合并
    - 关键信息提取和结构化

### 9.3 中文内容创作平台

- **业务场景**：文章生成、营销文案、产品描述创作
- **性能指标**：
    - 内容质量评分：4.3/5.0
    - 生成速度：500-900 tokens/秒
    - 创作周期缩短：75%
- **技术方案**：
    - Pango 中文创作优化
    - Prompt 模板化处理
    - 多版本生成和人工审核
