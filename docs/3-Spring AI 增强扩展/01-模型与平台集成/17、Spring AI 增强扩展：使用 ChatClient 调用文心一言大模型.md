# 17、Spring AI 增强扩展：使用 ChatClient 调用文心一言大模型

## 一、项目概述

文心一言（ERNIE Bot）是百度开发的通用人工智能模型，具有强大的中文理解和生成能力。这里通过 OpenAI 兼容接口接入文心一言，开发者可以在
Spring 应用中轻松使用文心一言的各种功能。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-qianfan

**本地路径**：[`spring-ai-qianfan/`](../../../spring-ai-qianfan/)

### 1.2 核心功能

- **文本生成**：通过 `ChatClient` 调用文心一言，使用 `/ask` 获取回答
- **提示模板**：通过 `/v1/prompt` 将问题填入模板
- **文本嵌入**：将输入的文本转换为向量

## 二、技术栈

| 技术栈                         | 版本  | 说明                           |
|--------------------------------|-------|--------------------------------|
| Java                           | 17+   | 编程语言                       |
| Spring Boot                    | 4.2.0 | 应用框架                       |
| Spring AI                      | 2.1.0 | AI 集成框架                    |
| spring-ai-starter-model-openai | 2.1.0 | 接入文心一言                   |
| 文心一言                       | -     | 通过百度千帆的兼容接口调用模型 |

## 三、核心架构

### 3.1 项目结构

```
spring-ai-qianfan/
├── src/
│   ├── main/
│   │   ├── java/io/github/partmeai/baidu/qianfan/
│   │   │   ├── SpringAiBaiduAiQianfanApplication.java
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
│   └── test/java/io/github/partmeai/baidu/qianfan/
│       └── SpringAiBaiduAiQianfanApplicationTests.java
└── pom.xml
```

## 四、实现步骤

### 4.1 获取百度千帆 API 密钥

首先，您需要在百度千帆平台注册账号并获取 API 密钥：

1. 访问 [百度千帆平台](https://cloud.baidu.com/product/wenxinworkshop)
2. 注册账号并登录
3. 创建应用并获取 API 密钥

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

在 `application.properties` 文件中配置百度千帆相关设置：

```properties
spring.ai.openai.api-key=${QIANFAN_API_KEY:}
spring.ai.openai.base-url=${QIANFAN_BASE_URL:https://qianfan.baidubce.com/v2}
spring.ai.openai.chat.options.model=${QIANFAN_MODEL:ernie-4.5-8k}
spring.ai.openai.embedding.options.model=${QIANFAN_EMBED_MODEL:embedding-v1}
```

这里沿用上一篇的 `spring-ai-qianfan` 模块，通过千帆 v2 兼容接口访问文心模型。只需配置 `QIANFAN_API_KEY`，换模型时再分别设置
`QIANFAN_MODEL` 和 `QIANFAN_EMBED_MODEL`。

### 4.4 文本生成

项目中 `GET /ask` 通过 `ChatClient` 生成回答。第 4.5 和 5.2 节是手写的扩展示例，放在启动类所在包的 `controller` 子包下。

使用文心一言进行文本生成：[ChatExtensionController](#52-控制器类)

### 4.5 文本嵌入

使用文心一言进行文本嵌入：

```java
package io.github.partmeai.baidu.qianfan.controller;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmbeddingExtensionController {

    @Autowired
    private EmbeddingModel embeddingModel;

    @PostMapping("/embed")
    public float[] embed(@RequestBody String text) {
        return embeddingModel.embed(text);
    }
}
```

## 五、完整示例

### 5.1 主应用类

```java
package io.github.partmeai.baidu.qianfan;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SpringAiBaiduAiQianfanApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiBaiduAiQianfanApplication.class, args);
    }

    /**
     * 供路由与演示使用的 {@link ChatClient}（基于千帆 {@link ChatModel} 实现）。
     */
    @Bean
    ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}
```

### 5.2 控制器类

```java
package io.github.partmeai.baidu.qianfan.controller;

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
mvn -B -ntp -pl spring-ai-qianfan -am package
java -jar spring-ai-qianfan/target/spring-ai-qianfan-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

先调用项目已有的 `/ask`，看看 `ChatClient` 返回的文本。再调用 `/v1/embedding`，从 `embeddings` 中获取向量。

```bash
curl -fsS -G 'http://localhost:8080/ask' --data-urlencode 'question=什么是人工智能？'
curl -fsS -G 'http://localhost:8080/v1/embedding' --data-urlencode 'message=春天来了'
```

如果已经添加了上面的扩展控制器，也可以直接在 IDE 中运行下面的实验。

1. **启动应用**：运行 `SpringAiBaiduAiQianfanApplication` 类
2. **测试文本生成**：
   ```bash
   curl -G "http://localhost:8080/chat" --data-urlencode "message=你好，介绍一下文心一言"
   ```
3. **测试文本嵌入**：
   ```bash
   curl -X POST http://localhost:8080/embed \
     -H "Content-Type: text/plain" \
     -d "Spring AI 集成文心一言"
   ```

## 七、最佳实践

1. **模型选择**：根据具体需求选择合适的文心一言模型版本
2. **参数调优**：根据应用场景调整温度等参数
3. **提示设计**：精心设计系统提示，明确助手的角色和行为
4. **错误处理**：实现适当的错误处理和重试机制
5. **成本控制**：监控 API 使用情况，设置合理的使用限制
6. **安全考虑**：避免在提示中包含敏感信息

## 八、相关资源

- [百度千帆官方文档](https://cloud.baidu.com/doc/WENXINWORKSHOP/s/)
- [Spring AI 官方文档](https://spring.io/projects/spring-ai)
- [文心一言官方网站](https://yiyan.baidu.com/)

### 8.1 深度用法

百度千帆 / 文心产品线以[官方文档](https://cloud.baidu.com/doc/WENXINWORKSHOP/s/)为准，包含更多高级功能和配置选项。
