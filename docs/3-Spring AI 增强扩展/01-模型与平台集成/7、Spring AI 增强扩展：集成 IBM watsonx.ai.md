# 7、Spring AI 增强扩展：集成 IBM watsonx.ai

> 基于 Spring AI 框架实现与 IBM Watsonx AI 的集成，提供企业级 AI 平台、多种大语言模型、文本生成、对话交互等功能，支持企业级
> AI 应用开发。

---

## 一、项目概述

本项目是 Spring AI 框架下集成 IBM Watsonx AI 的示例，展示了如何在 Java/Spring Boot 应用中使用 Watsonx 模型进行文本生成和对话。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-watsonxai

**本地路径**：[`spring-ai-watsonxai/`](../../../spring-ai-watsonxai/)

### 1.2 核心功能

- **文本生成**：通过 OpenAI 兼容接口调用 watsonx.ai 模型
- **提示模板**：将输入内容填入提示模板，生成回答
- **流式对话**：向 `/v1/chat/completions` 提交消息列表，逐段读取回复

---

## 二、技术栈

| 技术栈                         | 版本  | 说明                     |
|--------------------------------|-------|--------------------------|
| Java                           | 17+   | 编程语言                 |
| Spring Boot                    | 4.2.0 | 基础框架                 |
| Spring AI                      | 2.1.0 | AI 能力集成              |
| IBM Watsonx AI                 | -     | IBM 企业级 AI 平台       |
| spring-ai-starter-model-openai | -     | 通过兼容服务调用 Watsonx |

---

## 三、核心架构

### 3.1 核心功能

- ✅ 企业级平台：IBM Cloud 稳定可靠的服务
- ✅ 多模型支持：Granite 系列等多种模型
- ✅ 企业安全：企业级安全保障
- ✅ 可定制性：支持模型微调和定制
- ✅ 多语言支持：支持多种语言
- ✅ 工具集成：与企业工具链集成

## 四、实现步骤

### 4.1 IBM Cloud 账号配置

首先，您需要配置 IBM Cloud 账号并获取访问权限：

1. 访问 [IBM Cloud](https://cloud.ibm.com/)
2. 注册账号并登录
3. 创建 Watsonx AI 服务实例
4. 获取 API Key 和项目ID
5. 确保账号有足够的配额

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

### 4.3 配置 IBM Watsonx AI 连接

在 `application.properties` 文件中配置 Watsonx AI 相关设置：

```properties
spring.ai.openai.api-key=${WATSONXAI_API_KEY:}
spring.ai.openai.base-url=${WATSONXAI_BASE_URL:http://localhost:8000/v1}
spring.ai.openai.chat.options.model=${WATSONXAI_MODEL:default}
spring.ai.openai.embedding.options.model=${WATSONXAI_EMBED_MODEL:default}
```

项目用 OpenAI Starter 调用 watsonx.ai 的兼容服务。`WATSONXAI_BASE_URL`、`WATSONXAI_API_KEY` 和 `WATSONXAI_MODEL`
分别对应服务地址、访问密钥和模型名。IBM 项目 ID 和原生鉴权由兼容服务处理，模块不读取这些参数。这里只演示对话。

### 4.4 文本生成

使用 IBM Watsonx AI 进行文本生成：

```java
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
    public Map<String, Object> generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", chatModel.call(message));
    }
}
```

---

## 五、完整示例

### 5.1 Java 客户端示例

```java
import org.springframework.web.client.RestTemplate;
import java.util.Map;

public class WatsonxClient {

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
}
```

## 六、测试方法

### 6.1 运行应用

1. 按前面的配置设置环境变量 `WATSONXAI_API_KEY`，并填好兼容服务地址和模型名
2. 启动应用：

```bash
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-watsonxai -am package
java -jar spring-ai-watsonxai/target/spring-ai-watsonxai-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

3. 访问 API 端点：
    - `GET /v1/generate?message=Hello` - 文本生成

启动类沿用 `SpringAiZhipuAiApplication` 这个名字，模型由 watsonx.ai 兼容服务的配置决定。同步请求读取 `generation`，流式请求把
`message` 作为表单参数传给控制器。

```bash
curl -fsS -G 'http://localhost:8080/v1/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsSN -H "Accept: text/event-stream" --data-urlencode "message=讲个故事" http://localhost:8080/v1/chat/completions
```

### 6.2 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [IBM Watsonx 官方文档](https://www.ibm.com/products/watsonx-ai)
> 或 [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)。

---

## 七、相关资源

- [IBM Watsonx AI 官方文档](https://cloud.ibm.com/docs/watsonx)
- [Granite 模型介绍](https://www.ibm.com/products/watsonx-ai)
- [示例项目源码](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-watsonxai)
- [Spring AI 参考文档](https://docs.spring.io/spring-ai/reference/index.html)

### 7.1 扩展阅读

- [Spring AI 与 Stability AI 集成](../../2-Spring%20AI%20入门实践/10、Spring%20AI%20入门实践：基于%20Stability%20AI%20实现图片生成.md)
- [Spring AI 文本生成基础](../../2-Spring%20AI%20入门实践/1、Spring%20AI%20入门实践：文本生成（Chat%20Completion%20API）.md)

### 7.2 许可证

- **IBM Watsonx AI**：商业许可
- **Spring AI**：Apache 2.0
- **本项目**：Apache 2.0

### 7.3 致谢

- **感谢 IBM 团队** 提供企业级 AI 平台
- **感谢 Spring AI 团队** 提供统一的模型调用接口
- **感谢开源社区** 提供丰富的技术资源
