# 37、Spring AI 增强扩展：基于 MARS5-TTS 实现高质量语音合成

> 基于 Spring AI 框架实现 Ollama 与 MARS5-TTS 的集成，使用本地大语言模型和 CAMB.AI 开源的高质量文本转语音模型，构建完整的语音交互应用。

---

## 一、项目概述

本文用 Spring AI 演示如何集成 Ollama 与 MARS5-TTS，展示了如何在 Java/Spring Boot 应用中使用本地大语言模型 Ollama 和
CAMB.AI 开源的高质量文本转语音模型 MARS5-TTS，构建完整的语音交互应用，实现文本生成和高质量语音转换的端到端解决方案。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-audio-mars5tts

**本地路径**：[`spring-ai-ollama-audio-mars5tts/`](../../../spring-ai-ollama-audio-mars5tts/)

### 1.2 核心功能

- ✅ 本地模型：使用 Ollama 运行本地大语言模型
- ✅ 高质量语音合成（扩展示例）：使用 MARS5-TTS 进行高质量语音合成
- ✅ 多语言支持：支持多种语言和声音风格
- ✅ 对话转语音（测试示例）：将 Ollama 的回复交给 ChatTTS 客户端合成语音
- ✅ 离线运行：模型和依赖准备好后可在本地运行
- ✅ 声音风格：支持多种声音风格选择
- ✅ 音频缓存（扩展方向）：可以缓存重复文本的合成结果

---

## 二、技术栈

| 技术栈      | 版本  | 说明                           |
|-------------|-------|--------------------------------|
| Java        | 17+   | 编程语言                       |
| Spring Boot | 4.2.0 | 基础框架                       |
| Spring AI   | 2.1.0 | AI 能力集成                    |
| Ollama      | -     | 本地大语言模型                 |
| ChatTTS     | -     | 当前模块使用的语音合成客户端   |
| MARS5-TTS   | -     | CAMB.AI 高质量 TTS（扩展示例） |
| Python      | 3.7+  | MARS5-TTS 运行环境             |

### 2.1 推荐模型

#### 2.1.1 Qwen3.5

这里也可以选用 Qwen3.5 系列，项目默认使用 `qwen3:0.6b`。

```bash
ollama run qwen3.5
```

---

## 三、核心架构

### 3.1 MARS5-TTS 介绍

MARS5-TTS 是 CAMB.AI 开源的高质量文本转语音模型，支持多种语言和声音风格，具有出色的语音合成质量。它提供了丰富的声音风格和高质量的语音合成能力，是一个优秀的文本转语音解决方案。

### 3.2 核心特性

| 特性           | 说明                           |
|----------------|--------------------------------|
| **高质量语音** | 出色的语音合成质量             |
| **多语言支持** | 支持多种语言                   |
| **开源免费**   | 完全开源，免费使用             |
| **多种风格**   | 支持多种声音风格               |
| **灵活配置**   | 支持多种参数配置               |
| **易于部署**   | 易于部署和集成                 |
| **离线运行**   | 模型和依赖准备好后可在本地运行 |

---

### 3.3 项目结构

```
spring-ai-ollama-audio-mars5tts/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io/
│   │   │       └── github/
│   │   │           └── partmeai/
│   │   │               └── ollama/
│   │   │                   ├── SpringAiOllamaApplication.java
│   │   │                   ├── controller/ChatController.java
│   │   │                   ├── controller/EmbeddingController.java
│   │   │                   ├── api/ChatTtsAudioApi.java
│   │   │                   └── ChatTtsAudioSpeechClient.java
│   │   └── resources/
│   │       └── application.properties
```

#### 3.3.1 文件说明

- `pom.xml` - Maven 依赖配置
- `SpringAiOllamaApplication.java` - Spring Boot 应用入口
- `ChatTtsAudioApi.java` - 语音合成接口的调用实现
- `ChatTtsAudioSpeechClient.java` - 封装语音合成请求和返回结果
- `application.properties` - 应用配置文件

下面的类是第 4 节手写示例中新增的，放在 `io.github.partmeai.ollama` 包下即可。

- `MARS5TTSController.java` - 高质量语音合成 API 控制器
- `ChatMARS5Controller.java` - 对话语音合成 API 控制器
- `MARS5TTSService.java` - MARS5-TTS 服务

---

## 四、实现步骤

这里要注意，`spring-ai-ollama-audio-mars5tts`
里的 [OllamaChatTest](../../../spring-ai-ollama-audio-mars5tts/src/test/java/io/github/partmeai/ollama/OllamaChatTest.java)
目前仍使用 `ChatTtsAudioSpeechClient`
，通过 [ChatTtsAudioApi](../../../spring-ai-ollama-audio-mars5tts/src/main/java/io/github/partmeai/ollama/api/ChatTtsAudioApi.java)
向 `http://127.0.0.1:9966/tts` 提交表单。下面我们保留 MARS5-TTS 的实验，用第 4.7～4.9 节的代码连接另外部署的语音服务。要做这个实验，服务需要能接收
`text`、`style`、`speed` 并返回 WAV。

### 4.1 安装 MARS5-TTS

访问 MARS5-TTS 项目：https://github.com/camb-ai/mars5-tts

按照项目说明安装和配置，然后启动服务。

### 4.2 测试 MARS5-TTS

确保 MARS5-TTS 服务正在运行并可以正常访问。

### 4.3 安装 Ollama

访问 Ollama 官网下载并安装：https://ollama.com/

### 4.4 拉取模型

```bash
ollama pull qwen3:0.6b
# 也可以选择其他模型，例如 llama3
# ollama pull llama3
```

---

### 4.5 依赖配置

项目的 [pom.xml](../../../spring-ai-ollama-audio-mars5tts/pom.xml) 中已引入以下依赖，版本由父项目统一管理。

```xml
<dependencies>
    <!-- For Spring AI Common -->
    <dependency>
        <groupId>com.github.partmeai</groupId>
        <artifactId>spring-ai-common</artifactId>
       <version>${revision}</version>
    </dependency>
    <!-- For Mp3 Play -->
    <dependency>
        <groupId>javazoom</groupId>
        <artifactId>jlayer</artifactId>
    </dependency>
    <!-- For Markdown -->
    <dependency>
        <groupId>org.commonmark</groupId>
        <artifactId>commonmark</artifactId>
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
        <groupId>org.springframework.retry</groupId>
        <artifactId>spring-retry</artifactId>
    </dependency>
    <!-- For Log4j2 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-log4j2</artifactId>
    </dependency>
    <!-- For Knife4j -->
    <dependency>
        <groupId>com.github.xiaoymin</groupId>
        <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
        <exclusions>
            <exclusion>
                <groupId>org.springdoc</groupId>
                <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            </exclusion>
        </exclusions>
    </dependency>
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>${springdoc.version}</version>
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
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
</dependencies>
```

### 4.6 配置文件

项目的 [application.properties](../../../spring-ai-ollama-audio-mars5tts/src/main/resources/application.properties) 中配置了
Ollama。应用默认使用 8080 端口。

```properties
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.enabled=true
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}
spring.ai.ollama.embedding.enabled=true
spring.ai.ollama.embedding.options.model=${OLLAMA_EMBED_MODEL:mxbai-embed-large}

# 下面是手写示例的配置
# MARS5-TTS 配置
mars5tts.api.url=http://localhost:7860
```

### 4.7 MARS5-TTS 服务实现

```java
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class MARS5TTSService {

    @Value("${mars5tts.api.url}")
    private String mars5ttsApiUrl;

    private final RestTemplate restTemplate;

    public MARS5TTSService() {
        this.restTemplate = new RestTemplate();
    }

    public byte[] textToSpeech(String text) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("text", text);
        requestBody.put("style", "default");
        requestBody.put("speed", 1.0);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<byte[]> response = restTemplate.exchange(
                mars5ttsApiUrl,
                HttpMethod.POST,
                request,
                byte[].class
        );

        return response.getBody();
    }
}
```

### 4.8 高质量语音合成控制器

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MARS5TTSController {

    private final MARS5TTSService mars5TTSService;

    @Autowired
    public MARS5TTSController(MARS5TTSService mars5TTSService) {
        this.mars5TTSService = mars5TTSService;
    }

    @PostMapping("/tts/mars5")
    public ResponseEntity<byte[]> generateSpeech(@RequestBody String text) {
        byte[] audio = mars5TTSService.textToSpeech(text);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("audio/wav"));
        headers.setContentDisposition(org.springframework.http.ContentDisposition.attachment()
                .filename("speech.wav").build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(audio);
    }
}
```

### 4.9 对话语音合成控制器

```java
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatMARS5Controller {

    private final ChatModel chatModel;
    private final MARS5TTSService mars5TTSService;

    @Autowired
    public ChatMARS5Controller(ChatModel chatModel, MARS5TTSService mars5TTSService) {
        this.chatModel = chatModel;
        this.mars5TTSService = mars5TTSService;
    }

    @GetMapping("/chat/mars5-tts")
    public ResponseEntity<byte[]> chatAndSpeak(@RequestParam String message) {
        // 使用 Ollama 生成回复
        String response = chatModel.call(message);
        
        // 使用 MARS5-TTS 转换为语音
        byte[] audio = mars5TTSService.textToSpeech(response);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("audio/wav"));
        headers.setContentDisposition(org.springframework.http.ContentDisposition.attachment()
                .filename("response.wav").build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(audio);
    }
}
```

---

## 五、完整示例

### 5.1 API 接口说明

项目的 [ChatController](../../../spring-ai-ollama-audio-mars5tts/src/main/java/io/github/partmeai/ollama/controller/ChatController.java)
提供 `/v1/generate`、`/v1/prompt` 和 `/v1/chat/completions`，`EmbeddingController` 提供 `/v1/embedding`。下面的接口和客户端示例要加上第
4 节手写的服务和控制器后才能调用。

#### 5.1.1 接口列表

| 方法   | 路径              | 说明           |
|--------|-------------------|----------------|
| `POST` | `/tts/mars5`      | 高质量语音合成 |
| `GET`  | `/chat/mars5-tts` | 对话语音合成   |

#### 5.1.2 请求/响应示例

##### 高质量语音合成

**请求：**

```
POST /tts/mars5
Content-Type: text/plain

你好，欢迎使用 MARS5-TTS！
```

**响应：**

```
Content-Type: audio/wav
Content-Disposition: attachment; filename="speech.wav"

[音频二进制数据]
```

##### 对话语音合成

**请求：**

```
GET /chat/mars5-tts?message=你好
```

**响应：**

```
Content-Type: audio/wav
Content-Disposition: attachment; filename="response.wav"

[音频二进制数据]
```

---

### 5.2 cURL 调用

#### 5.2.1 高质量语音合成

```bash
curl -X POST "http://localhost:8080/tts/mars5" \
  -H "Content-Type: text/plain; charset=UTF-8" \
  -d "你好，欢迎使用 MARS5-TTS！" \
  --output speech.wav
```

#### 5.2.2 对话语音合成

```bash
curl -G "http://localhost:8080/chat/mars5-tts" \
  --data-urlencode "message=你好" \
  --output response.wav
```

---

## 六、测试方法

### 6.1 编译

```bash
# 在仓库根目录打包
mvn -pl spring-ai-ollama-audio-mars5tts -am package
```

### 6.2 运行

```bash
java -jar spring-ai-ollama-audio-mars5tts/target/spring-ai-ollama-audio-mars5tts-1.0.0-SNAPSHOT.jar
```

---

启动应用后，另开终端测试对话接口。返回的 `generation` 字段是生成的文字。

```bash
curl -fsS -G http://localhost:8080/v1/generate --data-urlencode "message=用一句话介绍自己"
```

要试一下项目中的语音调用，可以在 IDE
里运行测试目录下 [OllamaChatTest](../../../spring-ai-ollama-audio-mars5tts/src/test/java/io/github/partmeai/ollama/OllamaChatTest.java)
的 `main` 方法。它单独指定了 `qwen:7b`，需要先准备好该模型。它仍调用 ChatTTS，只能用来验证已有的 ChatTTS 调用。验证 MARS5-TTS
时，请在接好第 4.7 节的服务后使用第 5.2 节的请求，再播放生成的 WAV 文件。

## 七、最佳实践

### 7.1 常见问题

#### Q1: MARS5-TTS 有什么特点？

MARS5-TTS 是 CAMB.AI 开源的高质量文本转语音模型，具有出色的语音合成质量，支持多种语言和声音风格。

#### Q2: 如何优化语音质量？

可以调整 MARS5-TTS 的参数来优化音质，如声音风格、速度等参数，也可以使用 GPU 加速来提高性能。

#### Q3: 如何提高响应速度？

可以使用音频缓存来提高响应速度，缓存常见文本的语音结果。

---

## 八、相关资源

- **MARS5-TTS 官方项目**：https://github.com/camb-ai/mars5-tts
- **Ollama 官方文档**：https://ollama.com/docs
- **Spring AI GitHub**：https://github.com/spring-projects/spring-ai
- **示例项目源码**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-audio-mars5tts

---

### 8.1 许可证

- **MARS5-TTS**：Apache 2.0
- **Spring AI**：Apache 2.0
- **Ollama**：MIT
- **本项目**：Apache 2.0

MARS5-TTS 采用 Apache 2.0 开源许可证。

---

### 8.2 致谢

- **感谢 CAMB.AI MARS5-TTS 团队** 提供优秀的高质量文本转语音模型
- **感谢 Spring AI 团队** 提供 AI 能力集成框架
- **感谢 Ollama 团队** 提供本地大语言模型
- **感谢开源社区** 提供丰富的技术资源
