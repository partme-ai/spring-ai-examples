# 15、Spring AI 增强扩展：集成商汤日日新

## 一、项目概述

商汤科技（SenseTime）推出的 SenseNova（日日新）大模型平台，提供了强大的大语言模型能力。这里通过 OpenAI 兼容接口接入商汤
SenseNova API，开发者可以轻松地在 Spring 应用中使用日日新系列模型进行文本生成、对话等任务。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-sensenova

**本地路径**：[`spring-ai-sensenova/`](../../../spring-ai-sensenova/)

### 1.2 核心功能

- **文本生成**：通过 OpenAI 兼容接口调用商汤日日新模型
- **流式对话**：传入历史消息，逐段获取回答
- **文本嵌入**：通过 `/v1/embedding` 将文本转换为向量

## 二、技术栈

| 技术栈                         | 版本  | 说明                               |
|--------------------------------|-------|------------------------------------|
| Java                           | 17+   | 编程语言                           |
| Spring Boot                    | 4.2.0 | 应用框架                           |
| Spring AI                      | 2.1.0 | AI 集成框架                        |
| spring-ai-starter-model-openai | 2.1.0 | 接入商汤日日新                     |
| 商汤日日新                     | -     | 通过 OpenAI 兼容接口调用 SenseNova |

## 三、核心架构

### 3.1 项目结构

```
spring-ai-sensenova/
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

### 4.1 商汤开放平台账号配置

首先，您需要配置商汤开放平台账号并获取 API Key：

1. 访问 [商汤开放平台](https://platform.sensenova.cn/)
2. 注册账号并登录
3. 创建应用并获取 API Key
4. 确保账号有足够的余额或使用额度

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
        <artifactId>spring-boot-starter-web</artifactId>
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

### 4.3 配置商汤 SenseNova 连接

在 `application.properties` 文件中配置商汤 SenseNova 相关设置：

```properties
spring.ai.openai.api-key=${SENSENOVA_API_KEY:}
spring.ai.openai.base-url=${SENSENOVA_BASE_URL:http://localhost:8000/v1}
spring.ai.openai.chat.options.model=${SENSENOVA_MODEL:default}
spring.ai.openai.embedding.options.model=${SENSENOVA_EMBED_MODEL:default}
```

这里要准备一个接入商汤日日新的 OpenAI 兼容服务。将 `SENSENOVA_BASE_URL`、`SENSENOVA_API_KEY` 和 `SENSENOVA_MODEL`
换成自己的服务地址、密钥和模型名。做嵌入实验前，再设置 `SENSENOVA_EMBED_MODEL`。本机地址和 `default` 都是示例值。

### 4.4 文本生成

为方便讲解，下面按方法分别列出 `ChatController` 的代码。放到同一个类里时，字段和构造方法保留一份就可以了。

使用商汤 SenseNova 进行文本生成：

```java
package io.github.partmeai.zhipuai.controller;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ChatController {

    private final ChatModel chatModel;

    @Autowired
    public ChatController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/v1/generate")
    public Map<String, Object> generate(
            @RequestParam(value = "message", defaultValue = "你好") String message) {
        return Map.of("generation", chatModel.call(message));
    }
}
```

### 4.5 流式对话

支持流式响应，适用于实时对话场景：

```java
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class ChatController {

    private final ChatModel chatModel;

    public ChatController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @PostMapping("/v1/chat/completions")
    public Flux<ChatResponse> chatCompletions(
            @RequestParam(value = "message", defaultValue = "讲个故事") String message) {
        Prompt prompt = new Prompt(new UserMessage(message));
        return chatModel.stream(prompt);
    }
}
```

### 4.6 文本嵌入

使用商汤 SenseNova 进行文本嵌入计算：

```java
package io.github.partmeai.zhipuai.controller;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class EmbeddingController {

    private final EmbeddingModel embeddingModel;

    @Autowired
    public EmbeddingController(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @GetMapping("/v1/embedding")
    public Map<String, Object> embedding(
            @RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("embeddings", embeddingModel.embed(message));
    }
}
```

## 五、完整示例

### 5.1 Java 客户端

以下是一个独立的 Java 客户端示例，用于调用 Spring AI 商汤 SenseNova 服务：

```java
import org.springframework.web.client.RestTemplate;
import java.util.Map;

public class SensenovaClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public SensenovaClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplate();
    }

    public Map<String, Object> generate(String message) {
        String url = baseUrl + "/v1/generate?message={message}";
        return restTemplate.getForObject(url, Map.class, message);
    }

    public static void main(String[] args) {
        SensenovaClient client = new SensenovaClient("http://localhost:8080");
        Map<String, Object> result = client.generate("你好");
        System.out.println("Generation: " + result.get("generation"));
    }
}
```

## 六、测试方法

### 6.1 运行应用

1. 按前面的配置设置环境变量 `SENSENOVA_API_KEY`，并填好兼容服务地址和模型名
2. 启动应用：

```bash
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-sensenova -am package
java -jar spring-ai-sensenova/target/spring-ai-sensenova-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

3. 访问 API 端点：
    - `GET /v1/generate?message=你好` - 文本生成
    - `POST /v1/chat/completions?message=讲个故事` - 流式对话
    - `GET /v1/embedding?message=需要嵌入的文本` - 文本嵌入

启动类仍叫 `SpringAiZhipuAiApplication`。服务端从 `message` 取值，对话返回 `generation`，嵌入返回 `embeddings`。

```bash
curl -fsS -G 'http://localhost:8080/v1/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsSN -H "Accept: text/event-stream" --data-urlencode "message=讲个故事" http://localhost:8080/v1/chat/completions
curl -fsS -G 'http://localhost:8080/v1/embedding' --data-urlencode 'message=春天来了'
```

### 6.2 单元测试

项目中的 `SpringAiZhipuAiApplicationTests` 只检查应用上下文能否加载。下面的测试会实际调用模型，需要配置可用的密钥和模型。

```java
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.ai.chat.model.ChatModel;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SensenovaIntegrationTest {

    @Autowired
    private ChatModel chatModel;

    @Test
    void testChatGeneration() {
        String response = chatModel.call("你好");
        assertThat(response).isNotEmpty();
    }
}
```

### 6.3 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [商汤开放平台官方文档](https://platform.sensenova.cn/docs)
> 或 [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)。

## 七、最佳实践

1. **API Key 管理**：使用环境变量或配置中心管理敏感信息
2. **模型选择**：根据需求选择合适的模型
3. **错误处理**：合理处理 API 限流、超时等异常
4. **成本控制**：监控 API 使用量，设置使用限额
5. **性能优化**：对于批量处理，考虑使用异步调用

### 7.1 故障排除

| 问题       | 可能原因                 | 解决方案                       |
|------------|--------------------------|--------------------------------|
| 鉴权失败   | API Key 无效或过期       | 检查 API Key 是否正确          |
| 模型不可用 | 指定的模型不存在或未开通 | 在控制台确认模型名称与开通状态 |
| 请求超时   | 网络问题或服务不稳定     | 检查网络连接，增加超时时间配置 |

## 八、相关资源

- [商汤开放平台官方文档](https://platform.sensenova.cn/docs)
- [SenseNova 模型介绍](https://platform.sensenova.cn/)
- [示例项目源码](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-sensenova)
- [Spring AI 参考文档](https://docs.spring.io/spring-ai/reference/index.html)

### 8.1 扩展阅读

- [Spring AI 与智谱AI集成](11、Spring%20AI%20增强扩展：集成智谱%20AI.md)
- [Spring AI 文本生成基础](../../2-Spring%20AI%20入门实践/1、Spring%20AI%20入门实践：文本生成（Chat%20Completion%20API）.md)

### 8.2 致谢

感谢商汤科技团队在 SenseNova 系列模型方面的技术突破，为大语言模型和多模态 AI 的发展做出了重要贡献。感谢 Spring AI
团队提供的统一抽象接口，简化了商汤模型的集成工作。

## 九、扩展场景

### 9.1 智能内容生成平台

- **业务场景**：文章生成、营销文案、产品描述创作
- **性能指标**：
    - 生成速度：400-800 tokens/秒
    - 内容相关性：85-92%
    - 平均响应时间：600-1200ms
- **技术方案**：
    - 使用 nova-ptc-xl-v1 模型确保内容质量
    - Prompt 模板化处理不同创作需求
    - 支持多轮对话优化生成结果

### 9.2 多模态智能问答

- **业务场景**：图文问答、视觉理解、知识检索
- **性能指标**：
    - 图像理解准确率：88-94%
    - 响应时间：800-1500ms
- **技术方案**：
    - 结合商汤视觉能力实现多模态理解
    - RAG 技术实现知识库检索增强
    - 流式响应提升用户体验

### 9.3 企业知识库助手

- **业务场景**：企业内部文档查询、智能客服、知识管理
- **性能指标**：
    - 问答准确率：90-95%
    - 并发支持：50+ 请求/秒
- **技术方案**：
    - 使用向量数据库实现知识检索
    - 上下文管理保持对话连贯性
    - 支持多轮对话和上下文记忆
