# 1、Spring AI 入门实践：文本生成（Chat Completion API）

## 一、项目概述

Spring AI 的文本生成功能基于 Chat Completion API，允许开发者通过简单的 API 调用来生成文本内容。本文档将详细介绍如何使用
Spring AI 进行文本生成，包括基本文本生成、流式响应、自定义参数配置以及多轮对话等功能。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-generation

**本地路径**：[`spring-ai-ollama-generation/`](../../spring-ai-ollama-generation/)

### 1.2 核心功能

- **基本文本生成**：通过简单的 API 调用生成文本内容
- **流式响应**：边生成边返回文本
- **提示重读**：通过 `ReReadingAdvisor` 让模型再读一遍问题
- **自定义参数（扩展示例）**：灵活配置模型、温度、最大 tokens 等参数
- **多轮对话（扩展示例）**：维护对话上下文，实现连续的交互式对话

## 二、技术栈

| 技术栈      | 版本           | 说明           |
|-------------|----------------|----------------|
| Java        | 17+            | 编程语言       |
| Spring Boot | 4.2.0          | 应用框架       |
| Spring AI   | 2.1.0          | AI 集成框架    |
| Ollama      | 本地或远程服务 | 运行大语言模型 |

### 2.1 软件要求

| 软件   | 版本要求                | 说明                         |
|--------|-------------------------|------------------------------|
| JDK    | 17+                     | Spring Boot 4.x 要求         |
| Maven  | 3.8+                    | 项目构建工具                 |
| IDE    | IntelliJ IDEA / Eclipse | 推荐 IntelliJ IDEA           |
| Ollama | 服务可访问              | 使用远程服务时可跳过本地安装 |

### 2.2 推荐模型对比

| 模型        | 特点                         | 适用场景     |
|-------------|------------------------------|--------------|
| Qwen3.5     | 阿里巴巴开源模型，中文支持好 | 中文文本生成 |
| DeepSeek-R1 | 数学和推理能力强             | 复杂推理任务 |
| Llama3.1    | Meta 开源，通用              | 通用文本生成 |
| Mistral     | 高效轻量，响应快             | 快速响应场景 |

## 三、核心架构

### 3.1 Chat Completion API 简介

Chat Completion API 是大语言模型的核心接口，用于完成对话式文本生成任务。Spring AI 对该 API 进行了封装，提供了统一的抽象层，使得开发者可以无缝切换不同的
LLM 提供商。

### 3.2 工作原理

Chat Completion API 的工作流程如下：

1. 开发者构建包含消息列表的请求
2. 请求发送到 LLM 服务
3. 模型根据对话历史生成响应
4. 返回包含生成文本的响应

### 3.3 消息类型

| 消息类型  | 说明     | 用途                 |
|-----------|----------|----------------------|
| System    | 系统消息 | 设置模型的行为和角色 |
| User      | 用户消息 | 用户的输入内容       |
| Assistant | 助手消息 | 模型的历史回复       |
| Tool      | 工具消息 | 工具调用的返回结果   |

### 3.4 项目结构

```
spring-ai-ollama-generation/
├── src/
│   ├── main/
│   │   ├── java/io/github/partmeai/ollama/
│   │   │   ├── SpringAiOllamaApplication.java    # 主启动类
│   │   │   ├── controller/GenerationController.java  # REST 控制器
│   │   │   ├── config/ReReadingAdvisor.java     # 提示重读
│   │   │   └── router/RouterFunctionConfig.java # 函数式路由
│   │   └── resources/
│   │       ├── application.properties           # Ollama 配置
│   │       └── application.yaml                 # 应用端口及监控配置
│   └── test/
│       └── java/
└── pom.xml                                       # Maven 配置
```

### 3.5 核心类说明

| 类名                                                     | 职责                                 |
|----------------------------------------------------------|--------------------------------------|
| `SpringAiOllamaApplication`                              | Spring Boot 应用主入口               |
| `GenerationController`                                   | 提供同步生成、流式生成和提示重读接口 |
| `ReReadingAdvisor`                                       | 在提示词中重复用户的问题             |
| `TextGenerationService`、`AdvancedTextGenerationService` | 封装文本生成逻辑（扩展示例）         |
| `ConversationService`                                    | 管理多轮对话上下文（扩展示例）       |

## 四、实现步骤

### 4.1 Ollama 环境配置（可选）

如果已有可访问的 Ollama 服务，设置 `OLLAMA_BASE_URL` 即可。使用本地模型时，先安装并配置 Ollama。

```bash
# 1. 安装 Ollama（根据操作系统选择）
# Linux:
curl -fsSL https://ollama.com/install.sh | sh

# macOS / Windows:
# 下载安装包：https://ollama.com/download

# 2. 启动 Ollama 服务（已启动可跳过）
ollama serve

# 3. 另开一个终端，拉取项目默认使用的模型
ollama pull qwen3:0.6b

# 其他模型按需选择
# ollama pull qwen3.5
# ollama pull deepseek-r1
# ollama pull llama3.1
# ollama pull mistral

# 4. 验证模型
ollama list
```

项目默认不会自动下载模型。如果已下载 `gemma3:4b`，可以在启动应用前执行 `export OLLAMA_CHAT_MODEL=gemma3:4b`。

### 4.2 Maven 依赖配置

项目的 [pom.xml](../../spring-ai-ollama-generation/pom.xml) 中已引入以下依赖，版本由父项目统一管理。

```xml

<dependencies>
    <!-- For Spring AI Common -->
    <dependency>
        <groupId>com.github.partmeai</groupId>
        <artifactId>spring-ai-common</artifactId>
        <version>${revision}</version>
    </dependency>
    <!-- For Chat Completion & Embedding -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-ollama</artifactId>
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
    <!-- For Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
        <exclusions>
            <exclusion>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-starter-logging</artifactId>
            </exclusion>
        </exclusions>
    </dependency>
    <!-- For Log4j2 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-log4j2</artifactId>
    </dependency>
    <!-- For Knife4j -->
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
    <!-- For Embed Tomcat -->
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
    <!-- For Testcontainers : https://testcontainers.com/ -->
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>testcontainers-ollama</artifactId>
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
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### 4.3 应用配置

`src/main/resources/application.properties` 中的 Ollama 配置如下。

```properties
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.init.pull-model-strategy=${OLLAMA_PULL_STRATEGY:never}
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}
# 如果需要调整生成参数，可以加上下面两项
# spring.ai.ollama.chat.options.temperature=0.7
# spring.ai.ollama.chat.options.top-p=0.9
```

应用端口和监控端口在 `src/main/resources/application.yaml` 中配置。

```yaml
server:
  port: 8080
  servlet:
    context-path: /

management:
  server:
    port: 50000
  endpoints:
    web:
      base-path: /actuator
      exposure:
        include: health,shutdown,metrics,prometheus
```

### 4.4 配置参数说明

| 参数                                        | 说明            | 默认值                 |
|---------------------------------------------|-----------------|------------------------|
| `spring.ai.ollama.base-url`                 | Ollama 服务地址 | http://localhost:11434 |
| `spring.ai.ollama.chat.options.model`       | 使用的模型名称  | qwen3:0.6b             |
| `spring.ai.ollama.chat.options.temperature` | 温度参数（0-2） | 项目未指定             |
| `spring.ai.ollama.chat.options.top-p`       | 核采样参数      | 项目未指定             |

### 4.5 主启动类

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

### 4.6 文本生成服务

项目中的 [GenerationController](../../spring-ai-ollama-generation/src/main/java/io/github/partmeai/ollama/controller/GenerationController.java)
直接调用 `chatModel.call(message)` 同步生成文本，调用 `chatModel.stream(message)` 流式返回文本。

下面我们用 `ChatClient` 封装一个文本生成服务。第 4.6～4.9 节是扩展示例，直接运行项目可以跳到第 6.2 节。

```java
package io.github.partmeai.ollama.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class TextGenerationService {

    private final ChatClient chatClient;

    public TextGenerationService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    /**
     * 同步文本生成
     * @param prompt 用户输入的提示词
     * @return 生成的文本
     */
    public String generateText(String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    /**
     * 流式文本生成
     * @param prompt 用户输入的提示词
     * @return 流式响应
     */
    public Flux<String> generateTextStream(String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .stream()
                .content();
    }
}
```

### 4.7 高级文本生成服务（自定义参数）

```java
package io.github.partmeai.ollama.service;

import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.stereotype.Service;

@Service
public class AdvancedTextGenerationService {

    private final OllamaChatModel chatModel;

    public AdvancedTextGenerationService(OllamaChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * 使用自定义参数生成文本
     * @param prompt 用户输入的提示词
     * @param temperature 温度参数
     * @param maxTokens 最大 token 数
     * @return 生成的文本
     */
    public String generateTextWithCustomOptions(String prompt,
                                                  double temperature,
                                                  int maxTokens) {
        OllamaChatOptions options = chatModel.getOptions().mutate()
                .temperature(temperature)
                .numPredict(maxTokens)
                .build();

        return chatModel.call(new Prompt(prompt, options))
                .getResult()
                .getOutput()
                .getText();
    }
}
```

### 4.8 对话服务（多轮对话）

这里用 `@SessionScope` 为每个 HTTP 会话保存一份对话历史。连续对话时，客户端需要带上第一次请求返回的 Cookie。

```java
package io.github.partmeai.ollama.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import java.util.ArrayList;
import java.util.List;

@Service
@SessionScope
public class ConversationService {

    private final ChatClient chatClient;
    private final List<Message> conversationHistory = new ArrayList<>();

    public ConversationService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    /**
     * 发送消息并获取回复
     * @param userMessage 用户消息
     * @return AI 回复
     */
    public synchronized String chat(String userMessage) {
        UserMessage message = new UserMessage(userMessage);
        List<Message> messages = new ArrayList<>(conversationHistory);
        messages.add(message);

        String assistantMessage = chatClient.prompt(new Prompt(messages))
                .call()
                .content();
        if (assistantMessage == null || assistantMessage.isBlank()) {
            throw new IllegalStateException("模型没有返回文本");
        }

        conversationHistory.add(message);
        conversationHistory.add(new AssistantMessage(assistantMessage));

        return assistantMessage;
    }

    /**
     * 清空对话历史
     */
    public synchronized void clearConversation() {
        conversationHistory.clear();
    }

    /**
     * 获取对话历史
     * @return 对话历史列表
     */
    public synchronized List<Message> getConversationHistory() {
        return new ArrayList<>(conversationHistory);
    }
}
```

### 4.9 REST 控制器

项目已有 `GenerationController`，这里新建 `GenerationExtensionController`。同步和流式接口分别用 `/ai/text` 和
`/ai/textStream`，避免和原有接口冲突。

```java
package io.github.partmeai.ollama.controller;

import io.github.partmeai.ollama.service.AdvancedTextGenerationService;
import io.github.partmeai.ollama.service.ConversationService;
import io.github.partmeai.ollama.service.TextGenerationService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ai")
public class GenerationExtensionController {

    private final TextGenerationService textGenerationService;
    private final AdvancedTextGenerationService advancedTextGenerationService;
    private final ConversationService conversationService;

    public GenerationExtensionController(TextGenerationService textGenerationService,
                                  AdvancedTextGenerationService advancedTextGenerationService,
                                  ConversationService conversationService) {
        this.textGenerationService = textGenerationService;
        this.advancedTextGenerationService = advancedTextGenerationService;
        this.conversationService = conversationService;
    }

    /**
     * 同步文本生成
     */
    @GetMapping("/text")
    public String generate(@RequestParam String message) {
        return textGenerationService.generateText(message);
    }

    /**
     * 流式文本生成
     */
    @GetMapping(value = "/textStream", produces = "text/event-stream")
    public Flux<String> generateStream(@RequestParam String message) {
        return textGenerationService.generateTextStream(message);
    }

    /**
     * 自定义参数文本生成
     */
    @PostMapping("/generateAdvanced")
    public String generateAdvanced(@RequestBody Map<String, Object> request) {
        String message = (String) request.get("message");
        double temperature = request.containsKey("temperature")
                ? ((Number) request.get("temperature")).doubleValue()
                : 0.7;
        int maxTokens = request.containsKey("maxTokens")
                ? ((Number) request.get("maxTokens")).intValue()
                : 512;

        return advancedTextGenerationService.generateTextWithCustomOptions(
                message, temperature, maxTokens);
    }

    /**
     * 多轮对话
     */
    @PostMapping("/chat")
    public String chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        return conversationService.chat(message);
    }

    /**
     * 清空对话历史
     */
    @PostMapping("/chat/clear")
    public void clearChat() {
        conversationService.clearConversation();
    }

    /**
     * 获取对话历史
     */
    @GetMapping("/chat/history")
    public List<?> getChatHistory() {
        return conversationService.getConversationHistory();
    }
}
```

## 五、完整示例

### 5.1 API 接口说明

#### 5.1.1 接口总览

| 接口     | 方法 | 路径                 | 说明                                      |
|----------|------|----------------------|-------------------------------------------|
| 同步生成 | GET  | `/ai/generate`       | 通过查询参数传入 `message`，返回 JSON     |
| 同步生成 | POST | `/ai/generate`       | 通过 JSON 请求体传入 `message`，返回 JSON |
| 流式生成 | GET  | `/ai/generateStream` | 纯文本流                                  |
| 提示重读 | GET  | `/ai/reread`         | 重读问题后返回文本                        |

第 4.6～4.9 节的扩展示例提供以下接口。

| 接口     | 方法 | 路径                   | 说明           |
|----------|------|------------------------|----------------|
| 同步生成 | GET  | `/ai/text`             | 返回纯文本     |
| 流式生成 | GET  | `/ai/textStream`       | SSE 流式输出   |
| 高级生成 | POST | `/ai/generateAdvanced` | 自定义参数生成 |
| 对话     | POST | `/ai/chat`             | 多轮对话       |
| 清空对话 | POST | `/ai/chat/clear`       | 清空对话历史   |
| 对话历史 | GET  | `/ai/chat/history`     | 获取对话历史   |

#### 5.1.2 接口详情

##### 同步文本生成

**请求示例：**

```bash
curl -G "http://localhost:8080/ai/generate" \
  --data-urlencode "message=用两句话介绍 Spring AI"
```

**响应示例：**

```json
{
  "success": true,
  "generation": "Spring AI 是一个用于将 AI 功能集成到 Spring 应用程序中的框架。它提供了统一的抽象层，支持多种 LLM 提供商，包括 OpenAI、Ollama、Anthropic 等。",
  "message": "Generated successfully"
}
```

当 `success` 为 `false` 时，可以通过 `error` 查看失败原因。

##### 流式文本生成

**请求示例：**

```bash
curl -G -N "http://localhost:8080/ai/generateStream" \
  --data-urlencode "message=写一首关于春天的诗"
```

**响应：** 以 `text/plain` 逐段返回生成的文本。

##### 高级文本生成

下面的高级生成和多轮对话使用第 4.9 节的扩展接口。

**请求示例：**

```bash
curl -X POST "http://localhost:8080/ai/generateAdvanced" \
  -H "Content-Type: application/json" \
  -d '{
    "message": "解释什么是机器学习",
    "temperature": 0.5,
    "maxTokens": 1024
  }'
```

##### 多轮对话

**第一轮对话：**

```bash
curl -c cookies.txt -X POST "http://localhost:8080/ai/chat" \
  -H "Content-Type: application/json" \
  -d '{"message": "你好，我叫张三"}'
```

**第二轮对话：**

```bash
curl -b cookies.txt -X POST "http://localhost:8080/ai/chat" \
  -H "Content-Type: application/json" \
  -d '{"message": "我叫什么名字？"}'
```

### 5.2 cURL 调用

```bash
# 测试同步生成
curl -G "http://localhost:8080/ai/generate" \
  --data-urlencode "message=用Java写一个Hello World程序"

# 也可以使用 POST 提交 JSON
curl -X POST "http://localhost:8080/ai/generate" \
  -H "Content-Type: application/json" \
  -d '{"message":"用Java写一个Hello World程序"}'

# 测试提示重读
curl -G "http://localhost:8080/ai/reread" \
  --data-urlencode "message=3 加 5 再乘以 2 等于多少？"

# 测试流式生成
curl -G -N "http://localhost:8080/ai/generateStream" \
  --data-urlencode "message=写一篇关于AI的短文"
```

### 5.3 Java 客户端

下面三个客户端的文本生成方法可以直接调用项目接口，多轮对话方法调用第 4.9 节的扩展接口。

```java
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;

import java.net.CookieManager;
import java.net.http.HttpClient;
import java.util.Map;

public class ChatClient {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .cookieHandler(new CookieManager()).build();
    private final RestTemplate restTemplate =
            new RestTemplate(new JdkClientHttpRequestFactory(httpClient));
    private final String baseUrl = "http://localhost:8080";

    public String generate(String message) {
        String url = baseUrl + "/ai/generate?message={message}";
        Map<?, ?> result = restTemplate.getForObject(url, Map.class, message);
        if (result == null || !Boolean.TRUE.equals(result.get("success"))) {
            throw new IllegalStateException(result == null ? "响应为空" : String.valueOf(result.get("error")));
        }
        return (String) result.get("generation");
    }

    public String chat(String message) {
        String url = baseUrl + "/ai/chat";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(Map.of("message", message), headers);
        return restTemplate.postForObject(url, request, String.class);
    }
}
```

### 5.4 Python 客户端

```python
import requests
import json

class SpringAIClient:
    def __init__(self, base_url="http://localhost:8080"):
        self.base_url = base_url
        self.session = requests.Session()

    def generate_text(self, message):
        response = self.session.get(
            f"{self.base_url}/ai/generate",
            params={"message": message}
        )
        response.raise_for_status()
        result = response.json()
        if not result["success"]:
            raise RuntimeError(result["error"])
        return result["generation"]

    def chat(self, message):
        response = self.session.post(
            f"{self.base_url}/ai/chat",
            json={"message": message}
        )
        response.raise_for_status()
        return response.text

# 使用示例
client = SpringAIClient()

# 文本生成
print(client.generate_text("介绍一下Spring AI"))

# 多轮对话（需要第 4.9 节的扩展接口）
print(client.chat("你好"))
print(client.chat("我刚才说了什么？"))
```

### 5.5 TypeScript 客户端

```typescript
import axios from 'axios';

class SpringAIClient {
    private baseUrl: string;

    constructor(baseUrl = window.location.origin) {
        this.baseUrl = baseUrl;
    }

    async generateText(message: string) {
        const response = await axios.get(`${this.baseUrl}/ai/generate`, {
            params: {message}
        });
        if (!response.data.success) {
            throw new Error(response.data.error);
        }
        return response.data.generation;
    }

    async chat(message: string) {
        const response = await axios.post(`${this.baseUrl}/ai/chat`, {
            message
        });
        return response.data;
    }
}

// 使用示例
async function main() {
    const client = new SpringAIClient();

    // 文本生成
    const text = await client.generateText("介绍一下Spring AI");
    console.log('生成结果:', text);

    // 多轮对话（需要第 4.9 节的扩展接口）
    const reply1 = await client.chat("你好");
    console.log('AI:', reply1);

    const reply2 = await client.chat("我刚才说了什么？");
    console.log('AI:', reply2);
}

main();
```

## 六、测试方法

### 6.1 前置检查

```bash
# 检查 Ollama 是否运行
curl http://localhost:11434/api/tags

# 检查模型是否已下载
ollama list
```

### 6.2 启动应用

```bash
# 方式1：在仓库根目录打包并启动，测试时需要连接 Ollama
mvn -pl spring-ai-ollama-generation -am package
java -jar spring-ai-ollama-generation/target/spring-ai-ollama-generation-1.0.0-SNAPSHOT.jar

# 方式2：使用 IDE
# 直接运行 SpringAiOllamaApplication 类
```

### 6.3 验证应用

访问健康检查端点：

```bash
curl http://localhost:50000/actuator/health
```

预期响应：

```json
{
  "groups": [
    "liveness",
    "readiness"
  ],
  "status": "UP"
}
```

### 6.4 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [Ollama Benchmark](https://github.com/ollama/ollama/tree/main/benchmark)
> 或 [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)。

## 七、最佳实践

### 7.1 部署方式

#### 7.1.1 本地开发部署

```bash
# 1. 在仓库根目录安装公共模块及其父项目
mvn -pl spring-ai-common -am install -DskipTests

# 2. 进入项目目录
cd spring-ai-ollama-generation

# 3. 启动应用
mvn spring-boot:run
```

#### 7.1.2 打包部署

```bash
# 在仓库根目录打包并运行
mvn -pl spring-ai-ollama-generation -am package
java -jar spring-ai-ollama-generation/target/spring-ai-ollama-generation-1.0.0-SNAPSHOT.jar
```

#### 7.1.3 Docker 部署

打包后，在 `spring-ai-ollama-generation` 目录中创建 `Dockerfile`，并在该目录下构建镜像。

```dockerfile
FROM eclipse-temurin:17-jre-alpine
VOLUME /tmp
COPY target/spring-ai-ollama-generation-1.0.0-SNAPSHOT.jar /app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

构建并运行：

```bash
# 构建镜像
docker build -t spring-ai-ollama-generation .

# 运行容器
docker run -p 8080:8080 -p 127.0.0.1:50000:50000 \
  -e OLLAMA_BASE_URL=http://host.docker.internal:11434 \
  spring-ai-ollama-generation
```

### 7.2 连接问题

**Q1: 提示 "Connection refused" 连接 Ollama 失败？**

- 确认 Ollama 服务正在运行：`curl http://localhost:11434/api/tags`
- 检查 `application.properties` 中的 `base-url` 配置是否正确
- 检查防火墙设置

**Q2: 使用 Docker 时无法连接宿主机 Ollama？**

在 Docker 运行命令中添加：

```bash
--add-host=host.docker.internal:host-gateway
```

在 `docker run` 中指定 Ollama 服务地址。宿主机上的 Ollama 需要允许容器访问。

```bash
-e OLLAMA_BASE_URL=http://host.docker.internal:11434
```

### 7.3 模型问题

**Q1: 提示 "model not found"？**

- 确认模型已下载：`ollama list`
- 下载缺失的模型：`ollama pull qwen3:0.6b`
- 检查配置中的模型名称是否正确

**Q2: 生成速度很慢？**

- 使用量化模型：`ollama pull gemma3:4b-q4_0`
- 确保有足够的 GPU 显存
- 降低 `maxTokens` 参数值

### 7.4 参数调优

**Q1: 如何让生成内容更有创意？**

提高 `temperature` 参数值（如 1.0-1.5），同时降低 `top_p` 参数。

**Q2: 如何让生成内容更准确？**

降低 `temperature` 参数值（如 0.1-0.3），提高 `top_p` 参数。

## 八、相关资源

### 8.1 官方文档

| 资源                 | 链接                                                                                                                             | 说明                   |
|----------------------|----------------------------------------------------------------------------------------------------------------------------------|------------------------|
| Spring AI 官方文档   | [https://docs.spring.io/spring-ai/](https://docs.spring.io/spring-ai/)                                                           | Spring AI 完整参考手册 |
| Spring AI ChatModel  | [https://docs.spring.io/spring-ai/reference/api/chatmodel.html](https://docs.spring.io/spring-ai/reference/api/chatmodel.html)   | ChatModel 接口详解     |
| Spring AI ChatClient | [https://docs.spring.io/spring-ai/reference/api/chatclient.html](https://docs.spring.io/spring-ai/reference/api/chatclient.html) | ChatClient 使用指南    |
| Ollama 官方文档      | [https://github.com/ollama/ollama](https://github.com/ollama/ollama)                                                             | Ollama 使用指南        |

### 8.2 本系列文档

本文档是 Spring AI 入门实践系列的第 1 篇，其他相关文档：

- **[基础教程 1　环境准备与快速开始](../1-Spring%20AI%20基础教程/1、Spring%20AI%20基础教程：环境准备与快速开始.md)** -
  开发环境搭建
- **[入门实践 2　多轮对话](2、Spring%20AI%20入门实践：多轮对话与会话记忆（Chat%20Memory）.md)** - 上下文记忆功能
- **[入门实践 3　提示工程](3、Spring%20AI%20入门实践：提示工程（Prompt%20Engineering）.md)** - 提示词设计技巧
- **[入门实践 4　工具调用](4、Spring%20AI%20入门实践：工具调用（Tool%20Calling）.md)** - Function Calling 功能
- **[入门实践 6　模型上下文协议](6、Spring%20AI%20入门实践：模型上下文协议（MCP）.md)** - MCP 集成
- **[入门实践 7　文本嵌入](7、Spring%20AI%20入门实践：文本嵌入（Embeddings）.md)** - Embeddings 向量生成
- **[入门实践 9　检索增强生成](9、Spring%20AI%20入门实践：检索增强生成（RAG）.md)** - RAG 文档检索
- **[入门实践 10　图片生成](10、Spring%20AI%20入门实践：基于%20Stability%20AI%20实现图片生成.md)** - AI 绘图功能

### 8.3 社区资源

| 平台             | 链接                                                                                         |
|------------------|----------------------------------------------------------------------------------------------|
| Spring AI GitHub | [https://github.com/spring-projects/spring-ai](https://github.com/spring-projects/spring-ai) |
| Stack Overflow   | [spring-ai 标签](https://stackoverflow.com/questions/tagged/spring-ai)                       |
| Ollama 模型库    | [https://ollama.com/library](https://ollama.com/library)                                     |

### 8.4 许可证

本项目的许可说明见[仓库 README](../../README.md#-许可证)。下面介绍 Apache License 2.0 的主要条款。

#### 8.4.1 Apache License 2.0 主要条款

- ✅ **商业使用**：允许将软件用于商业目的
- ✅ **修改**：允许修改源代码
- ✅ **分发**：允许再分发原始或修改后的软件
- ✅ **专利使用**：提供专利授权
- ✅ **私人使用**：允许私人使用
- ⚠️ **需要声明**：分发时需要包含许可证和版权声明
- ⚠️ **需要说明修改**：如果修改了代码，需要说明修改内容
- ❌ **无商标授权**：不授权使用商标
- ❌ **无责任担保**：软件按"原样"提供，不提供任何担保

### 8.5 致谢

- **Spring AI 团队**：提供统一的 AI 集成框架，简化了 LLM 应用开发
- **Ollama 团队**：提供轻量级本地 LLM 运行环境，支持 100+ 开源模型
- **阿里云 Qwen 团队**：提供高性能中文大模型 Qwen2.5，在多项基准测试中达到 SOTA

## 九、扩展场景

- **博客文章生成**：基于关键词生成 1000 字技术博客
- **代码注释生成**：为 Java 方法自动生成注释和文档
- **API 文档生成**：从接口定义生成完整的 API 文档
