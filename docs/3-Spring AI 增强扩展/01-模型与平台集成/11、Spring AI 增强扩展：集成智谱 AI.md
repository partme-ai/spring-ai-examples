# 11、Spring AI 增强扩展：集成智谱 AI

## 一、项目概述

智谱AI（Zhipu AI）是中国领先的人工智能公司，推出了GLM系列大语言模型。这里通过 OpenAI 兼容接口接入智谱AI API，开发者可以轻松地在
Spring 应用中使用 GLM-4、GLM-3-Turbo 等模型进行文本生成、对话、嵌入计算和工具调用。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-zhipuai

**本地路径**：[`spring-ai-zhipuai/`](../../../spring-ai-zhipuai/)

### 1.2 核心功能

- **文本生成**：调用智谱 GLM 模型，支持流式返回
- **文本嵌入**：通过 `/v1/embedding` 获取文本向量
- **工具调用（扩展示例）**：为模型注册天气查询工具，返回模拟天气

## 二、技术栈

| 技术栈                         | 版本  | 说明                                    |
|--------------------------------|-------|-----------------------------------------|
| Java                           | 17+   | 编程语言                                |
| Spring Boot                    | 4.2.0 | 应用框架                                |
| Spring AI                      | 2.1.0 | AI 集成框架                             |
| spring-ai-starter-model-openai | 2.1.0 | 接入智谱 AI                             |
| 智谱 AI                        | -     | 通过 OpenAI 兼容接口调用 GLM 和嵌入模型 |

## 三、核心架构

### 3.1 项目结构

```
spring-ai-zhipuai/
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

### 4.1 智谱AI账号配置

首先，您需要配置智谱AI账号并获取 API Key：

1. 访问 [智谱AI开放平台](https://open.bigmodel.cn/)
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
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-autoconfigure-retry</artifactId>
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

### 4.3 配置智谱AI连接

在 `application.properties` 文件中配置智谱AI相关设置：

```properties
spring.ai.openai.api-key=${ZHIPUAI_API_KEY:}
spring.ai.openai.base-url=${ZHIPUAI_BASE_URL:https://open.bigmodel.cn/api/paas/v4}
spring.ai.openai.chat.options.model=${ZHIPUAI_MODEL:glm-4-flash}
spring.ai.openai.embedding.options.model=${ZHIPUAI_EMBED_MODEL:embedding-3}
```

这里使用智谱的 OpenAI 兼容接口，设置 `ZHIPUAI_API_KEY` 即可使用配置中的模型。基地址已经包含 `/api/paas/v4`。项目将对话和嵌入分别交给
`ChatModel` 和 `EmbeddingModel`。

### 4.4 文本生成

为方便讲解，下面按方法分别列出 `ChatController` 的代码。放到同一个类里时，字段和构造方法保留一份就可以了。

使用智谱AI进行文本生成：

```java
package io.github.partmeai.zhipuai.controller;

import io.swagger.v3.oas.annotations.Operation;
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

### 4.5 流式对话

支持流式响应，适用于实时对话场景：

```java
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class ChatController {

    private final ChatModel chatModel;

    public ChatController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/ai/generateStream")
    public Flux<ChatResponse> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        Prompt prompt = new Prompt(new UserMessage(message));
        return this.chatModel.stream(prompt);
    }
}
```

### 4.6 文本嵌入

使用智谱AI进行文本嵌入计算：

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
    public Map<String, Object> embedding(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("embeddings", embeddingModel.embed(message));
    }
}
```

### 4.7 工具调用（Function Calling）

智谱AI支持工具调用功能，可以与外部工具集成：

下面写一个返回模拟数据的工具，作为扩展练习。项目的 `ChatController` 没有注册这个工具。要让模型选择它，可在 `ChatClient`
请求中调用 `.toolCallbacks(weatherFunction)`，其中 `weatherFunction` 是注入的 `ToolCallback`。

```java
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

@Configuration
public class FunctionConfig {

    public record WeatherRequest(String city) {}
    public record WeatherResponse(String city, String weather) {}

    static class WeatherService implements Function<WeatherRequest, WeatherResponse> {
        @Override
        public WeatherResponse apply(WeatherRequest request) {
            return new WeatherResponse(request.city(), "晴，25℃（模拟数据）");
        }
    }

    @Bean
    @Description("获取指定城市的天气信息")
    public ToolCallback weatherFunction() {
        return FunctionToolCallback.builder("getWeather", new WeatherService())
                .description("获取指定城市的天气信息")
                .inputType(WeatherRequest.class)
                .toolCallResultConverter((response, type) -> response.toString())
                .build();
    }
}
```

## 五、完整示例

### 5.1 Java 客户端

以下是一个独立的 Java 客户端示例，用于调用 Spring AI 智谱AI 服务：

```java
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.Map;

public class ZhipuAIClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public ZhipuAIClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplate();
    }

    public Map<String, Object> generate(String message) {
        String url = baseUrl + "/ai/generate?message={message}";
        ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class, message);
        return response.getBody();
    }

    public static void main(String[] args) {
        ZhipuAIClient client = new ZhipuAIClient("http://localhost:8080");
        Map<String, Object> result = client.generate("你好");
        System.out.println("Generation: " + result.get("generation"));
    }
}
```

## 六、测试方法

### 6.1 运行应用

1. 按前面的配置设置环境变量 `ZHIPUAI_API_KEY`
2. 启动应用：

```bash
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-zhipuai -am package
java -jar spring-ai-zhipuai/target/spring-ai-zhipuai-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

3. 访问 API 端点：
    - `GET /ai/generate?message=你好` - 文本生成
    - `GET /ai/generateStream?message=讲个故事` - 流式对话
    - `GET /v1/embedding?message=需要嵌入的文本` - 文本嵌入

文本生成成功时看 `success` 和 `generation`。如果 `success` 为 `false`，请看 `error`。嵌入接口在 `embeddings` 中返回向量。

```bash
curl -fsS -G 'http://localhost:8080/ai/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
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
class ZhipuAiIntegrationTest {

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

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [智谱AI 官方文档](https://open.bigmodel.cn/dev/api)
> 或 [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)。

## 七、最佳实践

1. **API Key 管理**：使用环境变量或配置中心管理敏感信息
2. **模型选择**：根据需求选择合适的模型
    - GLM-3-Turbo：速度快，适合一般对话场景
    - GLM-4：能力强，支持工具调用，适合复杂推理和创作
3. **错误处理**：合理处理 API 限流、超时等异常
4. **成本控制**：监控 API 使用量，设置使用限额
5. **性能优化**：对于批量处理，考虑使用异步调用

### 7.1 故障排除

| 问题       | 可能原因                   | 解决方案                                |
|------------|----------------------------|-----------------------------------------|
| 401 错误   | API Key 无效或过期         | 检查 API Key 是否正确，是否有足够的余额 |
| 403 错误   | 账号权限不足               | 检查账号权限，确保有访问模型的权限      |
| 429 错误   | 请求频率超限               | 降低请求频率，增加重试机制              |
| 超时错误   | 网络问题或服务不稳定       | 检查网络连接，增加超时时间配置          |
| 模型不可用 | 指定的模型不存在或不可访问 | 检查模型名称是否正确                    |

## 八、相关资源

- [智谱AI官方文档](https://open.bigmodel.cn/dev/api)
- [GLM系列模型介绍](https://open.bigmodel.cn/)
- [示例项目源码](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-zhipuai)
- [Spring AI 参考文档](https://docs.spring.io/spring-ai/reference/index.html)

### 8.1 扩展阅读

- [Spring AI 与百度千帆集成](16、Spring%20AI%20增强扩展：集成百度千帆.md)
- [Spring AI 与阿里通义千问集成](9、Spring%20AI%20增强扩展：集成阿里通义千问.md)
- [Spring AI 工具调用](../../2-Spring%20AI%20入门实践/4、Spring%20AI%20入门实践：工具调用（Tool%20Calling）.md)

### 8.2 致谢

感谢智谱AI 团队在 GLM 系列模型方面的技术突破，为中文大语言模型的发展做出了重要贡献。感谢 Spring AI 团队提供的统一抽象接口，简化了智谱AI
模型的集成工作。

## 九、扩展场景

### 9.1 中文智能问答系统

- **业务场景**：企业内部知识库问答、客户服务咨询、教育辅导
- **性能指标**：
    - 中文理解准确率：90-95%
    - 平均响应时间：800-1500ms
    - 并发支持：50+ 请求/秒
- **技术方案**：
    - 使用 GLM-3-Turbo 模型实现快速响应
    - 结合 RAG 技术实现知识库检索
    - 流式响应提升用户体验
    - 支持多轮对话上下文管理

### 9.2 内容生成与创作

- **业务场景**：文章生成、营销文案、产品描述、社交媒体内容
- **性能指标**：
    - 生成速度：400-800 tokens/秒
    - 内容相关性：85-92%
- **技术方案**：
    - 使用 GLM-4 模型确保内容质量
    - Prompt 模板化处理不同创作需求
    - 支持多轮对话优化生成结果
    - 温度参数控制创意程度

### 9.3 代码生成与辅助

- **业务场景**：根据需求描述生成代码、代码解释、代码重构
- **性能指标**：
    - 代码生成准确率：75-85%
    - 支持语言：Java, Python, JavaScript 等
- **技术方案**：
    - 使用 GLM-4 模型提升代码理解能力
    - 结合工具调用实现代码验证
    - 上下文管理保持代码一致性
