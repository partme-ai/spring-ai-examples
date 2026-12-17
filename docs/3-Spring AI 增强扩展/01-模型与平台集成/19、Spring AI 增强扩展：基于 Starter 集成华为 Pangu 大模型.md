# 19、Spring AI 增强扩展：基于 Starter 集成华为 Pangu 大模型

## 一、项目概述

华为 Pangu 大模型是华为自主研发的通用人工智能模型，具有强大的中文理解和生成能力。这里通过 OpenAI 兼容接口接入华为 Pangu
大模型，开发者可以在 Spring 应用中轻松使用 Pangu 模型的各种功能。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-huaweiai-pangu

**本地路径**：[`spring-ai-huaweiai-pangu/`](../../../spring-ai-huaweiai-pangu/)

### 1.2 核心功能

- **模型接入**：通过 Spring AI 的 OpenAI Starter 配置 Pangu 兼容接口
- **文本生成**：使用 `ChatClient` 处理 `/ask` 请求
- **多轮对话**：将历史消息和本轮问题一起提交给模型

## 二、技术栈

| 技术栈                         | 版本  | 说明                         |
|--------------------------------|-------|------------------------------|
| Java                           | 17+   | 编程语言                     |
| Spring Boot                    | 4.2.0 | 应用框架                     |
| Spring AI                      | 2.1.0 | AI 集成框架                  |
| spring-ai-starter-model-openai | 2.1.0 | 接入华为 Pangu               |
| 华为 Pangu                     | -     | 通过 OpenAI 兼容接口调用模型 |

## 三、核心架构

### 3.1 项目结构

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

首先，您需要在华为云注册账号并获取 API 密钥：

1. 登录 [华为云控制台](https://console.huaweicloud.com/)
2. 创建 IAM 用户并赋予适当的权限
3. 在兼容服务端配置华为云鉴权信息，获取兼容接口的 API 密钥
4. 开通 Pangu 大模型服务

### 4.2 添加依赖

下面列出 `pom.xml` 中与本例有关的依赖。项目由父工程管理 Spring Boot 4.2.0 和 Spring AI 2.1.0，单独建项目时再引入下面的
Spring AI BOM。

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-openai</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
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

### 4.3 配置 API 密钥

在 `application.properties` 文件中配置华为云相关设置：

```properties
spring.ai.openai.api-key=${HUAWEIAI_PANGU_API_KEY:}
spring.ai.openai.base-url=${HUAWEIAI_PANGU_BASE_URL:http://localhost:8000/v1}
spring.ai.openai.chat.options.model=${HUAWEIAI_PANGU_MODEL:default}
spring.ai.openai.embedding.options.model=${HUAWEIAI_PANGU_EMBED_MODEL:default}
```

本节使用 `spring-ai-starter-model-openai` 自动配置 `ChatModel`，由启动类构建 `ChatClient`。把兼容服务地址、访问密钥和模型名分别填入
`HUAWEIAI_PANGU_BASE_URL`、`HUAWEIAI_PANGU_API_KEY` 和 `HUAWEIAI_PANGU_MODEL`，这里不直接读取 IAM 的 AK/SK。

### 4.4 文本生成

项目中 `GET /ask` 通过 `ChatClient` 生成回答。第 4.5 和 5.2 节是手写的扩展示例，放在启动类所在包的 `controller` 子包下。

使用华为 Pangu 大模型进行文本生成：[ChatExtensionController](#52-控制器类)

### 4.5 多轮对话

使用华为 Pangu 大模型进行多轮对话。这里用 `@SessionScope` 为每个 HTTP 会话单独保存对话记录，连续提问时要带上第一次请求返回的
Cookie。

```java
package io.github.partmeai.huaweiai.pangu.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.web.context.annotation.SessionScope;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@SessionScope
public class MultiTurnChatController {

    @Autowired
    private ChatClient chatClient;

    private final List<Message> messageHistory = new ArrayList<>();

    @PostMapping("/chat/multi")
    public synchronized String multiChat(@RequestBody String message) {
        // 先加入系统消息，再带上历史和这次的问题
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage("你是一个智能助手，用中文回答用户问题。"));
        messages.addAll(messageHistory);
        UserMessage question = new UserMessage(message);
        messages.add(question);
        Prompt prompt = new Prompt(messages);

        // 调用模型
        String response = chatClient.prompt(prompt).call().content();

        // 把本轮问题和助手回复一起加入历史
        messageHistory.add(question);
        messageHistory.add(new AssistantMessage(response));

        return response;
    }
}
```

## 五、完整示例

### 5.1 主应用类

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

### 5.2 控制器类

```java
package io.github.partmeai.huaweiai.pangu.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ChatExtensionController {

    @Autowired
    private ChatClient chatClient;

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        Prompt prompt = new Prompt(List.of(
            new SystemMessage("你是一个智能助手，用中文回答用户问题。"),
            new UserMessage(message)
        ));
        return chatClient.prompt(prompt).call().content();
    }
}
```

## 六、测试方法

在仓库根目录启动项目。

```bash
mvn -B -ntp -pl spring-ai-huaweiai-pangu -am package
java -jar spring-ai-huaweiai-pangu/target/spring-ai-huaweiai-pangu-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

先试项目里的 `/ask` 和 `/v1/generate`，前者由 `ChatClient` 返回文本，后者由 `ChatModel` 返回带 `generation` 的
JSON。它们都不会自动保存上一次请求的内容。

```bash
curl -fsS -G 'http://localhost:8080/ask' --data-urlencode 'question=什么是人工智能？'
curl -fsS -G 'http://localhost:8080/v1/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
```

如果已经添加了上面的扩展控制器，也可以直接在 IDE 中运行下面的实验。

1. **启动应用**：运行 `SpringAiHuaweiAiPanguApplication` 类
2. **测试文本生成**：
   ```bash
   curl -G "http://localhost:8080/chat" --data-urlencode "message=你好，介绍一下华为 Pangu 大模型"
   ```
3. **测试多轮对话**：
   ```bash
   curl -c pangu.cookies -X POST http://localhost:8080/chat/multi \
     -H "Content-Type: text/plain" \
     -d "什么是人工智能？"
   curl -b pangu.cookies -X POST http://localhost:8080/chat/multi \
     -H "Content-Type: text/plain" \
     -d "它有什么应用？"
   ```

## 七、最佳实践

1. **模型选择**：根据具体需求选择合适的 Pangu 模型版本
2. **参数调优**：根据应用场景调整温度等参数
3. **提示设计**：精心设计系统提示，明确助手的角色和行为
4. **错误处理**：实现适当的错误处理和重试机制
5. **成本控制**：监控 API 使用情况，设置合理的使用限制
6. **安全考虑**：避免在提示中包含敏感信息

## 八、相关资源

- [华为 Pangu 大模型官方文档](https://www.huaweicloud.com/product/pangu.html)
- [Spring AI 官方文档](https://spring.io/projects/spring-ai)
- [华为云 AI 服务](https://www.huaweicloud.com/product/ai.html)

### 8.1 与 Starter 配合使用

本例用的是 `spring-ai-starter-model-openai`，配置前缀为 `spring.ai.openai`
。可以对照[本模块的依赖](../../../spring-ai-huaweiai-pangu/pom.xml)
和[模型配置](../../../spring-ai-huaweiai-pangu/src/main/resources/application.properties)一起看。
