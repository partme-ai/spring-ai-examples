# 6、Spring AI 项目实践：基于 Spring AI、延迟消息与 Tools 实现定时工具调用

## 一、项目概述

本项目实践展示了如何结合 Spring AI、延迟消息和 Tools 功能，实现定时执行 Tools 调用的场景。通过这种方式，我们可以实现诸如定时查询天气、定时获取股票信息等功能。

项目中的 [ToolController](../../spring-ai-ollama-tools/src/main/java/io/github/partmeai/ollama/controller/ToolController.java)
通过 `GET /ai/tools`
让模型调用 [DateTimeTools](../../spring-ai-ollama-tools/src/main/java/io/github/partmeai/ollama/tools/DateTimeTools.java)
，返回 `toolCalled` 和 `answer`。下面我们沿用这个写法，把工具换成天气查询，再加上延迟消息。`spring-ai-scheduled-tools`
是本篇手写的独立示例。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-tools

**本地路径**：[`spring-ai-ollama-tools/`](../../spring-ai-ollama-tools/)

### 1.2 核心功能

- **定时任务**：指定查询内容和延迟时间
- **延迟消息**：通过 RabbitMQ 延迟投递查询任务
- **工具调用**：收到消息后调用天气工具，检查 `toolCalled` 和返回的模拟天气

## 二、技术栈

| 技术栈                                                                                     | 版本     | 说明                                    |
|--------------------------------------------------------------------------------------------|----------|-----------------------------------------|
| Java                                                                                       | 17       | 编程语言                                |
| Spring Boot                                                                                | 4.2.0    | 应用框架                                |
| Spring AI                                                                                  | 2.1.0    | AI 集成框架                             |
| Spring AI Tools                                                                            | 2.1.0    | 定义和调用工具                          |
| [Spring Cloud](https://spring.io/blog/2026/11/20/spring-cloud-2026-0-0-has-been-released/) | 2026.0.0 | 管理独立示例的 Spring Cloud Stream 依赖 |
| Spring Cloud Stream RabbitMQ Binder                                                        | -        | 收发独立示例中的任务消息                |
| RabbitMQ 延迟交换机插件                                                                    | -        | 按指定的延迟时间投递消息                |

## 三、核心架构

1. **延迟消息系统**：用于调度定时任务
2. **Spring AI Tools**：提供外部工具调用能力
3. **AI 模型**：处理复杂逻辑和决策
4. **业务服务**：执行具体的业务逻辑

## 四、实现步骤

### 4.1 添加依赖

在独立示例的 `pom.xml` 中使用 `spring-boot-starter-parent:4.2.0`，添加以下依赖。`@Tool` 和工具调用 API 随模型 Starter 引入。

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-ollama</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-stream-rabbit</artifactId>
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
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>2026.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### 4.2 配置文件

本例使用 RabbitMQ 的 [Delayed Message Exchange 插件](https://github.com/rabbitmq/rabbitmq-delayed-message-exchange)
。需要选择仍兼容该插件的 RabbitMQ 环境并启用插件。插件已经停止维护，这里保留它演示短延时任务。普通交换机不会自动处理
`x-delay`，也不能只换成 Kafka 就得到相同效果。

在 `application.properties` 文件中配置生产端和消费端。两端都要声明为延迟交换机。如果已经有同名的普通交换机，可以给两个
`destination` 换一个相同的新名称。

```properties
# Ollama 配置
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}

# 消息队列配置
spring.cloud.function.definition=delayedInput
spring.cloud.stream.output-bindings=delayedOutput
spring.cloud.stream.bindings.delayedOutput.destination=delayed-messages
spring.cloud.stream.bindings.delayedOutput.content-type=text/plain
spring.cloud.stream.bindings.delayedInput-in-0.destination=delayed-messages
spring.cloud.stream.bindings.delayedInput-in-0.group=scheduled-tools
spring.cloud.stream.bindings.delayedInput-in-0.content-type=text/plain

# 延迟消息配置
spring.cloud.stream.rabbit.bindings.delayedOutput.producer.delayed-exchange=true
spring.cloud.stream.rabbit.bindings.delayedOutput.producer.delay-expression=headers['delayMs']
spring.cloud.stream.rabbit.bindings.delayedInput-in-0.consumer.delayed-exchange=true
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=${RABBITMQ_USERNAME}
spring.rabbitmq.password=${RABBITMQ_PASSWORD}
```

### 4.3 定义 Tools

创建一个天气查询工具。和项目里的时间工具一样，每次处理消息都新建一个实例，避免不同任务共用调用记录。

```java
package io.github.partmeai.scheduled.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

public class WeatherTool {

    private boolean called;

    @Tool(name = "getWeather", description = "获取指定城市的天气信息", returnDirect = true)
    public String getWeather(@ToolParam(description = "城市名称") String city) {
        called = true;
        // 模拟天气查询
        String weather = "城市: " + city + "，天气: 晴，温度: 25°C";
        return weather;
    }

    public boolean wasCalled() {
        return called;
    }
}
```

### 4.4 延迟消息处理器

创建延迟消息处理器。消费者 `delayedInput` 对应上面的 `delayedInput-in-0`。只有把 `WeatherTool` 传给 `tools(...)`
，模型才能选择调用这个工具。

```java
package io.github.partmeai.scheduled.handler;

import io.github.partmeai.scheduled.tool.WeatherTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;

@Component
public class DelayedMessageHandler {

    private static final Logger log = LoggerFactory.getLogger(DelayedMessageHandler.class);
    private final ChatClient chatClient;

    public DelayedMessageHandler(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Bean
    public Consumer<String> delayedInput() {
        return this::handleDelayedMessage;
    }

    public void handleDelayedMessage(String message) {
        log.info("收到延迟消息，时间戳={}", System.currentTimeMillis());
        // 解析消息，获取需要执行的工具调用
        WeatherTool weatherTool = new WeatherTool();
        Prompt prompt = new Prompt(List.of(
            new SystemMessage("你是一个工具调度助手，查询天气时请调用 getWeather。"),
            new UserMessage(message)
        ));

        // 调用 AI 模型处理消息
        String answer = chatClient.prompt(prompt).tools(weatherTool).call().content();
        log.info("toolCalled={}, answer={}", weatherTool.wasCalled(), answer);
    }
}
```

### 4.5 定时任务服务

创建定时任务服务。这里通过 [StreamBridge](https://docs.spring.io/spring-cloud-stream/reference/spring-cloud-stream/producing-and-consuming-messages.html)
发送消息，[Rabbit Binder](https://docs.spring.io/spring-cloud-stream/docs/current/reference/html/spring-cloud-stream-binder-rabbit.html)
根据 `delay-expression` 读取 `delayMs`，设置以毫秒为单位的 `x-delay`。

```java
package io.github.partmeai.scheduled.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Service
public class ScheduledTaskService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskService.class);
    private final StreamBridge streamBridge;

    public ScheduledTaskService(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    public void scheduleToolCall(String task, long delayMs) {
        // 发送延迟消息
        log.info("发送延迟消息，时间戳={}，延时={}ms", System.currentTimeMillis(), delayMs);
        boolean sent = streamBridge.send("delayedOutput", MessageBuilder.withPayload(task)
                .setHeader("delayMs", delayMs)
                .build());
        if (!sent) {
            throw new IllegalStateException("延迟消息发送失败");
        }
    }
}
```

### 4.6 控制器

创建控制器用于接收定时任务请求：

```java
package io.github.partmeai.scheduled.controller;

import io.github.partmeai.scheduled.service.ScheduledTaskService;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
public class ScheduleController {

    @Autowired
    private ScheduledTaskService scheduledTaskService;

    @PostMapping("/schedule/tool")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public String scheduleToolCall(@RequestBody ScheduleRequest request) {
        if (!StringUtils.hasText(request.getTask()) || request.getDelayMs() <= 0
                || request.getDelayMs() > 4294967295L) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请检查任务和延迟毫秒数");
        }
        scheduledTaskService.scheduleToolCall(
            request.getTask(),
            request.getDelayMs()
        );
        return "Task scheduled successfully";
    }

}

class ScheduleRequest {
    private String task;
    private long delayMs;

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }

    public long getDelayMs() {
        return delayMs;
    }

    public void setDelayMs(long delayMs) {
        this.delayMs = delayMs;
    }
}
```

## 五、完整示例

### 5.1 项目结构

```
spring-ai-scheduled-tools/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io/
│   │   │       └── github/
│   │   │           └── partmeai/
│   │   │               └── scheduled/
│   │   │                   ├── tool/
│   │   │                   │   └── WeatherTool.java
│   │   │                   ├── handler/
│   │   │                   │   └── DelayedMessageHandler.java
│   │   │                   ├── service/
│   │   │                   │   └── ScheduledTaskService.java
│   │   │                   ├── controller/
│   │   │                   │   └── ScheduleController.java
│   │   │                   └── SpringAiScheduledToolsApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
│           └── io/
│               └── github/
│                   └── partmeai/
│                       └── scheduled/
│                           └── SpringAiScheduledToolsApplicationTests.java
├── .gitignore
├── README.md
├── mvnw
└── mvnw.cmd
```

### 5.2 主应用类

```java
package io.github.partmeai.scheduled;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringAiScheduledToolsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiScheduledToolsApplication.class, args);
    }

}
```

## 六、测试方法

1. **启动 RabbitMQ**  确认延迟交换机插件可用，配置好 `RABBITMQ_USERNAME` 和 `RABBITMQ_PASSWORD`，启动 Ollama
   并准备好支持工具调用的聊天模型。
2. **启动应用**  运行 `SpringAiScheduledToolsApplication`，确认 `delayed-messages` 的交换机类型为 `x-delayed-message`
   ，消费组已完成绑定。
3. **创建定时任务**：
   ```bash
   curl -X POST http://localhost:8080/schedule/tool \
     -H "Content-Type: application/json" \
     -d '{"task": "查询北京明天的天气", "delayMs": 5000}'
   ```
4. **观察结果**  HTTP 202 表示发送方法已返回成功。先比较发送和接收日志的时间戳，延迟应约为 5000 毫秒，再看模型执行后的
   `toolCalled` 和 `answer`。只有 `toolCalled=true` 才说明调用了天气工具，返回的是示例中的模拟天气。模型推理还要额外花时间。
5. **检查异常情况**  把 `delayMs` 改成 0，应该返回 400。若消息立即到达，检查交换机类型和生产端的延迟表达式。若消息到达后
   `toolCalled=false`，请检查模型的工具调用能力和提示词。

## 七、最佳实践

1. **消息持久化**：重要任务要保存任务 ID、计划时间和执行状态，重启后核对未完成的任务。对通知等有副作用的操作按任务 ID
   去重，避免重复发送
2. **错误处理**：实现消息处理失败的重试机制
3. **监控**：添加监控指标，跟踪定时任务的执行情况
4. **安全**：对工具调用进行权限控制，防止恶意调用
5. **限流**：对工具调用频率进行限制，防止 API 滥用

## 八、相关资源

- [Spring AI Tools 文档](https://docs.spring.io/spring-ai/reference/api/tools.html)
- [Spring Cloud Stream 文档](https://spring.io/projects/spring-cloud-stream)
- [RabbitMQ 延迟消息插件](https://github.com/rabbitmq/rabbitmq-delayed-message-exchange)

## 九、扩展场景

1. **定时数据分析**：定时分析系统数据并生成报告
2. **定时通知**：定时发送提醒或通知
3. **定时数据同步**：定时同步外部系统数据
4. **定时健康检查**：定时检查系统健康状态
5. **定时任务调度**：集成 Quartz 等调度系统，实现更复杂的定时任务