# 12、Spring AI 增强扩展：集成 Moonshot AI（月之暗面）

> 基于 Spring AI 框架实现与 Moonshot AI（月之暗面）的集成，提供文本生成、对话交互、嵌入计算等功能，支持 Kimi 等知名大语言模型。

---

## 一、项目概述

本项目是 Spring AI 框架下集成 Moonshot AI 的示例，展示了如何在 Java/Spring Boot 应用中使用 Moonshot AI
的大语言模型进行文本生成、对话和嵌入计算。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-moonshotai

**本地路径**：[`spring-ai-moonshotai/`](../../../spring-ai-moonshotai/)

### 1.2 核心功能

- ✅ 文本生成：支持高质量的中文文本生成
- ✅ 对话交互：支持多轮对话和上下文管理
- ✅ 嵌入计算：支持文本向量化
- ✅ 长文本处理：支持长上下文处理
- ✅ 流式响应：支持实时流式输出
- ✅ 高性能API：优化的 API 调用性能

---

## 二、技术栈

| 技术栈                         | 版本  | 说明                      |
|--------------------------------|-------|---------------------------|
| Java                           | 17+   | 编程语言                  |
| Spring Boot                    | 4.2.0 | 基础框架                  |
| Spring AI                      | 2.1.0 | AI 能力集成               |
| Moonshot AI                    | -     | Kimi Chat 大语言模型      |
| spring-ai-starter-model-openai | -     | 通过兼容接口访问 Moonshot |

---

## 三、核心架构

### 3.1 Moonshot AI 介绍

Moonshot AI（月之暗面）是中国领先的人工智能公司，推出了 Kimi Chat 等知名产品。Kimi
支持超长上下文输入（20万字以上），在中文理解、长文本处理、代码生成等方面表现优秀。

### 3.2 核心特性

| 特性         | 说明                       |
|--------------|----------------------------|
| **长上下文** | 支持 20 万字以上超长上下文 |
| **中文优化** | 针对中文场景深度优化       |
| **代码能力** | 强大的代码生成和理解能力   |
| **多模态**   | 支持文本和图像输入         |
| **高性能**   | 优化的推理性能             |
| **API 稳定** | 企业级 API 稳定性          |

### 3.3 模型规格

| 模型             | 上下文长度 | 特点             |
|------------------|------------|------------------|
| moonshot-v1-8k   | 8K         | 轻量级，快速响应 |
| moonshot-v1-32k  | 32K        | 标准长文本处理   |
| moonshot-v1-128k | 128K       | 超长上下文处理   |

### 3.4 项目结构

```
spring-ai-moonshotai/
├── src/
│   ├── main/
│   │   ├── java/io/github/partmeai/moonshotai/
│   │   │   ├── SpringAiMoonshotAiApplication.java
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
│   └── test/java/io/github/partmeai/moonshotai/
│       └── SpringAiMoonshotAiApplicationTests.java
└── pom.xml
```

#### 3.4.1 文件说明

- `pom.xml` - Maven 依赖配置
- `SpringAiMoonshotAiApplication.java` - Spring Boot 应用入口
- `ChatController.java` - 对话控制器
- `EmbeddingController.java` - 嵌入控制器
- `FunctionConfig.java` - 天气和 IP 归属地查询工具配置
- `application.properties` - 应用配置文件

---

## 四、实现步骤

项目的 `pom.xml` 已经引入 `spring-ai-starter-model-openai`。先看一下 `src/main/resources/application.properties` 中的配置。

```properties
spring.ai.openai.api-key=${MOONSHOTAI_API_KEY:}
spring.ai.openai.base-url=${MOONSHOTAI_BASE_URL:https://api.moonshot.cn/v1}
spring.ai.openai.chat.options.model=${MOONSHOTAI_MODEL:moonshot-v1-8k}
spring.ai.openai.embedding.options.model=${MOONSHOTAI_EMBED_MODEL:default}
```

使用 Moonshot 的 OpenAI 兼容接口时，把密钥放在 `MOONSHOTAI_API_KEY` 中。默认对话模型为 `moonshot-v1-8k`。第 4.5 节还要求服务支持嵌入，
`MOONSHOTAI_EMBED_MODEL` 要填实际模型名，`default` 只是占位值。

### 4.1 聊天控制器

为方便讲解，下面按方法分别列出 `ChatController` 的代码。放到同一个类里时，字段和构造方法保留一份就可以了。

```java
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Moonshot（月之暗面）聊天示例
 */
@RestController
public class ChatController {

    private final ChatModel chatModel;

    @Autowired
    public ChatController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/v1/generate")
    public Map<String, Object> generate(
            @RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", chatModel.call(message));
    }
}
```

### 4.2 提示模板使用

项目使用 `{message}` 接收请求参数。想练习多个变量时，可以把模板换成 `Tell me a {adjective} joke about {topic}`，再传入
`Map.of("adjective", "funny", "topic", "cats")`。

```java
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class ChatController {

    private final ChatModel chatModel;

    public ChatController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/v1/prompt")
    public List<Generation> prompt(
            @RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        PromptTemplate promptTemplate = new PromptTemplate("{message}");
        Prompt prompt = promptTemplate.create(Map.of("message", message));
        return chatModel.call(prompt).getResults();
    }
}
```

### 4.3 流式对话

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
            @RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        Prompt prompt = new Prompt(new UserMessage(message));
        return chatModel.stream(prompt);
    }
}
```

### 4.4 工具调用（Function Calling）

Moonshot AI 支持工具调用功能，可以与外部工具集成：

项目中 `weatherFunction` 负责天气查询，IP 归属地查询使用 `ipRegionFunctionInfo`，工具名是 `getLocationByIp`
。调用模型时还需要显式指定要使用的工具，下面的配置本身只负责注册 Bean。

```java
package io.github.partmeai.moonshotai.functions;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

@Configuration
public class FunctionConfig {

    @Bean
    @Description("获取天气：根据给出的城市ID获取天气信息")
    public Function<GetWeatherFunction.Request, GetWeatherFunction.Response> weatherFunction() {
        return new GetWeatherFunction();
    }

    @Bean
    public ToolCallback ipRegionFunctionInfo() {
        return FunctionToolCallback.builder("getLocationByIp", new PconlineRegionFunction())
                .description("IP地址解析: 根据IP解析IP所在位置信息")
                .inputType(PconlineRegionFunction.Request.class)
                .inputSchema(
                        """
                                {
                                  "type": "object",
                                  "properties": {
                                    "ip": {
                                      "type": "string"
                                    }
                                  },
                                  "required": ["ip"]
                                }""")
                .toolCallResultConverter((response, _type) -> String.format("您的IP当前位置是：%s",
                        ((PconlineRegionFunction.Response) response).addr()))
                .build();
    }
}
```

### 4.5 文本嵌入

使用 Moonshot AI 进行文本嵌入计算：

```java
package io.github.partmeai.moonshotai.controller;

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

---

## 五、完整示例

### 5.1 示例项目结构

```
spring-ai-moonshotai/
├── src/
│   ├── main/
│   │   ├── java/io/github/partmeai/moonshotai/
│   │   │   ├── SpringAiMoonshotAiApplication.java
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
│   └── test/java/io/github/partmeai/moonshotai/
│       └── SpringAiMoonshotAiApplicationTests.java
└── pom.xml
```

### 5.2 Java 客户端示例

```java
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;

public class MoonshotClient {

    private static final String BASE_URL = "http://localhost:8080";
    private final RestTemplate restTemplate = new RestTemplate();

    public String chat(String message) {
        Map<String, Object> result = chatCompletion(Map.of("message", message));
        return (String) result.get("generation");
    }

    public Map<String, Object> chatCompletion(Map<String, Object> request) {
        String url = BASE_URL + "/v1/generate?message={message}";
        return restTemplate.getForObject(url, Map.class, request.get("message"));
    }

    public List<Float> embed(String text) {
        String url = BASE_URL + "/v1/embedding?message={text}";
        Map<String, Object> response = restTemplate.getForObject(url, Map.class, text);
        return ((List<?>) response.get("embeddings")).stream()
                .map(value -> ((Number) value).floatValue()).toList();
    }
}
```

---

## 六、测试方法

### 6.1 运行应用

1. 按前面的配置设置环境变量 `MOONSHOTAI_API_KEY`
2. 启动应用：

```bash
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-moonshotai -am package
java -jar spring-ai-moonshotai/target/spring-ai-moonshotai-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

3. 访问 API 端点：
    - `GET /v1/generate?message=你好` - 文本生成
    - `GET /v1/prompt?message=测试` - 提示模板使用
    - `POST /v1/chat/completions?message=讲个故事` - 流式对话
    - `GET /v1/embedding?message=需要嵌入的文本` - 文本嵌入

`/v1/generate` 返回 `generation`，`/v1/chat/completions` 接收 `message` 请求参数。想比较提示模板的效果，可以把同一句话交给
`/v1/prompt`。

```bash
curl -fsS -G 'http://localhost:8080/v1/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsS -G 'http://localhost:8080/v1/prompt' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsSN -H "Accept: text/event-stream" --data-urlencode "message=讲个故事" http://localhost:8080/v1/chat/completions
```

### 6.2 单元测试

项目中的 `SpringAiMoonshotAiApplicationTests` 只检查应用上下文能否加载。下面的测试会实际调用模型，需要配置可用的密钥和模型。

```java
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.ai.chat.model.ChatModel;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MoonshotAiIntegrationTest {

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

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [Moonshot AI 官方文档](https://platform.moonshot.cn/docs)
> 或 [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)。

---

## 七、最佳实践

1. **API Key 管理**：使用环境变量或配置中心管理敏感信息
2. **模型选择**：根据需求选择合适的模型，moonshot-v1-8k 适用于大多数场景
3. **错误处理**：合理处理 API 限流、超时等异常
4. **成本控制**：监控 API 使用量，设置使用限额
5. **性能优化**：对于批量处理，考虑使用异步调用

### 7.1 故障排除

| 问题       | 可能原因                   | 解决方案                                |
|------------|----------------------------|-----------------------------------------|
| 401 错误   | API Key 无效或过期         | 检查 API Key 是否正确，是否有足够的余额 |
| 429 错误   | 请求频率超限               | 降低请求频率，增加重试机制              |
| 超时错误   | 网络问题或服务不稳定       | 检查网络连接，增加超时时间配置          |
| 模型不可用 | 指定的模型不存在或不可访问 | 检查模型名称是否正确                    |

---

## 八、相关资源

- [Moonshot AI 官方文档](https://platform.moonshot.cn/docs)
- [本例的 Spring AI 依赖](../../../spring-ai-moonshotai/pom.xml)
- [示例项目源码](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-moonshotai)
- [Spring AI 参考文档](https://docs.spring.io/spring-ai/reference/index.html)

### 8.1 扩展阅读

- [Spring AI 与 OpenAI 集成](1、Spring%20AI%20增强扩展：集成%20OpenAI.md)
- [Spring AI 文本生成基础](../../2-Spring%20AI%20入门实践/1、Spring%20AI%20入门实践：文本生成（Chat%20Completion%20API）.md)
- [Spring AI 工具调用](../../2-Spring%20AI%20入门实践/4、Spring%20AI%20入门实践：工具调用（Tool%20Calling）.md)

### 8.2 许可证

- **Moonshot AI**：商业许可
- **Spring AI**：Apache 2.0
- **本项目**：Apache 2.0

### 8.3 致谢

- **感谢 Moonshot AI 团队** 提供优秀的中文大语言模型
- **感谢 Spring AI 团队** 提供 AI 能力集成框架
- **感谢开源社区** 提供丰富的技术资源

---

## 九、扩展场景

### 9.1 长文档 RAG 系统

- **业务场景**：长文档分析、合同审查、研究报告
- **性能指标**：支持 20 万字上下文，响应时间 1-5秒
- **技术方案**：Moonshot AI 长上下文 + 向量检索

### 9.2 智能客服系统

- **业务场景**：企业智能客服、知识问答
- **性能指标**：对话响应 < 1秒，准确率 90%+
- **技术方案**：Moonshot AI + 知识库
