# 6、Spring AI 增强扩展：集成 Mistral AI

> 基于 Spring AI 框架实现与 Mistral AI 的集成，提供强大的开源大语言模型、文本生成、对话交互、嵌入计算等功能，支持高效推理和开源部署。

---

## 一、项目概述

本项目是 Spring AI 框架下集成 Mistral AI 的示例，展示了如何在 Java/Spring Boot 应用中使用 Mistral 系列模型进行文本生成和对话。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-mistralai

**本地路径**：[`spring-ai-mistralai/`](../../../spring-ai-mistralai/)

### 1.2 核心功能

- **文本生成**：通过 `/ai/generate` 调用 Mistral 模型
- **流式响应**：通过 `/ai/generateStream` 逐段获取回答
- **文本嵌入**：调用嵌入模型，将文本转换为向量

---

## 二、技术栈

| 技术栈                             | 版本  | 说明                   |
|------------------------------------|-------|------------------------|
| Java                               | 17+   | 编程语言               |
| Spring Boot                        | 4.2.0 | 基础框架               |
| Spring AI                          | 2.1.0 | AI 能力集成            |
| Mistral AI                         | -     | 开源大语言模型         |
| spring-ai-starter-model-mistral-ai | -     | Spring AI Mistral 集成 |

---

## 三、核心架构

### 3.1 核心功能

- ✅ 开源模型：Mistral、Mixtral 等强大的开源模型
- ✅ 高效推理：优化的推理性能
- ✅ 多语言支持：支持多种语言
- ✅ 工具调用：原生支持函数调用
- ✅ 嵌入模型：提供文本嵌入能力
- ✅ 商业许可：灵活的开源和商业许可

---

## 四、实现步骤

### 4.1 Mistral AI 账号配置

首先，您需要配置 Mistral AI 账号并获取 API Key：

1. 访问 [Mistral AI 平台](https://mistral.ai/)
2. 注册账号并登录
3. 创建 API Key
4. 确保账号有足够的余额或使用额度

### 4.2 添加依赖

下面列出 `pom.xml` 中与本例有关的依赖。项目由父工程管理 Spring Boot 4.2.0 和 Spring AI 2.1.0，单独建项目时再引入下面的
Spring AI BOM。

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-mistral-ai</artifactId>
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

### 4.3 配置 Mistral AI 连接

在 `application.properties` 文件中配置 Mistral AI 相关设置：

```properties
spring.ai.mistralai.api-key=${MISTRALAI_API_KEY:}
spring.ai.mistralai.chat.options.model=${MISTRALAI_MODEL:mistral-small-latest}
```

将密钥放在 `MISTRALAI_API_KEY` 中，默认先用 `mistral-small-latest`。想比较大模型的回答，可把 `MISTRALAI_MODEL` 改为账号可用的
`mistral-large-latest`。

### 4.4 文本生成

使用 Mistral AI 进行文本生成：

```java
package io.github.partmeai.ollama.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.ai.mistralai.MistralAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ChatController {

    private final MistralAiChatModel chatModel;

    @Autowired
    public ChatController(MistralAiChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * 文本生成
     * @param message
     * @return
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

---

## 五、完整示例

### 5.1 Java 客户端示例

```java
import org.springframework.web.client.RestTemplate;
import java.util.Map;

public class MistralClient {

    private static final String BASE_URL = "http://localhost:8080";
    private final RestTemplate restTemplate = new RestTemplate();

    public String chat(String message) {
        Map<String, Object> result = chatCompletion(Map.of("message", message));
        if (!Boolean.TRUE.equals(result.get("success"))) {
            throw new IllegalStateException(String.valueOf(result.get("error")));
        }
        return (String) result.get("generation");
    }

    public Map<String, Object> chatCompletion(Map<String, Object> request) {
        String url = BASE_URL + "/ai/generate?message={message}";
        return restTemplate.getForObject(url, Map.class, request.get("message"));
    }
}
```

## 六、测试方法

### 6.1 运行应用

1. 按前面的配置设置环境变量 `MISTRALAI_API_KEY`
2. 启动应用：

```bash
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-mistralai -am package
java -jar spring-ai-mistralai/target/spring-ai-mistralai-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

3. 访问 API 端点：
    - `GET /ai/generate?message=Hello` - 文本生成

`SpringAiOllamaApplication` 是这个模块现有的启动类，实际注入的是 Mistral 的模型。先看 `success` 和 `generation`
，再比较流式输出和嵌入结果。

```bash
curl -fsS -G 'http://localhost:8080/ai/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsSN -H "Accept: text/event-stream" -G 'http://localhost:8080/ai/generateStream' --data-urlencode 'message=讲个故事'
curl -fsS -G 'http://localhost:8080/v1/embedding' --data-urlencode 'message=春天来了'
```

### 6.2 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [Mistral AI 官方文档](https://docs.mistral.ai/)
> 或 [Spring AI 官方文档](https://docs.spring.io/spring-ai/reference/)。

---

## 七、相关资源

- [Mistral AI 官方文档](https://docs.mistral.ai/)
- [示例项目源码](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-mistralai)
- [Spring AI 参考文档](https://docs.spring.io/spring-ai/reference/index.html)

### 7.1 扩展阅读

- [Spring AI 与 MiniMax 集成](13、Spring%20AI%20增强扩展：集成%20MiniMax.md)
- [Spring AI 文本生成基础](../../2-Spring%20AI%20入门实践/1、Spring%20AI%20入门实践：文本生成（Chat%20Completion%20API）.md)

### 7.2 许可证

- **Mistral AI**：Apache 2.0 / 商业许可
- **Spring AI**：Apache 2.0
- **本项目**：Apache 2.0

### 7.3 致谢

- **感谢 Mistral AI 团队** 提供强大的开源大语言模型
- **感谢 Spring AI 团队** 提供 Mistral AI 集成框架
- **感谢开源社区** 提供丰富的技术资源
