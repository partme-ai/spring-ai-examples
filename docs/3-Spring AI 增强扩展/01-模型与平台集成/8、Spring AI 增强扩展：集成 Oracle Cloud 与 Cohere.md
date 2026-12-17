# 8、Spring AI 增强扩展：集成 Oracle Cloud 与 Cohere

> 基于 Spring AI 框架实现与 Oracle Cloud Infrastructure (OCI) Generative AI + Cohere 的集成，提供企业级 AI
> 服务、文本生成、嵌入计算等功能，支持 Oracle 云生态集成。

---

## 一、项目概述

本项目是 Spring AI 框架下集成 Oracle Cloud + Cohere 的示例，展示了如何在 Java/Spring Boot 应用中使用 OCI Gen AI 结合
Cohere 模型。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-oci-genai-cohere

**本地路径**：[`spring-ai-oci-genai-cohere/`](../../../spring-ai-oci-genai-cohere/)

### 1.2 核心功能

- **文本生成**：通过兼容接口调用 Cohere 模型
- **流式响应**：通过 `/ai/generateStream` 逐段获取回答
- **文本嵌入**：通过 `/v1/embedding` 生成文本向量

---

## 二、技术栈

| 技术栈                         | 版本  | 说明                 |
|--------------------------------|-------|----------------------|
| Java                           | 17+   | 编程语言             |
| Spring Boot                    | 4.2.0 | 基础框架             |
| Spring AI                      | 2.1.0 | AI 能力集成          |
| Oracle Cloud                   | -     | OCI 云平台           |
| Cohere                         | -     | Cohere 大语言模型    |
| spring-ai-starter-model-openai | -     | 通过兼容服务调用 OCI |

---

## 三、核心架构

### 3.1 核心功能

- ✅ 企业级服务：Oracle Cloud 企业级服务
- ✅ Cohere 模型：Command、Embed 等模型
- ✅ 云原生集成：与 OCI 生态深度集成
- ✅ 高可用性：支持高可用部署
- ✅ 安全保障：企业级安全保障
- ✅ 灵活部署：支持多种部署方式

## 四、实现步骤

### 4.1 Oracle Cloud 账号配置

首先，您需要配置 Oracle Cloud 账号并获取访问权限：

1. 访问 [Oracle Cloud](https://cloud.oracle.com/)
2. 注册账号并登录
3. 启用 Generative AI 服务
4. 配置 API 密钥和租户ID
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

### 4.3 配置 OCI Gen AI 连接

在 `application.properties` 文件中配置 OCI Gen AI 相关设置：

```properties
spring.ai.openai.api-key=${OCI_GENAI_COHERE_API_KEY:}
spring.ai.openai.base-url=${OCI_GENAI_COHERE_BASE_URL:http://localhost:8000/v1}
spring.ai.openai.chat.options.model=${OCI_GENAI_COHERE_MODEL:default}
spring.ai.openai.embedding.options.model=${OCI_GENAI_COHERE_EMBED_MODEL:default}
```

这里使用 OpenAI 兼容接口。租户、指纹及私钥等原生 OCI 鉴权信息由兼容服务管理。设置 `OCI_GENAI_COHERE_BASE_URL`、
`OCI_GENAI_COHERE_API_KEY`、`OCI_GENAI_COHERE_MODEL`，嵌入实验还要指定 `OCI_GENAI_COHERE_EMBED_MODEL`。本机地址和 `default`
需要按实际服务替换。

### 4.4 文本生成

使用 OCI Gen AI + Cohere 进行文本生成：

```java
package io.github.partmeai.ocigenai.controller;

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

---

## 五、完整示例

### 5.1 Java 客户端示例

```java
import org.springframework.web.client.RestTemplate;
import java.util.Map;

public class OCIGenAIClient {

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

1. 按前面的配置设置环境变量 `OCI_GENAI_COHERE_API_KEY`，并填好兼容服务地址和模型名
2. 启动应用：

```bash
# 在仓库根目录执行
mvn -B -ntp -pl spring-ai-oci-genai-cohere -am package
java -jar spring-ai-oci-genai-cohere/target/spring-ai-oci-genai-cohere-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

3. 访问 API 端点：
    - `GET /ai/generate?message=Hello` - 文本生成

启动类名为 `SpringAiVertexAiApplication`。先检查 `success` 和 `generation`，再看 `embeddings` 是否返回向量。项目还提供
`POST /sql`，请求体的字段是 `question`。

```bash
curl -fsS -G 'http://localhost:8080/ai/generate' --data-urlencode 'message=你好，请用一句话介绍自己'
curl -fsS -G 'http://localhost:8080/v1/embedding' --data-urlencode 'message=春天来了'
```

### 6.2 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [Oracle Cloud 官方文档](https://www.oracle.com/cloud/)
> 或 [Cohere 官方文档](https://docs.cohere.com/)。

---

## 七、相关资源

- [Oracle Cloud Generative AI 文档](https://docs.oracle.com/en-us/iaas/Content/generative-ai/home.htm)
- [Cohere 模型介绍](https://cohere.com/)
- [示例项目源码](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-oci-genai-cohere)
- [Spring AI 参考文档](https://docs.spring.io/spring-ai/reference/index.html)

### 7.1 扩展阅读

- [Spring AI 与 IBM Watsonx AI 集成](7、Spring%20AI%20增强扩展：集成%20IBM%20watsonx.ai.md)
- [Spring AI 文本生成基础](../../2-Spring%20AI%20入门实践/1、Spring%20AI%20入门实践：文本生成（Chat%20Completion%20API）.md)

### 7.2 许可证

- **Oracle Cloud**：商业许可
- **Cohere**：商业许可
- **Spring AI**：Apache 2.0
- **本项目**：Apache 2.0

### 7.3 致谢

- **感谢 Oracle 团队** 提供企业级云服务平台
- **感谢 Cohere 团队** 提供强大的大语言模型
- **感谢 Spring AI 团队** 提供统一的模型调用接口
- **感谢开源社区** 提供丰富的技术资源
