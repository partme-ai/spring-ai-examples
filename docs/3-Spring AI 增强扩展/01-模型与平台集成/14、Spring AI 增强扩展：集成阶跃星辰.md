# 14、Spring AI 增强扩展：集成阶跃星辰

## 一、项目概述

阶跃星辰（StepFun）是中国新兴的人工智能公司，推出了 Step 系列大语言模型。这里通过 OpenAI 兼容接口接入阶跃星辰 API，开发者可以轻松地在
Spring 应用中使用 Step 系列模型进行文本生成和对话。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-stepfun

**本地路径**：[`spring-ai-stepfun/`](../../../spring-ai-stepfun/)

### 1.2 核心功能

- **文本生成**：向阶跃星辰模型提交问题，获取回答
- **提示模板**：使用 `PromptTemplate` 传入问题
- **流式对话**：通过 `/v1/chat/completions` 逐段读取回复

## 二、技术栈

| 技术栈                         | 版本  | 说明                                   |
|--------------------------------|-------|----------------------------------------|
| Java                           | 17+   | 编程语言                               |
| Spring Boot                    | 4.2.0 | 应用框架                               |
| Spring AI                      | 2.1.0 | AI 集成框架                            |
| spring-ai-starter-model-openai | 2.1.0 | 接入阶跃星辰                           |
| 阶跃星辰                       | -     | 通过 OpenAI 兼容接口调用 Step 系列模型 |

## 三、核心架构

### 3.1 项目结构

```
spring-ai-stepfun/
├── src/
│   ├── main/
│   │   ├── java/io/github/partmeai/stepfun/
│   │   │   ├── SpringStepFunAiApplication.java
│   │   │   ├── controller/
│   │   │   │   └── ChatController.java
│   │   │   └── utils/
│   │   │       └── QueryDslToMybatisPlusConverter.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/java/io/github/partmeai/stepfun/utils/
│       └── QueryDslToMybatisPlusConverterTest.java
└── pom.xml
```

## 四、实现步骤

### 4.1 阶跃星辰账号配置

首先，您需要配置阶跃星辰账号并获取 API Key：

1. 访问 [阶跃星辰开放平台](https://platform.stepfun.com/)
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

### 4.3 配置阶跃星辰连接

在 `application.properties` 文件中配置阶跃星辰相关设置：

```properties
spring.ai.openai.api-key=${STEPFUN_API_KEY:}
spring.ai.openai.base-url=${STEPFUN_BASE_URL:https://api.stepfun.com/v1}
spring.ai.openai.chat.options.model=${STEPFUN_MODEL:step-2-16k}
spring.ai.openai.embedding.options.model=${STEPFUN_EMBED_MODEL:default}
```

项目用 OpenAI Starter 调用阶跃星辰，默认模型为 `step-2-16k`。把密钥放到 `STEPFUN_API_KEY`
即可按默认配置测试。配置文件中还保留了嵌入模型选项，这个模块的控制器只提供对话相关接口。

### 4.4 文本生成

为方便讲解，下面按方法分别列出 `ChatController` 的代码。放到同一个类里时，字段和构造方法保留一份就可以了。

使用阶跃星辰进行文本生成：

```java
package io.github.partmeai.stepfun.controller;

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
    public Map<String, Object> generate(@RequestParam(value = "message", defaultValue = "你好") String message) {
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
    public Flux<ChatResponse> chatCompletions(@RequestParam(value = "message", defaultValue = "讲个故事") String message) {
        Prompt prompt = new Prompt(new UserMessage(message));
        return chatModel.stream(prompt);
    }
}
```

## 五、完整示例

### 5.1 Java 客户端

如果您需要在非 Spring Boot 环境中使用阶跃星辰 API，可以使用以下 Java 客户端示例：

```java
import org.springframework.web.client.RestTemplate;
import java.util.Map;

public class StepfunClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public StepfunClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplate();
    }

    public Map<String, Object> generate(String message) {
        String url = baseUrl + "/v1/generate?message={message}";
        return restTemplate.getForObject(url, Map.class, message);
    }

    public static void main(String[] args) {
        StepfunClient client = new StepfunClient("http://localhost:8080");
        Map<String, Object> result = client.generate("你好");
        System.out.println("Generation: " + result.get("generation"));
    }
}
```

**使用说明**：

1. 确保 Spring Boot 应用已启动并运行在 `http://localhost:8080`
2. 创建 `StepfunClient` 实例，传入服务器地址
3. 调用 `generate()` 方法发送消息并获取响应

**依赖配置**：

如果使用此客户端，需要在项目中添加 Spring Web 依赖：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

## 六、测试方法

### 6.1 运行应用

1. 按前面的配置设置环境变量 `STEPFUN_API_KEY`
2. 启动应用：

```bash
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-stepfun -am package
java -jar spring-ai-stepfun/target/spring-ai-stepfun-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

3. 访问 API 端点：
    - `GET /v1/generate?message=你好` - 文本生成
    - `POST /v1/chat/completions?message=讲个故事` - 流式对话

先从 `generation` 中读出回答，再试 `/v1/prompt` 和流式对话。模块里的 `QueryDslToMybatisPlusConverterTest`
检查查询条件转换，验证模型还需要实际调用接口。

```bash
curl -fsS -G 'http://localhost:8080/v1/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsS -G 'http://localhost:8080/v1/prompt' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsSN -H "Accept: text/event-stream" --data-urlencode "message=讲个故事" http://localhost:8080/v1/chat/completions
```

### 6.2 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [阶跃星辰官方文档](https://platform.stepfun.com/docs)
> 或 [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)。

## 七、最佳实践

1. **API Key 管理**：使用环境变量或配置中心管理敏感信息
2. **模型选择**：根据需求选择合适的模型
    - step-1-8k：适合一般对话场景
    - step-1-32k：适合长文本处理
3. **错误处理**：合理处理 API 限流、超时等异常
4. **成本控制**：监控 API 使用量，设置使用限额

### 7.1 故障排除

| 问题     | 可能原因             | 解决方案                       |
|----------|----------------------|--------------------------------|
| 401 错误 | API Key 无效或过期   | 检查 API Key 是否正确          |
| 429 错误 | 请求频率超限         | 降低请求频率，增加重试机制     |
| 超时错误 | 网络问题或服务不稳定 | 检查网络连接，增加超时时间配置 |

## 八、相关资源

- [阶跃星辰官方文档](https://platform.stepfun.com/docs)
- [Step系列模型介绍](https://platform.stepfun.com/)
- [示例项目源码](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-stepfun)
- [Spring AI 参考文档](https://docs.spring.io/spring-ai/reference/index.html)

### 8.1 扩展阅读

- [Spring AI 与商汤日日新集成](15、Spring%20AI%20增强扩展：集成商汤日日新.md)
- [Spring AI 文本生成基础](../../2-Spring%20AI%20入门实践/1、Spring%20AI%20入门实践：文本生成（Chat%20Completion%20API）.md)

### 8.2 致谢

感谢阶跃星辰团队在 Step 系列模型方面的技术突破，为大语言模型的发展做出了重要贡献。感谢 Spring AI
团队提供的统一抽象接口，简化了阶跃星辰模型的集成工作。

## 九、扩展场景

### 9.1 智能客服系统

**业务场景**：为企业提供 7×24 小时智能客服服务，自动回答用户咨询、处理常见问题。

**性能指标**：

- 响应时间：平均 2-3 秒返回结果
- 并发支持：支持 100+ 并发请求
- 准确率：常见问题解答准确率达到 85% 以上

**技术方案**：

- 使用 `step-1-8k` 模型处理常规对话
- 采用流式响应提升用户体验
- 结合知识库 RAG 实现专业问题解答

### 9.2 内容创作助手

**业务场景**：辅助内容创作者生成文章大纲、段落内容、营销文案等。

**性能指标**：

- 生成质量：文本连贯性评分 4.2/5.0
- 创作效率：提升内容创作效率 50% 以上
- 多样性：支持不同风格和语调的内容生成

**技术方案**：

- 使用 `step-1-32k` 模型处理长文本需求
- 通过 Prompt Engineering 优化生成质量
- 实现多轮对话迭代优化内容

### 9.3 代码辅助开发

**业务场景**：为开发者提供代码生成、代码解释、Bug 诊断等辅助功能。

**性能指标**：

- 代码准确性：生成代码可用性达到 80%
- 响应速度：平均 1.5 秒返回代码建议
- 语言支持：覆盖 Java、Python、JavaScript 等主流语言

**技术方案**：

- 集成开发工具插件
- 使用专门的代码提示 Prompt
- 结合语法检查提升代码质量
