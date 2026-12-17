# 27、Spring AI 增强扩展：MCP WebFlux 客户端

> 基于 Spring AI 框架实现 MCP（Model Context Protocol）WebFlux 客户端，使用响应式编程模型连接 MCP 服务器，获取和使用上下文信息。

---

## 一、项目概述

本项目是 Spring AI 框架下实现 MCP WebFlux 客户端的示例，展示了如何在 Java/Spring Boot 应用中使用响应式编程模型（WebFlux）连接
MCP 服务器，发现和调用工具，并与 Ollama 本地模型集成，构建完整的 AI 应用。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-mcp-webflux-client

**本地路径**：[`spring-ai-ollama-mcp-webflux-client/`](../../../spring-ai-ollama-mcp-webflux-client/)

### 1.2 核心功能

- ✅ 响应式编程：使用 WebFlux 实现响应式编程
- ✅ MCP 客户端：连接 MCP 服务器获取上下文
- ✅ 资源访问（扩展示例）：从 MCP 服务器获取资源
- ✅ 工具调用：调用 MCP 服务器提供的工具
- ✅ Ollama 集成：与 Ollama 本地模型集成
- ✅ 异步处理：WebFlux 接收请求，MCP 同步调用放在 `boundedElastic` 上执行
- ✅ 错误处理：未发现所需工具时返回 HTTP 503

---

## 二、技术栈

| 技术栈                               | 版本  | 说明                         |
|--------------------------------------|-------|------------------------------|
| Java                                 | 17+   | 编程语言                     |
| Spring Boot                          | 4.2.0 | 基础框架                     |
| Spring AI                            | 2.1.0 | AI 能力集成                  |
| Spring WebFlux                       | -     | 响应式 Web 框架              |
| Ollama                               | -     | 本地大语言模型               |
| spring-ai-starter-mcp-client-webflux | -     | Spring AI MCP WebFlux 客户端 |

---

## 三、核心架构

### 3.1 MCP 介绍

MCP（Model Context Protocol）是一个开放协议，标准化了应用程序向 LLM 提供上下文的方式。可以将 MCP 想象为 AI 应用的 USB-C
端口——提供一种标准化的方式将 AI 模型连接到不同的数据源和工具。

### 3.2 MCP 架构

MCP 遵循客户端-服务器架构：

| 组件                     | 说明                                                        |
|--------------------------|-------------------------------------------------------------|
| **MCP Client（客户端）** | 应用程序（如 Claude Desktop、IDE 或 AI 工具），连接到服务器 |
| **MCP Server（服务器）** | 提供资源、提示词和工具的服务程序                            |
| **MCP Host（宿主）**     | 运行 MCP 客户端的应用程序环境                               |

### 3.3 核心特性

| 特性           | 说明                       |
|----------------|----------------------------|
| **标准化协议** | 标准化的上下文传递方式     |
| **资源管理**   | 提供可访问的数据资源       |
| **提示词服务** | 提供预定义的提示词模板     |
| **工具提供**   | 提供可调用的工具函数       |
| **上下文传递** | 向客户端传递模型上下文信息 |
| **响应式支持** | 支持响应式编程模型         |
| **易于集成**   | 易于集成到现有应用         |

---

### 3.4 项目结构

```
spring-ai-ollama-mcp-webflux-client/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io/
│   │   │       └── github/
│   │   │           └── partmeai/
│   │   │               └── ollama/mcp/
│   │   │                   ├── McpApplication.java
│   │   │                   ├── RemoteToolController.java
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
- [RemoteToolController](../../../spring-ai-ollama-mcp-webflux-client/src/main/java/io/github/partmeai/ollama/mcp/RemoteToolController.java) -
  提供工具列表、直接调用和模型问答三个接口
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

### 4.3 启动 MCP 服务器

先按第 26 篇启动 `spring-ai-ollama-mcp-webflux-server`，默认地址为
`http://localhost:8092/mcp`。如果服务端在其他机器上，`MCP_SERVER_URL` 只填服务根地址，`/mcp` 由 `endpoint` 单独配置。

---

### 4.4 依赖配置

项目的 [pom.xml](../../../spring-ai-ollama-mcp-webflux-client/pom.xml) 中已引入以下依赖，版本由父项目统一管理。

```xml
<dependencies>
    <!-- For Spring AI Common -->
    <dependency>
        <groupId>com.github.partmeai</groupId>
        <artifactId>spring-ai-common</artifactId>
       <version>${revision}</version>
    </dependency>
    <!-- For Chat Completion & Embedding -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-ollama</artifactId>
        <exclusions>
            <exclusion>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-starter-logging</artifactId>
            </exclusion>
        </exclusions>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-autoconfigure-retry</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webflux</artifactId>
    </dependency>
    <!-- For MCP Client -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-mcp-client-webflux</artifactId>
        <version>${spring-ai.version}</version>
    </dependency>
    <!-- For Chat Memory -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-chat-memory</artifactId>
    </dependency>
    <!-- For Log4j2 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-log4j2</artifactId>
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
</dependencies>
```

### 4.5 配置文件

我们看一下项目的 [application.properties](../../../spring-ai-ollama-mcp-webflux-client/src/main/resources/application.properties)。

```properties
spring.application.name=ollama-mcp-webflux-client
server.port=8102

# Ollama 配置
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}
spring.ai.ollama.embedding.options.model=${OLLAMA_EMBED_MODEL:mxbai-embed-large}

# MCP 配置
spring.ai.mcp.client.name=example-webflux
spring.ai.mcp.client.type=SYNC
spring.ai.mcp.client.streamable-http.connections.demo.url=${MCP_SERVER_URL:http://localhost:8092}
spring.ai.mcp.client.streamable-http.connections.demo.endpoint=/mcp
```

### 4.6 MCP 客户端配置

项目中，[RemoteToolController](../../../spring-ai-ollama-mcp-webflux-client/src/main/java/io/github/partmeai/ollama/mcp/RemoteToolController.java)
通过 `ToolCallbackProvider` 取得远程工具，`weekday` 直接执行回调，`ask` 通过 `toolCallbacks(tools)` 把选择工具的工作交给模型。WebFlux
返回 `Mono`，MCP 客户端仍为 `SYNC`，同步操作都放在 `Schedulers.boundedElastic()` 上执行。

下面我们再写一个 `McpClientConfig`，从 Starter 配置好的客户端列表中取出连接 `demo` 的客户端。这里只配置了一个连接。下面各个类放在
`io.github.partmeai.ollama.mcp` 包下。第 4.7～4.10 节配合上一篇手写的资源和计算器使用，直接运行项目可以跳到第 6 节。

```java
import io.modelcontextprotocol.client.McpSyncClient;
import java.util.List;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class McpClientConfig {

    private final List<McpSyncClient> clients;

    public McpClientConfig(List<McpSyncClient> clients) {
        this.clients = clients;
    }

    public McpSyncClient mcpClient() {
        return clients.get(0);
    }
}
```

### 4.7 工具调用请求 DTO

```java
import java.util.Map;

public class ToolCallRequest {
    private String toolName;
    private Map<String, Object> arguments;

    public ToolCallRequest() {
    }

    public ToolCallRequest(String toolName, Map<String, Object> arguments) {
        this.toolName = toolName;
        this.arguments = arguments;
    }

    public String getToolName() {
        return toolName;
    }

    public void setToolName(String toolName) {
        this.toolName = toolName;
    }

    public Map<String, Object> getArguments() {
        return arguments;
    }

    public void setArguments(Map<String, Object> arguments) {
        this.arguments = arguments;
    }
}
```

### 4.8 MCP 资源控制器

```java
import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class McpResourceController {

    private final McpSyncClient mcpClient;

    public McpResourceController(McpClientConfig config) {
        this.mcpClient = config.mcpClient();
    }

    @GetMapping("/mcp/resources")
    public Mono<String> getResources() {
        return Mono.fromCallable(() -> {
            return mcpClient.listResources().resources().toString();
        }).subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic());
    }
}
```

### 4.9 MCP 工具控制器

```java
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class McpToolController {

    private final McpSyncClient mcpClient;

    public McpToolController(McpClientConfig config) {
        this.mcpClient = config.mcpClient();
    }

    @PostMapping("/mcp/tools/call")
    public Mono<String> callTool(@RequestBody ToolCallRequest request) {
        return Mono.fromCallable(() -> {
            McpSchema.CallToolRequest toolCall = McpSchema.CallToolRequest.builder(request.getToolName())
                    .arguments(request.getArguments()).build();
            McpSchema.CallToolResult result = mcpClient.callTool(toolCall);
            if (Boolean.TRUE.equals(result.isError())) {
                throw new IllegalStateException("远程工具调用失败：" + result.content());
            }
            return result.content().stream()
                    .filter(McpSchema.TextContent.class::isInstance)
                    .map(McpSchema.TextContent.class::cast)
                    .map(McpSchema.TextContent::text)
                    .collect(java.util.stream.Collectors.joining("\n"));
        }).subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic());
    }
}
```

### 4.10 MCP 对话控制器

```java
import org.springframework.ai.chat.model.ChatModel;
import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class McpChatController {

    private final ChatModel chatModel;
    private final McpSyncClient mcpClient;

    public McpChatController(ChatModel chatModel, McpClientConfig config) {
        this.chatModel = chatModel;
        this.mcpClient = config.mcpClient();
    }

    @GetMapping("/mcp/chat")
    public Mono<String> chatWithMcp(@RequestParam String message) {
        return Mono.fromCallable(() -> {
            // 从 MCP 服务器获取资源列表
            String context = mcpClient.listResources().resources().toString();
            // 将上下文与用户消息结合
            String prompt = String.format("上下文信息：%s\n\n用户问题：%s", context, message);
            // 使用 Ollama 生成回复
            return chatModel.call(prompt);
        }).subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic());
    }
}
```

---

## 五、完整示例

### 5.1 API 接口说明

#### 5.1.1 接口列表

项目已有 `GET /examples/mcp/tools`、`GET /examples/mcp/weekday?date=...` 和 `GET /examples/mcp/ask?question=...`
。下面三个接口及其调用示例使用我们刚才写的控制器。`listResources()` 返回资源清单，读取正文还要调用 `readResource`。

| 方法   | 路径              | 说明                |
|--------|-------------------|---------------------|
| `GET`  | `/mcp/resources`  | 获取 MCP 资源       |
| `POST` | `/mcp/tools/call` | 调用 MCP 工具       |
| `GET`  | `/mcp/chat`       | 使用 MCP 上下文对话 |

#### 5.1.2 请求/响应示例

##### 获取 MCP 资源

**请求：**

```
GET /mcp/resources
```

**响应：**

```
Content-Type: application/json

[资源列表]
```

##### 调用 MCP 工具

**请求：**

```
POST /mcp/tools/call
Content-Type: application/json

{
  "toolName": "calculator",
  "arguments": {
    "operation": "add",
    "a": 1,
    "b": 2
  }
}
```

**响应：**

```
Content-Type: text/plain

3.0
```

##### 使用 MCP 上下文对话

**请求：**

```
GET /mcp/chat?message=你好
```

**响应：**

```
Content-Type: text/plain

你好！我很高兴为您服务。有什么我可以帮助您的吗？
```

---

### 5.2 cURL 调用

#### 5.2.1 获取 MCP 资源

```bash
curl "http://localhost:8102/mcp/resources"
```

#### 5.2.2 调用 MCP 工具

```bash
curl -X POST "http://localhost:8102/mcp/tools/call" \
  -H "Content-Type: application/json" \
  -d '{
    "toolName": "calculator",
    "arguments": {
      "operation": "add",
      "a": 1,
      "b": 2
    }
  }'
```

#### 5.2.3 使用 MCP 上下文对话

```bash
curl "http://localhost:8102/mcp/chat" -G --data-urlencode "message=你好"
```

### 5.3 WebFlux 客户端

`baseUrl` 传入 `http://localhost:8102/mcp`，这里的 `getResource` 查询资源清单。

```java
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.Map;

public class McpWebFluxClient {

    private final WebClient webClient;

    public McpWebFluxClient(String baseUrl) {
        this.webClient = WebClient.builder()
            .baseUrl(baseUrl)
            .build();
    }

    public Mono<String> getResource() {
        return webClient.get()
            .uri("/resources")
            .retrieve()
            .bodyToMono(String.class);
    }

    public Mono<String> callTool(String name, Map<String, Object> arguments) {
        return webClient.post()
            .uri("/tools/call")
            .bodyValue(Map.of("toolName", name, "arguments", arguments))
            .retrieve()
            .bodyToMono(String.class);
    }
}
```

---

## 六、测试方法

### 6.1 编译

```bash
# 在仓库根目录打包
mvn -pl spring-ai-ollama-mcp-webflux-client -am package
```

### 6.2 运行

```bash
java -jar spring-ai-ollama-mcp-webflux-client/target/spring-ai-ollama-mcp-webflux-client-1.0.0-SNAPSHOT.jar
```

另开终端，先不经过模型，直接调用远程工具。

```bash
curl -fsS http://localhost:8102/examples/mcp/tools
curl -fsS "http://localhost:8102/examples/mcp/weekday?date=2026-12-16"
```

工具名可能带有前缀，只要列表中有以 `weekday` 结尾的工具，第二个请求能返回 `WEDNESDAY`，就说明这次远程调用成功了。

再让 Ollama 根据问题选择工具。如果未找到 `weekday`，直接调用接口会返回 503。模型能否正确选择工具，还要看所用模型的能力。

```bash
curl -fsS -G http://localhost:8102/examples/mcp/ask \
  --data-urlencode "question=请调用工具查询 2026-12-16 是星期几"
```

---

### 6.3 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [MCP 官方文档](https://modelcontextprotocol.io/)
> 或 [Spring AI MCP 文档](https://docs.spring.io/spring-ai/reference/api/mcp.html)。

---

## 七、最佳实践

### 7.1 常见问题

#### Q1: 如何处理 MCP 服务器不可用的情况？

需要实现完善的错误处理机制，包括连接失败、超时等情况的处理，提供友好的错误信息。

#### Q2: 如何优化 MCP 客户端的性能？

可以充分利用 WebFlux 的异步特性，合理设置连接和请求超时，实现自动重试机制，合理管理 MCP 资源的生命周期。

#### Q3: 如何选择合适的响应式操作符？

根据业务场景选择合适的响应式操作符，如 map、flatMap、concatMap 等，注意背压处理，确保系统稳定性。

---

## 八、相关资源

- **MCP 官方文档**：https://modelcontextprotocol.io/
- **Spring AI MCP 文档**：https://docs.spring.io/spring-ai/reference/api/mcp.html
- **Spring WebFlux 文档**：https://docs.spring.io/spring-framework/reference/web/webflux.html
- **Spring AI GitHub**：https://github.com/spring-projects/spring-ai
- **示例项目源码**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-mcp-webflux-client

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

### 9.1 响应式 AI 助手

某科技公司使用本方案构建响应式 AI 助手：

- **功能**：基于 WebFlux 的高并发 AI 助手
- **效果**：支持 10000+ 并发连接，响应延迟 < 50ms
- **资源**：CPU 使用率降低 60%，内存使用率降低 40%
- **稳定性**：7×24 小时稳定运行

### 9.2 实时数据分析平台

某金融公司使用本方案实现实时数据分析：

- **功能**：实时获取 MCP 服务器数据并分析
- **效果**：数据处理延迟 < 100ms，吞吐量提升 5 倍
- **集成**：集成 20+ MCP 数据源
- **可靠性**：数据准确率 99.99%
