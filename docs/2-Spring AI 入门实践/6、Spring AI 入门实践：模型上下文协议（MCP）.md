# 6、Spring AI 入门实践：模型上下文协议（MCP）

> 模型上下文协议（Model Context Protocol，MCP）是一种标准化的协议，用于在 AI 模型和外部系统之间传递上下文信息。Spring AI
> 提供了完整的 MCP 支持，包括服务器端和客户端实现，支持 Spring MVC 和 WebFlux 两种技术栈。

---

## 一、项目概述

本项目分别使用 Spring MVC 和 WebFlux 实现 MCP 服务器和客户端。以查询星期几为例，服务器提供 `weekday` 工具，客户端负责发现和调用工具。

### 1.1 代码地址

**GitHub**：[WebMVC 服务端](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-mcp-webmvc-server)、[WebMVC 客户端](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-mcp-webmvc-client)、[WebFlux 服务端](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-mcp-webflux-server)、[WebFlux 客户端](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-mcp-webflux-client)

**本地路径**：本仓库提供四个 MCP 相关模块。

| 模块                                                                                 | 角色       | 技术栈             |
|--------------------------------------------------------------------------------------|------------|--------------------|
| [`spring-ai-ollama-mcp-webmvc-server/`](../../spring-ai-ollama-mcp-webmvc-server/)   | MCP Server | Spring MVC（8091） |
| [`spring-ai-ollama-mcp-webmvc-client/`](../../spring-ai-ollama-mcp-webmvc-client/)   | MCP Client | Spring MVC（8101） |
| [`spring-ai-ollama-mcp-webflux-server/`](../../spring-ai-ollama-mcp-webflux-server/) | MCP Server | WebFlux（8092）    |
| [`spring-ai-ollama-mcp-webflux-client/`](../../spring-ai-ollama-mcp-webflux-client/) | MCP Client | WebFlux（8102）    |

以 WebFlux 为例，服务器在 `http://localhost:8092/mcp` 提供 `weekday` 工具，客户端在 `8102` 提供 HTTP 接口。两端使用
Streamable HTTP，MCP 客户端类型为 `SYNC`。

### 1.2 核心功能

- ✅ **MCP 服务器**：提供工具和资源的标准化接口
- ✅ **MCP 客户端**：连接和调用 MCP 服务器
- ✅ **Spring MVC 支持**：同步阻塞式 Web 框架实现
- ✅ **WebFlux 支持**：响应式非阻塞式 Web 框架实现
- ✅ **工具注册**：声明式工具定义和注册
- ✅ **资源管理（扩展示例）**：上下文资源的标准化访问

---

## 二、技术栈

| 技术栈      | 版本  | 说明                                   |
|-------------|-------|----------------------------------------|
| Java        | 17+   | 编程语言                               |
| Spring Boot | 4.2.0 | 应用框架                               |
| Spring AI   | 2.1.0 | AI 集成框架                            |
| Spring MVC  | -     | 同步阻塞、简单易用，适合传统 Web 应用  |
| WebFlux     | -     | 响应式非阻塞，适合高并发、高吞吐量系统 |
| MCP         | -     | 通过 Streamable HTTP 发现和调用工具    |

### 2.1 开发环境

确保已安装：

- JDK 17+
- Maven 3.8+
- IntelliJ IDEA 或 Eclipse
- Ollama（本地模型，可选）

### 2.2 模块选择指南

根据项目技术栈选择对应的模块：

| 场景                 | 推荐模块                       |
|----------------------|--------------------------------|
| 传统 Spring MVC 项目 | spring-ai-ollama-mcp-webmvc-*  |
| 响应式 WebFlux 项目  | spring-ai-ollama-mcp-webflux-* |
| 仅需提供工具         | spring-ai-ollama-mcp-*-server  |
| 仅需调用工具         | spring-ai-ollama-mcp-*-client  |
| 高并发场景           | WebFlux 版本                   |
| 简单易用             | MVC 版本                       |

---

## 三、核心架构

### 3.1 MCP 介绍

MCP（Model Context Protocol）是一个开放协议，标准化了应用程序向 LLM 提供上下文的方式。可以将 MCP 想象为 AI 应用的 USB-C
端口——提供一种标准化的方式将 AI 模型连接到不同的数据源和工具。

### 3.2 MCP 架构

| 组件           | 说明                   |
|----------------|------------------------|
| **MCP Server** | 提供工具和资源的服务端 |
| **MCP Client** | 调用 MCP 服务的客户端  |
| **Tools**      | 可执行的功能单元       |
| **Resources**  | 可访问的数据资源       |
| **Prompts**    | 预定义的提示模板       |

### 3.3 核心特性

| 特性           | 说明                       |
|----------------|----------------------------|
| **标准化协议** | 标准化的上下文传递方式     |
| **资源管理**   | 提供可访问的数据资源       |
| **提示词服务** | 提供预定义的提示词模板     |
| **工具提供**   | 提供可调用的工具函数       |
| **上下文传递** | 向客户端传递模型上下文信息 |
| **多传输协议** | 本例使用 Streamable HTTP   |
| **易于集成**   | 易于集成到现有应用         |

---

### 3.4 项目结构

```
spring-ai-ollama-mcp-webflux-server/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io/
│   │   │       └── github/
│   │   │           └── partmeai/
│   │   │               └── ollama/mcp/
│   │   │                   ├── McpApplication.java
│   │   │                   └── CalendarTools.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
└── pom.xml
```

### 3.5 核心类说明

| 类名                                                                                                                        | 职责                     |
|-----------------------------------------------------------------------------------------------------------------------------|--------------------------|
| [`CalendarTools`](../../spring-ai-ollama-mcp-webflux-server/src/main/java/io/github/partmeai/ollama/mcp/CalendarTools.java) | 根据日期查询星期几       |
| McpApplication                                                                                                              | 启动 MCP 服务器          |
| DateTimeTools                                                                                                               | 日期时间工具（扩展示例） |
| CalculatorTools                                                                                                             | 计算器工具（扩展示例）   |

---

## 四、实现步骤

### 4.1 MCP 服务器实现

#### 4.1.1 Maven 依赖

下面是独立使用 WebFlux 时的配置。仓库中的 [`pom.xml`](../../spring-ai-ollama-mcp-webflux-server/pom.xml) 由父项目管理版本。

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.2.0</version>
    </parent>

    <groupId>com.github.partmeai</groupId>
    <artifactId>spring-ai-ollama-mcp-webflux-server</artifactId>
    <version>1.0.0-SNAPSHOT</version>

    <properties>
        <java.version>17</java.version>
        <spring-ai.version>2.1.0</spring-ai.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webflux</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-starter-mcp-server-webflux</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-starter-model-ollama</artifactId>
        </dependency>

        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.ai</groupId>
                <artifactId>spring-ai-bom</artifactId>
                <version>${spring-ai.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
</project>
```

#### 4.1.2 应用配置

`src/main/resources/application.properties`

```properties
server.port=8092
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}
spring.ai.mcp.server.name=example-webflux
spring.ai.mcp.server.protocol=STREAMABLE
spring.ai.mcp.server.type=SYNC
spring.ai.mcp.server.streamable-http.mcp-endpoint=/mcp
```

#### 4.1.3 日期时间工具

项目中的 `CalendarTools` 用 `@McpTool` 注册 `weekday`，传入 `2026-12-16`，返回 `WEDNESDAY`。按同样的方式可以添加日期时间和计算器工具。

```java
package io.github.partmeai.ollama.mcp.tools;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class DateTimeTools {

    @McpTool(name = "getCurrentDateTime", description = "获取当前日期时间")
    public String getCurrentDateTime() {
        return LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm:ss"));
    }

    @McpTool(name = "getCurrentDate", description = "获取当前日期")
    public String getCurrentDate() {
        return LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"));
    }
}
```

#### 4.1.4 计算器工具

```java
package io.github.partmeai.ollama.mcp.tools;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class CalculatorTools {

    public record CalculationRequest(String operation, double a, double b) {}
    public record CalculationResponse(double result) {}

    @McpTool(name = "calculate", description = "执行基本的数学运算：加、减、乘、除")
    public CalculationResponse calculate(@McpToolParam(description = "运算和两个操作数", required = true) CalculationRequest request) {
        double result = switch (request.operation()) {
            case "add", "加" -> request.a() + request.b();
            case "subtract", "减" -> request.a() - request.b();
            case "multiply", "乘" -> request.a() * request.b();
            case "divide", "除" -> {
                if (request.b() == 0) {
                    throw new IllegalArgumentException("除数不能为零");
                }
                yield request.a() / request.b();
            }
            default -> throw new IllegalArgumentException("未知的操作: " + request.operation());
        };
        return new CalculationResponse(result);
    }
}
```

#### 4.1.5 主应用类

```java
package io.github.partmeai.ollama.mcp;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class McpApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpApplication.class, args);
    }

    @Bean
    ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}
```

---

### 4.2 Java 客户端实现

#### 4.2.1 Maven 依赖

```xml
<dependencies>
    <!-- WebFlux 客户端 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webflux</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-mcp-client-webflux</artifactId>
    </dependency>

    <!-- WebMVC 客户端改用 spring-boot-starter-webmvc 和以下依赖 -->
    <!--
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-mcp-client</artifactId>
    </dependency>
    -->

    <!-- Ollama 集成 -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-ollama</artifactId>
    </dependency>
</dependencies>
```

#### 4.2.2 应用配置

`src/main/resources/application.properties`

```properties
server.port=8102
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}
spring.ai.mcp.client.name=example-webflux
spring.ai.mcp.client.type=SYNC
spring.ai.mcp.client.streamable-http.connections.demo.url=${MCP_SERVER_URL:http://localhost:8092}
spring.ai.mcp.client.streamable-http.connections.demo.endpoint=/mcp
```

#### 4.2.3 MCP 客户端配置

Starter 会根据连接配置创建客户端。下面的例子只有一个连接，直接取第一个 `McpSyncClient`。

```java
package io.github.partmeai.ollama.mcp.config;

import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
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

#### 4.2.4 工具调用控制器

```java
package io.github.partmeai.ollama.mcp.controller;

import io.github.partmeai.ollama.mcp.config.McpClientConfig;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import java.util.List;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/mcp")
public class McpToolController {

    private final McpSyncClient mcpClient;

    public McpToolController(McpClientConfig config) {
        this.mcpClient = config.mcpClient();
    }

    /**
     * 列出所有可用工具
     */
    @GetMapping("/tools")
    public List<McpSchema.Tool> listTools() {
        return mcpClient.listTools().tools();
    }

    /**
     * 调用指定工具
     */
    @PostMapping("/tools/{toolName}")
    public McpSchema.CallToolResult callTool(
            @PathVariable String toolName,
            @RequestBody Map<String, Object> arguments) {
        return mcpClient.callTool(new McpSchema.CallToolRequest(toolName, arguments));
    }

    /**
     * 调用计算器工具示例
     */
    @PostMapping("/calculate")
    public Object calculate(
            @RequestParam String operation,
            @RequestParam double a,
            @RequestParam double b) {
        Map<String, Object> arguments = Map.of(
                "operation", operation,
                "a", a,
                "b", b
        );
        return callTool("calculate", Map.of("request", arguments));
    }
}
```

#### 4.2.5 资源访问控制器

读取资源时需要服务器提供 `resources` 能力。仓库中的日历工具只用到 `tools`，下面以支持资源访问的服务器为例。

```java
package io.github.partmeai.ollama.mcp.controller;

import io.github.partmeai.ollama.mcp.config.McpClientConfig;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mcp/resources")
public class McpResourceController {

    private final McpSyncClient mcpClient;

    public McpResourceController(McpClientConfig config) {
        this.mcpClient = config.mcpClient();
    }

    /**
     * 列出所有可用资源
     */
    @GetMapping
    public List<McpSchema.Resource> listResources() {
        return mcpClient.listResources().resources();
    }

    /**
     * 读取指定资源内容
     */
    @GetMapping("/read")
    public McpSchema.ReadResourceResult readResource(@RequestParam String uri) {
        return mcpClient.readResource(new McpSchema.ReadResourceRequest(uri));
    }
}
```

#### 4.2.6 集成 Ollama 对话

```java
package io.github.partmeai.ollama.mcp.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import java.util.Arrays;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class McpChatController {

    private final ChatClient chatClient;
    private final List<ToolCallbackProvider> providers;

    public McpChatController(ChatClient chatClient, List<ToolCallbackProvider> providers) {
        this.chatClient = chatClient;
        this.providers = providers;
    }

    /**
     * 聊天接口（自动调用 MCP 工具）
     */
    @PostMapping
    public String chat(@RequestBody String message) {
        List<ToolCallback> tools = providers.stream()
            .flatMap(provider -> Arrays.stream(provider.getToolCallbacks())).toList();
        return chatClient.prompt().user(message).toolCallbacks(tools).call().content();
    }
}
```

---

### 4.3 配置要点

#### 4.3.1 安全配置

- **API 密钥安全**：云厂商 Key 勿提交到版本库，使用环境变量
- **CORS 配置**：跨域访问需要配置 CORS
- **认证授权**：生产环境建议添加认证机制

#### 4.3.2 性能优化

- **连接池**：配置合理的连接池大小
- **超时设置**：根据业务调整超时时间
- **缓存策略**：启用工具结果缓存
- **异步调用**：使用异步方式调用长时间运行的工具

#### 4.3.3 工具扫描

工具类加上 `@Component`，放在 `McpApplication` 所在包或子包中，工具方法用 `@McpTool` 标注。

---

## 五、完整示例

### 5.1 MCP 协议接口

MCP 协议使用标准化的 JSON-RPC 2.0 接口，主要包括：

| 方法           | 说明         |
|----------------|--------------|
| initialize     | 初始化连接   |
| tools/list     | 列出可用工具 |
| tools/call     | 调用工具     |
| resources/list | 列出可用资源 |
| resources/read | 读取资源内容 |
| prompts/list   | 列出可用提示 |
| prompts/get    | 获取提示内容 |

### 5.2 REST API 接口

项目中的 [
`RemoteToolController`](../../spring-ai-ollama-mcp-webflux-client/src/main/java/io/github/partmeai/ollama/mcp/RemoteToolController.java)
提供三个 GET 接口。

| 接口                                    | 说明                                             |
|-----------------------------------------|--------------------------------------------------|
| `/examples/mcp/tools`                   | 列出远程工具名称                                 |
| `/examples/mcp/weekday?date=2026-12-16` | 直接调用日历工具                                 |
| `/examples/mcp/ask?question=...`        | 由模型选择工具，需要 Ollama 和支持工具调用的模型 |

添加第 4.2 节的控制器后，还可以使用以下接口。

| 接口                            | 方法 | 说明                 |
|---------------------------------|------|----------------------|
| /api/mcp/tools                  | GET  | 列出所有工具         |
| /api/mcp/tools/{toolName}       | POST | 调用指定工具         |
| /api/mcp/calculate              | POST | 调用扩展的计算器工具 |
| /api/mcp/resources              | GET  | 列出所有资源         |
| /api/mcp/resources/read?uri=... | GET  | 读取指定资源         |
| /api/chat                       | POST | 对话（自动调用工具） |

---

### 5.3 打包部署

```bash
# 在仓库根目录打包
mvn -pl spring-ai-ollama-mcp-webflux-server,spring-ai-ollama-mcp-webflux-client -am package

# 启动服务器
java -jar spring-ai-ollama-mcp-webflux-server/target/spring-ai-ollama-mcp-webflux-server-1.0.0-SNAPSHOT.jar
```

### 5.4 Docker 部署

将 Dockerfile 放在 `spring-ai-ollama-mcp-webflux-server` 目录中，在该目录下构建镜像。

**Dockerfile**：

```dockerfile
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8092
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**构建和运行**：

```bash
docker build -t mcp-server .
docker run -p 8092:8092 mcp-server
```

---

## 六、测试方法

### 6.1 本地运行

**启动服务器**：

```bash
# 完成 5.3 的打包后，从仓库根目录运行
java -jar spring-ai-ollama-mcp-webflux-server/target/spring-ai-ollama-mcp-webflux-server-1.0.0-SNAPSHOT.jar
```

**启动客户端**：

```bash
# 在另一个终端中运行
java -jar spring-ai-ollama-mcp-webflux-client/target/spring-ai-ollama-mcp-webflux-client-1.0.0-SNAPSHOT.jar
```

查询可用工具，再调用 `weekday`。

```bash
curl "http://localhost:8102/examples/mcp/tools"
curl "http://localhost:8102/examples/mcp/weekday?date=2026-12-16"
```

工具列表中的名称可能带有连接前缀，第二个请求的返回内容为 `[{"text":"WEDNESDAY"}]`。

### 6.2 性能基准

> ⚠️ 注：以下性能数据仅供参考，实际性能因硬件和环境而异。建议参考官方
> Benchmark：[Spring AI MCP Documentation](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html)

#### 6.2.1 MCP 协议开销

MCP 协议采用 JSON-RPC 2.0 格式，通信开销主要包括：

| 指标           | 数值           | 说明                 |
|----------------|----------------|----------------------|
| **协议开销**   | ~100-500 字节  | JSON-RPC 封装开销    |
| **序列化开销** | <1ms           | JSON 序列化/反序列化 |
| **网络延迟**   | 视传输方式而定 | 见下方对比           |
| **内存占用**   | ~10-50MB       | 基础客户端/服务器    |

#### 6.2.2 传输方式性能对比

| 传输方式      | 延迟            | 吞吐量 | 适用场景               |
|---------------|-----------------|--------|------------------------|
| **WebSocket** | 极低（<5ms）    | 高     | 实时交互、高频调用     |
| **SSE**       | 低（<10ms）     | 中等   | 单向数据推送、流式响应 |
| **HTTP**      | 中等（10-50ms） | 低     | 低频调用、简单场景     |

**性能建议**：

- 本例使用 Streamable HTTP，WebFlux 客户端把同步调用放在 `boundedElastic` 线程池中执行
- 简单工具调用可使用 HTTP
- 流式响应使用 SSE

#### 6.2.3 并发连接数限制

| 技术栈         | 默认限制                     | 可调整性                                        |
|----------------|------------------------------|-------------------------------------------------|
| **Spring MVC** | 受线程池限制（默认 200）     | 通过 `server.tomcat.threads.max` 调整           |
| **WebFlux**    | 理论无限制（受系统资源限制） | 通过 `spring.webflux.session.max-sessions` 调整 |
| **MCP Server** | 建议单实例 <1000 并发        | 使用负载均衡扩展                                |

**性能优化建议**：

- WebFlux 适合高并发场景（>1000 QPS）
- MVC 适合传统应用（<500 QPS）
- 使用连接池管理 MCP 连接
- 启用缓存减少重复调用

---

## 七、最佳实践

### 7.1 模块选择问题

**Q: 应该选择 MVC 还是 WebFlux 版本？**

- 如果现有项目使用 Spring MVC，选择 MVC 版本
- 如果需要高并发和响应式特性，选择 WebFlux 版本
- 两者功能相同，主要差异在底层 Web 框架

**Q: Server 和 Client 模块有什么区别？**

- Server 模块：提供工具和资源供其他系统调用
- Client 模块：连接和调用其他 MCP 服务器
- 根据需求选择或同时使用

### 7.2 配置问题

**Q: 工具没有被自动注册怎么办？**

检查 `@Component` 和 `@McpTool`，再通过 `/examples/mcp/tools` 确认客户端是否发现了工具。

**Q: 版本兼容性问题？**

确保 MCP Starter 版本与 Spring AI 核心版本兼容，参考官方文档的版本兼容性矩阵。

**Q: 连接超时怎么办？**

- 检查服务器是否正常启动
- 确认端口号配置正确
- 增加超时时间配置
- 检查防火墙设置

### 7.3 性能问题

**Q: 如何提高并发性能？**

- 使用 WebFlux 版本
- 调整线程池大小
- 启用连接池
- 使用缓存减少重复调用

**Q: 如何降低延迟？**

- 复用已有的 MCP 连接
- 优化工具实现
- 使用异步调用
- 减少网络跳数

---

## 八、相关资源

### 8.1 官方文档

- [Spring AI MCP Overview](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html)
- [Getting Started with MCP](https://docs.spring.io/spring-ai/reference/guides/getting-started-mcp.html)
- [MCP 协议规范](https://modelcontextprotocol.io/)

### 8.2 示例模块

| 模块                                | 说明               |
|-------------------------------------|--------------------|
| spring-ai-ollama-mcp-webmvc-server  | MVC 服务器实现     |
| spring-ai-ollama-mcp-webmvc-client  | MVC 客户端实现     |
| spring-ai-ollama-mcp-webflux-server | WebFlux 服务器实现 |
| spring-ai-ollama-mcp-webflux-client | WebFlux 客户端实现 |

### 8.3 相关文档

- [MCP WebMVC 服务器](../3-Spring%20AI%20增强扩展/02-MCP%20客户端与服务器/24、Spring%20AI%20增强扩展：MCP%20WebMVC%20服务器.md)
- [MCP WebMVC 客户端](../3-Spring%20AI%20增强扩展/02-MCP%20客户端与服务器/25、Spring%20AI%20增强扩展：MCP%20WebMVC%20客户端.md)
- [MCP WebFlux 服务器](../3-Spring%20AI%20增强扩展/02-MCP%20客户端与服务器/26、Spring%20AI%20增强扩展：MCP%20WebFlux%20服务器.md)
- [MCP WebFlux 客户端](../3-Spring%20AI%20增强扩展/02-MCP%20客户端与服务器/27、Spring%20AI%20增强扩展：MCP%20WebFlux%20客户端.md)

---

### 8.4 致谢

感谢以下项目和团队对 MCP 生态系统做出的贡献：

- **Anthropic 团队**：提出并维护 MCP 协议规范，为 AI 应用标准化提供了重要基础
- **Spring AI 团队**：提供完整的 Java/Spring 生态 MCP 实现，让 Java 开发者能够轻松使用 MCP
- **开源社区贡献者**：在 GitHub 上积极贡献代码、文档和示例，帮助 MCP 生态快速发展
- **Claude Desktop 团队**：作为 MCP 的首批实现者，验证了协议的实用性

特别感谢所有参与 Spring AI MCP 实现的开发者，他们的努力让 MCP 在 Java 生态中的使用变得简单高效。

---

### 8.5 许可证

本项目的许可说明见[仓库 README](../../README.md#-许可证)。

---

## 九、扩展场景

### 9.1 AI 插件生态系统（可扩展的工具市场）

MCP 协议为 AI 应用提供了一个标准化的插件生态：

- **工具市场**：开发者可以发布标准化的 MCP 工具，用户可以按需安装
- **跨平台兼容**：同一工具可在 Claude Desktop、IDE、AI 应用等多平台使用
- **动态加载**：运行时动态加载和卸载工具，无需重启应用
- **版本管理**：支持工具版本管理和向后兼容

**示例场景**：

- 开发者发布一个"数据库查询工具"的 MCP 服务器
- AI 应用通过 MCP 客户端连接并使用该工具
- 用户可以直接向 AI 提出"查询最近 7 天的订单"，AI 通过 MCP 调用工具执行查询

### 9.2 企业知识库集成（安全的数据访问）

MCP 为企业内部系统集成提供安全可控的方式：

- **统一数据访问层**：通过 MCP 服务器封装内部 API 和数据库
- **权限控制**：在 MCP 服务器层实现统一的权限和审计
- **数据脱敏**：在返回给 AI 之前自动处理敏感信息
- **访问日志**：记录所有 AI 对企业数据的访问行为

**示例场景**：

- 企业部署 MCP 服务器连接内部 CRM、ERP、文档系统
- AI 助手通过 MCP 访问企业数据，回答员工问题
- 所有访问都经过权限校验和审计日志记录

### 9.3 多模型协同（不同模型协作完成复杂任务）

MCP 支持多个 AI 模型协同工作：

- **模型专业化**：不同模型负责不同任务（代码生成、图像分析、数据分析等）
- **工具共享**：多个模型可以共享同一套 MCP 工具
- **结果聚合**：一个模型调用另一个模型提供的工具获取结果
- **工作流编排**：通过 MCP 工具编排复杂的 AI 工作流

**示例场景**：

- 用户要求"分析这张图片并生成报告"
- 视觉模型通过 MCP 调用图像识别工具
- 识别结果传递给文本生成模型
- 文本生成模型调用格式化工具生成最终报告
