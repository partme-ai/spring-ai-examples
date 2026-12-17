# 5、Spring AI 项目实践：Spring AI Gateway 开源项目实践

## 一、项目概述

Spring AI Gateway 是一个开源的 AI 网关项目，规划了路由、限流、监控等功能，帮助开发者更方便地管理和使用 AI 模型。它作为 AI
服务的统一入口，简化了 AI 模型的调用和管理。

我们先看一下[网关项目的 pom.xml](../../../spring-ai-gateway/pom.xml)。这是与 `spring-ai-examples` 并列的独立工程，使用
Java 17、Spring Boot 3.2.3 和 Spring AI 0.8.1。本教程的示例仓库使用 Spring Boot 4.2.0 和 Spring AI 2.1.0，两个工程的依赖版本要分开看。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-gateway

**本地路径**：[`../spring-ai-gateway/`](../../../spring-ai-gateway/)

### 1.2 核心功能

下面的功能由本篇手写的网关示例实现，独立网关工程中的转发逻辑还不完整。

- **路由转发**：按请求路径将调用转发给 OpenAI 或 Ollama
- **限流控制**：使用 Guava 限制请求频率，超过限制时返回 HTTP 429
- **监控指标**：通过 Prometheus 查看被限流的请求数

## 二、技术栈

| 技术栈               | 版本       | 说明                             |
|----------------------|------------|----------------------------------|
| Java                 | 17         | 编程语言                         |
| Spring Boot          | 3.2.3      | 独立网关项目使用的应用框架       |
| Spring AI            | 0.8.1      | 独立网关项目使用的 AI 集成框架   |
| Spring Boot WebFlux  | 4.2.0      | 本篇手写示例中的路由转发         |
| Guava                | 33.8.0-jre | 手写示例中的请求限流             |
| Actuator、Micrometer | -          | 手写示例中的 Prometheus 指标导出 |

## 三、核心架构

### 3.1 核心功能

#### 3.1.1 路由转发

路由转发的目标是将请求发给不同的 AI
模型服务。服务端的 [ChatController](../../../spring-ai-gateway/spring-ai-gateway-server/src/main/java/org/springframework/ai/gateway/server/controller/ChatController.java)
已经定义了 `GET /v1/generate`、`GET /v1/prompt` 和 `GET /v1/chat/completions`。目前 `NestedChatClient.call` 和
`NestedStreamingChatClient.stream` 还返回 `null`，动态切换和负载均衡有待实现。

#### 3.1.2 限流控制

我们可以通过集成 Guava 等限流库，控制 API 的调用频率，防止系统过载。

#### 3.1.3 监控与可观察性

计划集成 Prometheus 和 LangFuse，提供详细的监控指标和追踪信息。

#### 3.1.4 配置管理

服务端通过配置文件设置模型和端口，接入配置中心后还可以做动态更新。

#### 3.1.5 向量数据库支持

计划集成多种向量数据库，支持 RAG 应用场景。

### 3.2 项目结构

```
spring-ai-gateway/
├── spring-ai-gateway-router-spring-boot-starter/   # 路由转发模块
├── spring-ai-gateway-vector-spring-boot-starter/   # 向量数据库支持
├── spring-ai-gateway-rateLimit-guava-spring-boot-starter/  # 本地限流
├── spring-ai-gateway-config-spring-boot-starter/  # 配置读取
├── spring-ai-gateway-langfuse-spring-boot-starter/  # Langfuse 监控
├── spring-ai-gateway-prometheus-spring-boot-starter/  # Prometheus 监控
├── spring-ai-gateway-server/  # 网关服务
└── pom.xml
```

上面是父 POM 中的七个模块。路由 Starter 主要定义了依赖，限流、配置、向量和两个监控 Starter 目前只有 `Main.java`
入口示例。下面我们自己写一个简单的网关，试一下路由、限流和指标导出。

## 四、实现步骤

### 4.1 添加依赖

网关服务端坐标为 `io.github.partmeai:spring-ai-gateway-server:1.0.0-SNAPSHOT`
，模块的 [pom.xml](../../../spring-ai-gateway/spring-ai-gateway-server/pom.xml) 使用 Spring Web 和盘古、智谱等模型依赖。

第 4～6 节单独建一个 Spring Boot 4.2.0 示例，使用本教程[父项目](../../pom.xml) 中的 Guava 版本。我们在 `pom.xml` 中添加以下依赖。

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webflux</artifactId>
    </dependency>
    <dependency>
        <groupId>com.google.guava</groupId>
        <artifactId>guava</artifactId>
        <version>33.8.0-jre</version>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
    <dependency>
        <groupId>io.micrometer</groupId>
        <artifactId>micrometer-registry-prometheus</artifactId>
    </dependency>
</dependencies>
```

### 4.2 配置网关

网关项目的 `application.yaml` 中业务端口是 8080，管理端口是 50000。我们在手写示例的 `application.properties`
中沿用这两个端口，另外给两个上游地址和限流速率起几个配置名，在第 5 节读取。

```properties
# 网关配置
server.address=127.0.0.1
server.port=8080

# 路由配置
gateway.openai.url=https://api.openai.com
gateway.ollama.url=http://localhost:11434

# 限流配置
gateway.rate=10

# 监控配置
management.server.address=127.0.0.1
management.server.port=50000
management.endpoints.web.exposure.include=health,prometheus
```

### 4.3 启动网关

网关项目已经有 `org.springframework.ai.gateway.server.SpringAiGatewayApplication`。我们在独立示例中也创建一个同名的主应用类，第
5 节的三个配置类放在同一个包下。

```java
package io.github.partmeai.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringAiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiGatewayApplication.class, args);
    }

}
```

## 五、完整示例

### 5.1 路由转发模块

这里用 WebFlux 分别转发两个 POST 请求，保留上游响应状态和内容类型。为了便于观察，本例只测试非流式请求，Ollama 调用时传入
`"stream": false`。

```java
package io.github.partmeai.gateway;

import com.google.common.util.concurrent.RateLimiter;
import io.micrometer.core.instrument.Counter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Configuration
public class GatewayConfig {

    @Bean
    public RouterFunction<ServerResponse> routerFunction(
            @Value("${gateway.openai.url}") String openai,
            @Value("${gateway.ollama.url}") String ollama,
            RateLimiter limiter, Counter rejected) {
        WebClient client = WebClient.create();
        return RouterFunctions.route()
                .POST("/openai/v1/chat/completions",
                        req -> forward(req, client, openai + "/v1/chat/completions", true))
                .POST("/ollama/api/chat",
                        req -> forward(req, client, ollama + "/api/chat", false))
                .filter((req, next) -> {
                    if (limiter.tryAcquire()) {
                        return next.handle(req);
                    }
                    rejected.increment();
                    return ServerResponse.status(429).build();
                })
                .build();
    }

    private Mono<ServerResponse> forward(ServerRequest req, WebClient client,
                                         String url, boolean passAuthorization) {
        String auth = req.headers().firstHeader(HttpHeaders.AUTHORIZATION);
        return req.bodyToMono(byte[].class).flatMap(body -> client.post().uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .headers(headers -> {
                    if (passAuthorization && auth != null) {
                        headers.set(HttpHeaders.AUTHORIZATION, auth);
                    }
                })
                .bodyValue(body)
                .exchangeToMono(response -> response.bodyToMono(byte[].class)
                        .defaultIfEmpty(new byte[0])
                        .flatMap(bytes -> ServerResponse.status(response.statusCode())
                                .contentType(response.headers().contentType()
                                        .orElse(MediaType.APPLICATION_JSON))
                                .bodyValue(bytes))));
    }
}
```

### 5.2 限流模块

两个路由共用一个本地限流器。`RateLimiter.create(10)` 设置的是每秒平均许可数，空闲后可以突发，不能用第二个参数指定容量。

```java
package io.github.partmeai.gateway;

import com.google.common.util.concurrent.RateLimiter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RateLimitConfig {

    @Bean
    public RateLimiter guavaRateLimiter(@Value("${gateway.rate}") double rate) {
        return RateLimiter.create(rate);
    }
}
```

### 5.3 监控模块

```java
package io.github.partmeai.gateway;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    @Bean
    public Counter rejected(MeterRegistry registry) {
        return registry.counter("gateway.rejected");
    }
}
```

## 六、测试方法

1. **启动网关**  运行第 4.3 节手写的 `SpringAiGatewayApplication`，准备好 Ollama 和 `qwen3:0.6b` 模型。
2. **测试路由转发**：
   ```bash
   curl -X POST http://localhost:8080/ollama/api/chat \
     -H "Content-Type: application/json" \
     -d '{"model":"qwen3:0.6b","stream":false,"messages":[{"role":"user","content":"Hello"}]}'
   ```

   也可以用自己的 OpenAI 模型和凭据测试第二条路由。请求会转发到外部服务并可能产生费用。

   ```bash
   curl -X POST http://localhost:8080/openai/v1/chat/completions \
     -H "Content-Type: application/json" \
     -H @- \
     -d '{"model":"gpt-5.4-mini","messages":[{"role":"user","content":"Hello"}]}' <<EOF
   Authorization: Bearer $OPENAI_API_KEY
   EOF
   ```
3. **测试限流**  可以把 `gateway.rate` 临时改成 1 并重启，向本地 Ollama 路由并发发起多次请求，观察超出许可的请求是否返回
   429。
4. **查看监控指标**：
   ```bash
   curl -fsS http://localhost:50000/actuator/prometheus | grep "^gateway_rejected_total"
   ```

限流时计数器会递增。当前示例仓库还有一个 [Prometheus 模块](../../spring-ai-ollama-observation-prometheus/)
，可以对照查看模型调用耗时。两个示例的业务端口相同，请分开启动。

## 七、最佳实践

1. **路由配置**：根据业务需求配置合适的路由规则
2. **限流设置**：根据系统承载能力设置合理的限流参数
3. **监控告警**：为关键指标设置告警，及时发现问题
4. **安全配置**：配置适当的认证和授权机制
5. **高可用性**：部署多个网关实例，实现负载均衡

### 7.1 部署建议

1. **容器化部署**：使用 Docker 容器化部署网关
2. **Kubernetes 集成**：在 Kubernetes 集群中部署，实现自动扩缩容
3. **配置中心**：使用 Spring Cloud Config 或 Consul 管理配置
4. **服务发现**：集成 Eureka 或 Consul 实现服务发现
5. **日志管理**：集成 ELK 或 Loki 实现日志收集和分析

## 八、相关资源

- [Spring AI Gateway 项目](../../../spring-ai-gateway/)
- [Spring AI 官方文档](https://spring.io/projects/spring-ai)
- [Prometheus 官方文档](https://prometheus.io/docs/)
- [Guava RateLimiter](https://guava.dev/releases/snapshot-jre/api/docs/com/google/common/util/concurrent/RateLimiter.html)