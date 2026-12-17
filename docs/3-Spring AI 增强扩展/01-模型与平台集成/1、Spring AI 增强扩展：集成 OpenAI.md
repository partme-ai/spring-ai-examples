# 1、Spring AI 增强扩展：集成 OpenAI

## 一、项目概述

OpenAI 是人工智能领域的领先公司，提供了强大的 GPT 系列大语言模型。Spring AI 提供了对 OpenAI API 的集成支持，使得开发者可以轻松地在
Spring 应用中使用 GPT、GPT Image 等模型进行文本生成、图像生成和嵌入计算。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-openai

**本地路径**：[`spring-ai-openai/`](../../../spring-ai-openai/)

### 1.2 核心功能

- **文本生成**：调用 GPT 模型，支持一次返回和流式返回
- **图像生成**：通过 `/imagegen` 根据提示词生成图片
- **文本嵌入**：将文本转换为向量

## 二、技术栈

| 技术栈                         | 版本  | 说明                         |
|--------------------------------|-------|------------------------------|
| Java                           | 17+   | 编程语言                     |
| Spring Boot                    | 4.2.0 | 应用框架                     |
| Spring AI                      | 2.1.0 | AI 集成框架                  |
| spring-ai-starter-model-openai | 2.1.0 | 接入 OpenAI                  |
| OpenAI                         | -     | 调用 GPT、图像生成和嵌入模型 |

## 三、核心架构

### 3.1 项目结构

```
spring-ai-openai/
├── src/
│   ├── main/
│   │   ├── java/io/github/partmeai/openai/
│   │   │   ├── SpringAiOpenAiApplication.java
│   │   │   ├── config/
│   │   │   │   └── Config.java
│   │   │   ├── controller/
│   │   │   │   ├── ChatController.java
│   │   │   │   ├── EmbeddingController.java
│   │   │   │   ├── ImageGenController.java
│   │   │   │   └── ImageGenRequest.java
│   │   │   └── service/
│   │   │       └── MockWeatherService.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/java/io/github/partmeai/openai/
│       └── SpringAiGemmaApplicationTests.java
└── pom.xml
```

## 四、实现步骤

### 4.1 OpenAI 账号配置

首先，您需要配置 OpenAI 账号并获取 API Key：

1. 访问 [OpenAI 平台](https://platform.openai.com/)
2. 注册账号并登录
3. 在 API Keys 页面创建新的 API Key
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

### 4.3 配置 OpenAI 连接

在 `application.properties` 文件中配置 OpenAI 相关设置：

```properties
spring.ai.openai.base-url=${OPENAI_BASE_URL:https://api.openai.com/v1}
spring.ai.openai.api-key=${OPENAI_API_KEY:}
spring.ai.openai.chat.options.model=${OPENAI_CHAT_MODEL:gpt-5.4-mini}
spring.ai.openai.chat.options.temperature=0.8
spring.ai.openai.image.options.model=${OPENAI_IMAGE_MODEL:gpt-image-1}
spring.ai.openai.image.options.n=1
spring.ai.openai.image.options.size=1024x1024
spring.ai.retry.max-attempts=3
spring.ai.retry.backoff.initial-interval=2000
spring.ai.retry.backoff.multiplier=2
spring.ai.retry.backoff.max-interval=5000
spring.ai.retry.on-client-errors=true
spring.ai.retry.exclude-on-http-codes=400,401,403,404,405,406,407,408,409,410,411,412,413,414,415,416,417,418,421,422,423,424,426,428,429,431,451,500,501,502,503,504,505,506,507,508,510,511
```

默认对话模型是 `gpt-5.4-mini`，图像模型是 `gpt-image-1`。把密钥放在环境变量 `OPENAI_API_KEY` 中，切换模型时分别设置
`OPENAI_CHAT_MODEL` 和 `OPENAI_IMAGE_MODEL`。使用兼容服务时，`OPENAI_BASE_URL` 要包含服务要求的版本路径。

### 4.4 文本生成

为方便讲解，下面按方法分别列出 `ChatController` 的代码。放到同一个类里时，字段和构造方法保留一份就可以了。

使用 OpenAI 进行文本生成：

```java
package io.github.partmeai.openai.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ChatController {

    private final OpenAiChatModel chatModel;

    @Autowired
    public ChatController(OpenAiChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * 文本生成
     * @param message 提示词
     * @return 响应结果
     */
    @GetMapping("/ai/generate")
    @Operation(summary = "文本生成")
    public Map<String, Object> generate(@RequestParam(value = "message", defaultValue = "你好！") String message) {
        try {
            String response = chatModel.call(message);
            return Map.of(
                "success", true,
                "generation", response,
                "message", "Generated successfully"
            );
        } catch (Exception e) {
            return Map.of(
                "success", false,
                "error", e.getMessage(),
                "message", "Generation failed"
            );
        }
    }
}
```

### 4.5 流式文本生成

支持流式响应，适用于实时对话场景：

```java
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class ChatController {

    private final OpenAiChatModel chatModel;

    public ChatController(OpenAiChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/ai/generateStream")
    public Flux<ChatResponse> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        Prompt prompt = new Prompt(new UserMessage(message));
        return this.chatModel.stream(prompt);
    }
}
```

### 4.6 图像生成

使用配置中的 `gpt-image-1` 模型生成图片。下面先判断模型是否返回了 Base64 数据，只有拿到 HTTPS 图片地址时才会重定向。

```java
package io.github.partmeai.openai.controller;

import org.springframework.ai.image.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.Map;
import java.util.Objects;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
public class ImageGenController {

    private final ImageModel imageModel;

    public ImageGenController(ImageModel imageModel) {
        this.imageModel = imageModel;
    }

    @PostMapping("/imagegen")
    public ResponseEntity<?> imageGen(@RequestBody ImageGenRequest request) {
        if (!StringUtils.hasText(request.prompt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "prompt 不能为空");
        }
        ImageResponse response = imageModel.call(new ImagePrompt(request.prompt()));
        if (Objects.nonNull(response) && Objects.nonNull(response.getResult())
                && Objects.nonNull(response.getResult().getOutput())) {
            Image image = response.getResult().getOutput();
            if (StringUtils.hasText(image.getB64Json())) {
                return ResponseEntity.ok(Map.of("b64_json", image.getB64Json()));
            }
            if (StringUtils.hasText(image.getUrl()) && image.getUrl().startsWith("https://")) {
                return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(image.getUrl())).build();
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "模型没有返回可用图片");
    }
}
```

项目把请求类写成了一个 record，调用 `request.prompt()` 就能取到提示词。

```java
package io.github.partmeai.openai.controller;

public record ImageGenRequest(String prompt) {
}
```

也可以像下面这样手写请求类。两种写法选一种即可，使用普通 Java 类时把上面的 `request.prompt()` 换成 `request.getPrompt()`。

```java
package io.github.partmeai.openai.controller;

public class ImageGenRequest {
    private String prompt;

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
}
```

### 4.7 文本嵌入

使用 OpenAI 进行文本嵌入计算：

```java
package io.github.partmeai.openai.controller;

import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class EmbeddingController {

    private final OpenAiEmbeddingModel embeddingModel;

    @Autowired
    public EmbeddingController(OpenAiEmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @GetMapping("/v1/embedding")
    public Map<String, Object> embedding(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("embeddings", embeddingModel.embed(message));
    }
}
```

## 五、完整示例

### 5.1 Java 客户端

以下是一个独立的 Java 客户端示例，用于调用 Spring AI OpenAI 服务：

```java
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.Map;

public class OpenAIClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public OpenAIClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplate();
    }

    public Map<String, Object> generate(String message) {
        String url = baseUrl + "/ai/generate?message={message}";
        ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class, message);
        return response.getBody();
    }

    public static void main(String[] args) {
        OpenAIClient client = new OpenAIClient("http://localhost:8080");
        Map<String, Object> result = client.generate("你好");
        System.out.println("Generation: " + result.get("generation"));
    }
}
```

## 六、测试方法

### 6.1 运行应用

1. 按前面的配置设置环境变量 `OPENAI_API_KEY`
2. 启动应用：

```bash
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-openai -am package
java -jar spring-ai-openai/target/spring-ai-openai-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

3. 访问 API 端点：
    - `GET /ai/generate?message=你好` - 文本生成
    - `GET /ai/generateStream?message=讲个故事` - 流式文本生成
    - `POST /imagegen` - 图像生成
    - `GET /v1/embedding?message=需要嵌入的文本` - 文本嵌入

文本生成成功时，`success` 为 `true`，回答在 `generation` 中。测试图片时，空提示返回 400，生成成功后可能收到 `b64_json` 或指向
HTTPS 图片的 302 响应，拿不到可用图片时返回 502。

```bash
curl -fsS -G 'http://localhost:8080/ai/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsS -X POST http://localhost:8080/imagegen -H "Content-Type: application/json" -d '{"prompt":"水彩画里的春天"}'
```

### 6.2 单元测试

项目中的 `SpringAiGemmaApplicationTests` 只检查应用上下文能否加载。下面的测试会实际调用模型，需要配置可用的密钥和模型。

```java
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.ai.openai.OpenAiChatModel;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OpenAiIntegrationTest {

    @Autowired
    private OpenAiChatModel chatModel;

    @Test
    void testChatGeneration() {
        String response = chatModel.call("你好");
        assertThat(response).isNotEmpty();
    }
}
```

### 6.3 集成测试

可以用第 6.1 节的请求做端点测试，除了 HTTP 状态码，还要检查生成结果和图片内容。

### 6.4 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [OpenAI 官方文档](https://platform.openai.com/docs)
> 或 [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)。

## 七、最佳实践

1. **API Key 管理**：不要将 API Key 硬编码在代码中，使用环境变量或配置中心
2. **错误处理**：合理处理 OpenAI API 的限流、超时等异常
3. **成本控制**：监控 API 使用量，设置使用限额
4. **性能优化**：对于批量处理，考虑使用异步调用和缓存
5. **模型选择**：先用默认的 `gpt-5.4-mini` 验证对话，再按需求切换到其他可用模型

### 7.1 故障排除

| 问题       | 可能原因                     | 解决方案                                     |
|------------|------------------------------|----------------------------------------------|
| 401 错误   | API Key 无效或过期           | 检查 API Key 是否正确，是否有足够的余额      |
| 429 错误   | 请求频率超限                 | 降低请求频率，增加重试机制                   |
| 超时错误   | 网络问题或 OpenAI 服务不稳定 | 检查网络连接，增加超时时间配置               |
| 模型不可用 | 指定的模型不存在或不可访问   | 检查模型名称是否正确，确认账号是否有访问权限 |

## 八、相关资源

- [OpenAI 官方文档](https://platform.openai.com/docs/api-reference)
- [本例的 Spring AI 依赖](../../../spring-ai-openai/pom.xml)
- [示例项目源码](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-openai)
- [Spring AI 参考文档](https://docs.spring.io/spring-ai/reference/index.html)

### 8.1 扩展阅读

- [Spring AI 与 Azure OpenAI 集成](2、Spring%20AI%20增强扩展：集成%20Azure%20OpenAI.md)
- [Spring AI 文本生成基础](../../2-Spring%20AI%20入门实践/1、Spring%20AI%20入门实践：文本生成（Chat%20Completion%20API）.md)
- [Spring AI 图片生成 API](../../2-Spring%20AI%20入门实践/10、Spring%20AI%20入门实践：基于%20Stability%20AI%20实现图片生成.md)

### 8.2 致谢

感谢 OpenAI 团队在 GPT 系列模型方面的开创性工作，为大语言模型的发展奠定了重要基础。感谢 Spring AI 团队提供的统一抽象接口，简化了
OpenAI 模型的集成工作。

## 九、扩展场景

### 9.1 智能客服系统

- **业务场景**：7×24 小时在线客户服务，处理用户咨询、产品推荐、售后支持
- **性能指标**：
    - 平均响应时间：500-2000ms
    - 并发支持：100+ 请求/秒（基于 OpenAI API 限额）
    - 问答准确率：85-95%（基于上下文质量）
- **技术方案**：
    - 使用 gpt-5.4-mini 模型进行对话生成
    - 结合 RAG 技术实现知识库检索
    - 流式响应提升用户体验
    - 使用 Redis 缓存常见问题答案

### 9.2 内容创作平台

- **业务场景**：自动生成文章、营销文案、产品描述
- **性能指标**：
    - 生成速度：500-1000 tokens/秒
    - 内容质量：基于温度参数控制（0.7-0.9）
- **技术方案**：
    - 使用 GPT-4 模型确保内容质量
    - Prompt 模板化处理不同创作需求
    - 支持多轮对话优化生成结果

### 9.3 代码生成助手

- **业务场景**：根据需求描述生成代码片段、代码解释、重构建议
- **性能指标**：
    - 代码生成准确率：80-90%
    - 支持语言：Java, Python, JavaScript 等
- **技术方案**：
    - 使用 GPT-4 模型提升代码理解能力
    - 结合 Function Calling 实现代码执行验证
    - 上下文管理保持代码一致性
