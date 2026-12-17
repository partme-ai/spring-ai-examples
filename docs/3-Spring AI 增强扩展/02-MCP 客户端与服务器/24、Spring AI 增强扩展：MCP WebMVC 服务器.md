# 24、Spring AI 增强扩展：MCP WebMVC 服务器

> 基于 Spring AI 框架实现 MCP（Model Context Protocol）WebMvc 服务器，使用传统的同步编程模型提供资源、提示词和工具。

---

## 一、项目概述

本项目是 Spring AI 框架下实现 MCP WebMvc 服务器的示例，展示了如何在 Java/Spring Boot 应用中使用传统的同步编程模型（WebMvc）构建
MCP 服务器，提供查询星期的工具，并与 Ollama 本地模型集成，构建完整的 AI 应用。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-mcp-webmvc-server

**本地路径**：[`spring-ai-ollama-mcp-webmvc-server/`](../../../spring-ai-ollama-mcp-webmvc-server/)

### 1.2 核心功能

- ✅ 同步编程：使用 WebMvc 实现同步编程
- ✅ MCP 服务器：通过 Streamable HTTP 提供 `weekday` 工具
- ✅ 资源管理（扩展示例）：提供可访问的数据资源
- ✅ 提示词服务（扩展示例）：提供预定义的提示词模板
- ✅ 工具提供：提供可调用的工具函数
- ✅ Ollama 集成：与 Ollama 本地模型集成
- ✅ 简单易用：适合熟悉传统同步编程的开发者
- ✅ 易于调试：同步代码更易于理解和调试

---

## 二、技术栈

| 技术栈                              | 版本  | 说明                        |
|-------------------------------------|-------|-----------------------------|
| Java                                | 17+   | 编程语言                    |
| Spring Boot                         | 4.2.0 | 基础框架                    |
| Spring AI                           | 2.1.0 | AI 能力集成                 |
| Spring WebMVC                       | -     | 传统 Web 框架               |
| Ollama                              | -     | 本地大语言模型              |
| spring-ai-starter-mcp-server-webmvc | -     | Spring AI MCP WebMvc 服务器 |

---

## 三、核心架构

### 3.1 MCP 服务器介绍

MCP（Model Context Protocol）服务器是 MCP 架构中的核心组件，负责提供资源、提示词和工具。它是连接 AI
模型和外部系统的桥梁，通过标准化的协议向客户端提供上下文信息。

### 3.2 MCP 服务器职责

MCP 服务器主要负责：

| 职责           | 说明                       |
|----------------|----------------------------|
| **资源管理**   | 提供可访问的数据资源       |
| **提示词服务** | 提供预定义的提示词模板     |
| **工具提供**   | 提供可调用的工具函数       |
| **上下文传递** | 向客户端传递模型上下文信息 |

### 3.3 核心特性

| 特性           | 说明                   |
|----------------|------------------------|
| **资源管理**   | 提供可访问的数据资源   |
| **提示词服务** | 提供预定义的提示词模板 |
| **工具提供**   | 提供可调用的工具函数   |
| **同步支持**   | 支持同步编程模型       |
| **易于部署**   | 易于部署和集成         |
| **标准化协议** | 遵循 MCP 标准化协议    |
| **灵活扩展**   | 灵活扩展资源和工具     |

---

### 3.4 项目结构

```
spring-ai-ollama-mcp-webmvc-server/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io/
│   │   │       └── github/
│   │   │           └── partmeai/
│   │   │               └── ollama/mcp/
│   │   │                   ├── McpApplication.java
│   │   │                   ├── CalendarTools.java
│   │   │                   ├── controller/
│   │   │                   │   ├── ChatController.java
│   │   │                   │   └── EmbeddingController.java
│   │   │                   └── router/RouterFunctionConfig.java
│   │   └── resources/
│   │       └── application.properties
```

#### 3.4.1 文件说明

- `pom.xml` - Maven 依赖配置
- `McpApplication.java` - Spring Boot 应用入口，创建 `ChatClient`
- [CalendarTools](../../../spring-ai-ollama-mcp-webmvc-server/src/main/java/io/github/partmeai/ollama/mcp/CalendarTools.java) -
  注册查询星期的 `weekday` 工具
- `ChatController.java`、`EmbeddingController.java` - 对话和向量接口
- `application.properties` - 应用配置文件

---

## 四、实现步骤

### 4.1 安装 Ollama

访问 Ollama 官网下载并安装：https://ollama.com/

### 4.2 拉取模型

只测试工具发现和 `weekday` 调用，可以跳过 Ollama 的安装和模型下载。要让模型自己选择工具，还需要支持工具调用的聊天模型，可用
`OLLAMA_CHAT_MODEL` 指定。

```bash
ollama pull qwen3:0.6b
# 需要测试向量接口时再拉取
ollama pull mxbai-embed-large
```

---

### 4.3 依赖配置

项目的 [pom.xml](../../../spring-ai-ollama-mcp-webmvc-server/pom.xml) 中已引入以下依赖，版本由父项目统一管理。

```xml
<dependencies>
    <!-- For Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
    </dependency>
    <!-- For Commons -->
    <dependency>
        <groupId>org.apache.commons</groupId>
        <artifactId>commons-lang3</artifactId>
    </dependency>
    <!-- For Caffeine -->
    <dependency>
        <groupId>com.github.ben-manes.caffeine</groupId>
        <artifactId>caffeine</artifactId>
    </dependency>
    <!-- For FastJson2 -->
    <dependency>
        <groupId>com.alibaba.fastjson2</groupId>
        <artifactId>fastjson2</artifactId>
    </dependency>
    <!-- For Log4j2 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-log4j2</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-client-chat</artifactId>
    </dependency>
    <!-- For MCP Server -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-mcp-server</artifactId>
        <version>${spring-ai.version}</version>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
        <version>${spring-ai.version}</version>
    </dependency>
    <!-- For Web Server -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
        <exclusions>
            <exclusion>
                <artifactId>spring-boot-starter-tomcat</artifactId>
                <groupId>org.springframework.boot</groupId>
            </exclusion>
        </exclusions>
    </dependency>
    <!-- For Embed Tomcat -->
    <!-- <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-tomcat</artifactId>
    </dependency> -->
    <!-- For Embed Jetty -->
    <!-- <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-jetty</artifactId>
    </dependency> -->
    <!-- For Embed Undertow -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-tomcat</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-devtools</artifactId>
        <scope>test</scope>
    </dependency>
    <!-- For Testcontainers : https://testcontainers.com/ -->
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>testcontainers-ollama</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>testcontainers-junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-ollama</artifactId>
    </dependency>
</dependencies>
```

### 4.4 配置文件

我们看一下项目的 [application.properties](../../../spring-ai-ollama-mcp-webmvc-server/src/main/resources/application.properties)。

```properties
spring.application.name=ollama-mcp-webmvc-server
server.port=8091

# Ollama 配置
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}
spring.ai.ollama.embedding.options.model=${OLLAMA_EMBED_MODEL:mxbai-embed-large}

# MCP 配置
spring.ai.mcp.server.name=example-webmvc
spring.ai.mcp.server.protocol=STREAMABLE
spring.ai.mcp.server.type=SYNC
spring.ai.mcp.server.streamable-http.mcp-endpoint=/mcp
```

### 4.5 MCP 服务器配置

服务端在 `http://localhost:8091/mcp` 接收 MCP 请求，端口跟随 `server.port`。Starter 负责创建服务端。我们只要在 Spring
管理的类里给方法加上 `@McpTool`，就可以把它提供给客户端使用。

项目中 [CalendarTools](../../../spring-ai-ollama-mcp-webmvc-server/src/main/java/io/github/partmeai/ollama/mcp/CalendarTools.java)
的代码如下。

```java
package io.github.partmeai.ollama.mcp;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class CalendarTools {
    @McpTool(name = "weekday", description = "Return the weekday of an ISO date, for example 2026-12-16")
    public String weekday(@McpToolParam(description = "Date in yyyy-MM-dd", required = true) String date) {
        return LocalDate.parse(date).getDayOfWeek().name();
    }
}
```

接下来我们自己写一个 `McpServerConfig`，用它给扩展示例里的资源指定 URI。示例中的类都放在 `io.github.partmeai.ollama.mcp`
包下。第 4.6～4.11 节的 REST 接口方便用 cURL 逐个测试，MCP 客户端仍然连接 `/mcp`。直接运行项目可以跳到第 6 节。

```java
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class McpServerConfig {
    public static final String DOCUMENTS = "demo://resources/documents";
    public static final String DATA = "demo://resources/data";
}
```

### 4.6 计算器请求 DTO

```java
public class CalculatorRequest {
    private String operation;
    private double a;
    private double b;

    public CalculatorRequest() {
    }

    public CalculatorRequest(String operation, double a, double b) {
        this.operation = operation;
        this.a = a;
        this.b = b;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public double getA() {
        return a;
    }

    public void setA(double a) {
        this.a = a;
    }

    public double getB() {
        return b;
    }

    public void setB(double b) {
        this.b = b;
    }
}
```

### 4.7 天气请求 DTO

```java
public class WeatherRequest {
    private String city;

    public WeatherRequest() {
    }

    public WeatherRequest(String city) {
        this.city = city;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
```

### 4.8 MCP 资源提供者

```java
import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class McpResourceProvider {

    public record Resource(String id, String name, String content) {}

    @McpResource(uri = McpServerConfig.DOCUMENTS, name = "documents")
    public String documents() {
        return "这是文档1的内容\n这是文档2的内容";
    }

    @McpResource(uri = McpServerConfig.DATA, name = "data", mimeType = "application/json")
    public String data() {
        return "{\"key\": \"value\"}";
    }

    @GetMapping("/mcp/resources/documents")
    public List<Resource> getDocuments() {
        return List.of(
                new Resource("doc1", "文档1", "这是文档1的内容"),
                new Resource("doc2", "文档2", "这是文档2的内容")
        );
    }

    @GetMapping("/mcp/resources/data")
    public List<Resource> getData() {
        return List.of(
                new Resource("data1", "数据1", "{\"key\": \"value\"}")
        );
    }
}
```

### 4.9 MCP 提示词提供者

```java
import org.springframework.ai.mcp.annotation.McpPrompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class McpPromptProvider {

    public record Prompt(String name, String text) {}

    @McpPrompt(name = "greeting")
    public String greeting() {
        return "你是一个友好的助手，请用温暖的语气问候用户。";
    }

    @McpPrompt(name = "code-review")
    public String codeReview() {
        return "你是一个代码审查专家，请仔细审查用户提供的代码并提出改进建议。";
    }

    @GetMapping("/mcp/prompts/greeting")
    public Prompt getGreetingPrompt() {
        return new Prompt(
                "greeting",
                "你是一个友好的助手，请用温暖的语气问候用户。"
        );
    }

    @GetMapping("/mcp/prompts/code-review")
    public Prompt getCodeReviewPrompt() {
        return new Prompt(
                "code-review",
                "你是一个代码审查专家，请仔细审查用户提供的代码并提出改进建议。"
        );
    }
}
```

### 4.10 MCP 工具提供者

```java
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class McpToolProvider {

    public record ToolResult(String content) {}

    @McpTool(name = "calculator", description = "支持 add、subtract、multiply、divide")
    public String calculate(String operation, double a, double b) {
        return compute(new CalculatorRequest(operation, a, b)).content();
    }

    @McpTool(name = "weather", description = "返回示例天气")
    public String weather(String city) {
        return "晴天，温度25°C";
    }

    private ToolResult compute(CalculatorRequest request) {
        double result = switch (request.getOperation()) {
            case "add" -> request.getA() + request.getB();
            case "subtract" -> request.getA() - request.getB();
            case "multiply" -> request.getA() * request.getB();
            case "divide" -> request.getA() / request.getB();
            default -> throw new IllegalArgumentException("Unknown operation");
        };
        return new ToolResult(String.valueOf(result));
    }

    @PostMapping("/mcp/tools/calculator")
    public ToolResult calculator(@RequestBody CalculatorRequest request) {
        return compute(request);
    }

    @PostMapping("/mcp/tools/weather")
    public ToolResult getWeather(@RequestBody WeatherRequest request) {
        String weather = weather(request.getCity());
        return new ToolResult(weather);
    }
}
```

### 4.11 MCP Ollama 控制器

```java
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class McpOllamaController {

    private final ChatModel chatModel;
    private final McpResourceProvider resources;

    public McpOllamaController(ChatModel chatModel, McpResourceProvider resources) {
        this.chatModel = chatModel;
        this.resources = resources;
    }

    @GetMapping("/mcp/context/enhanced")
    public String getEnhancedContext() {
        String prompt = "请根据以下文档概括内容：\n" + resources.documents();
        return chatModel.call(prompt);
    }
}
```

---

## 五、完整示例

### 5.1 API 接口说明

#### 5.1.1 接口列表

项目自带的 `weekday` 通过 MCP 的 `tools/call` 调用。下表和第 5.2～5.3 节使用上面手写的 REST 接口。

| 方法   | 路径                       | 说明               |
|--------|----------------------------|--------------------|
| `GET`  | `/mcp/resources/documents` | 获取文档资源       |
| `GET`  | `/mcp/resources/data`      | 获取数据资源       |
| `GET`  | `/mcp/prompts/greeting`    | 获取问候提示词     |
| `GET`  | `/mcp/prompts/code-review` | 获取代码审查提示词 |
| `POST` | `/mcp/tools/calculator`    | 调用计算器工具     |
| `POST` | `/mcp/tools/weather`       | 调用天气工具       |
| `GET`  | `/mcp/context/enhanced`    | 获取增强上下文     |

#### 5.1.2 请求/响应示例

##### 获取文档资源

**请求：**

```
GET /mcp/resources/documents
```

**响应：**

```
Content-Type: application/json

[
  {"id": "doc1", "name": "文档1", "content": "这是文档1的内容"},
  {"id": "doc2", "name": "文档2", "content": "这是文档2的内容"}
]
```

##### 调用计算器工具

**请求：**

```
POST /mcp/tools/calculator
Content-Type: application/json

{
  "operation": "add",
  "a": 1,
  "b": 2
}
```

**响应：**

```
Content-Type: application/json

{
  "content": "3.0"
}
```

---

### 5.2 cURL 调用

#### 5.2.1 获取文档资源

```bash
curl "http://localhost:8091/mcp/resources/documents"
```

#### 5.2.2 调用计算器工具

```bash
curl -X POST "http://localhost:8091/mcp/tools/calculator" \
  -H "Content-Type: application/json" \
  -d '{
    "operation": "add",
    "a": 1,
    "b": 2
  }'
```

#### 5.2.3 获取增强上下文

```bash
curl "http://localhost:8091/mcp/context/enhanced"
```

### 5.3 WebMvc 客户端

这里的 `baseUrl` 传入 `http://localhost:8091/mcp`，资源名用 `documents` 或 `data`。

```java
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.util.Map;

public class McpServerClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public McpServerClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplate();
    }

    public java.util.List<?> listResources() {
        return getResource("documents");
    }

    public java.util.List<?> getResource(String uri) {
        return restTemplate.getForObject(baseUrl + "/resources/{uri}", java.util.List.class, uri);
    }

    public Map<String, Object> callTool(String name, Map<String, Object> arguments) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(arguments, headers);
        return restTemplate.postForObject(baseUrl + "/tools/{name}", request, Map.class, name);
    }
}
```

---

## 六、测试方法

### 6.1 编译

```bash
# 在仓库根目录打包
mvn -pl spring-ai-ollama-mcp-webmvc-server -am package
```

### 6.2 运行

```bash
java -jar spring-ai-ollama-mcp-webmvc-server/target/spring-ai-ollama-mcp-webmvc-server-1.0.0-SNAPSHOT.jar
```

MCP 服务器将在 `http://localhost:8091/mcp` 启动。再按第 25 篇启动 `spring-ai-ollama-mcp-webmvc-client`，另开终端访问客户端。

```bash
curl -fsS http://localhost:8101/examples/mcp/tools
curl -fsS "http://localhost:8101/examples/mcp/weekday?date=2026-12-16"
```

工具名可能带有前缀，只要列表中有以 `weekday` 结尾的工具，第二个请求能返回 `WEDNESDAY`，就说明这次远程调用成功了。

---

### 6.3 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [MCP 官方文档](https://modelcontextprotocol.io/)
> 或 [Spring AI MCP 文档](https://docs.spring.io/spring-ai/reference/api/mcp.html)。

---

## 七、最佳实践

### 7.1 常见问题

#### Q1: 如何组织和分类 MCP 资源？

需要合理组织和分类资源，例如按主题、类型等进行分类，确保资源的清晰性和可访问性。

#### Q2: 如何在 WebMvc 和 WebFlux 之间选择？

如果您熟悉传统的同步编程模型，WebMvc 更容易理解和调试。如果需要处理高并发场景，WebFlux 更合适。可以根据团队的经验和具体需求进行选择。

#### Q3: 如何实现安全认证？

需要实现适当的认证和授权机制，确保 MCP 服务器的安全性，防止未授权访问。

---

## 八、相关资源

- **MCP 官方文档**：https://modelcontextprotocol.io/
- **Spring AI MCP 文档**：https://docs.spring.io/spring-ai/reference/api/mcp.html
- **Spring WebMVC 文档**：https://docs.spring.io/spring-framework/reference/web/webmvc.html
- **Spring AI GitHub**：https://github.com/spring-projects/spring-ai
- **示例项目源码**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-mcp-webmvc-server

---

### 8.1 许可证

- **MCP**：MIT 许可证
- **Spring AI**：Apache 2.0
- **Ollama**：MIT
- **本项目**：Apache 2.0

MCP 采用 MIT 开源许可证。

---

### 8.2 致谢

- **感谢 MCP 社区** 提供标准化的上下文传递协议
- **感谢 Spring AI 团队** 提供 AI 能力集成框架
- **感谢 Ollama 团队** 提供本地大语言模型
- **感谢开源社区** 提供丰富的技术资源

---

## 九、扩展场景

下面两种场景中的数字是示例，不是本项目的测试结果。

### 9.1 企业 API 网关

某大型企业使用本方案构建企业 API 网关：

- **功能**：统一管理和提供企业内部 API
- **效果**：API 调用成功率 99.8%，平均响应时间 < 100ms
- **集成**：集成 100+ 企业服务
- **安全**：实现统一的认证和授权

### 9.2 智能客服工具平台

某客服公司使用本方案实现智能客服工具平台：

- **功能**：提供客服工具和知识库资源
- **效果**：客服效率提升 50%，客户满意度提升 40%
- **工具**：提供 20+ 客服工具
- **覆盖**：服务覆盖 500+ 企业客户
