# 36、Spring AI 增强扩展：基于 EmotiVoice 实现情感语音合成

> 基于 Spring AI 框架实现 Ollama 与 EmotiVoice 的集成，使用本地大语言模型和网易有道开源的情感文本转语音引擎，构建完整的情感语音交互应用。

---

## 一、项目概述

本项目是 Spring AI 框架下集成 Ollama 与 EmotiVoice 的示例，展示了如何在 Java/Spring Boot 应用中使用本地大语言模型 Ollama
和网易有道开源的多语言情感文本转语音引擎 EmotiVoice，构建完整的情感语音交互应用，实现文本生成和情感语音转换的端到端解决方案。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-audio-emoti

**本地路径**：[`spring-ai-ollama-audio-emoti/`](../../../spring-ai-ollama-audio-emoti/)

### 1.2 核心功能

- ✅ 本地模型：使用 Ollama 运行本地大语言模型
- ✅ 情感语音合成：使用 EmotiVoice 进行情感语音合成
- ✅ 多语言支持：支持多种语言
- ✅ 对话转情感语音（测试示例）：将 Ollama 对话直接转换为情感语音
- ✅ 离线运行：模型和依赖准备好后可在本地运行
- ✅ 声音设置：可指定音色、语速，情感控制取决于合成服务
- ✅ 音频缓存（扩展方向）：可以缓存重复文本的合成结果

---

## 二、技术栈

| 技术栈      | 版本  | 说明                |
|-------------|-------|---------------------|
| Java        | 17+   | 编程语言            |
| Spring Boot | 4.2.0 | 基础框架            |
| Spring AI   | 2.1.0 | AI 能力集成         |
| Ollama      | -     | 本地大语言模型      |
| EmotiVoice  | -     | 网易有道情感 TTS    |
| Python      | 3.7+  | EmotiVoice 运行环境 |

### 2.1 推荐情感

| 情感       | 说明         |
|------------|--------------|
| `neutral`  | 中性（默认） |
| `happy`    | 开心         |
| `sad`      | 悲伤         |
| `angry`    | 生气         |
| `surprise` | 惊讶         |

---

## 三、核心架构

### 3.1 EmotiVoice 介绍

EmotiVoice 是网易有道开源的多语言文本转语音引擎，支持情感语音合成，可以生成带有不同情感表达的语音。它提供了丰富的情感选项和声音选择，是一个优秀的情感语音合成解决方案。

### 3.2 核心特性

| 特性             | 说明                           |
|------------------|--------------------------------|
| **情感语音合成** | 支持多种情感表达               |
| **多语言支持**   | 支持多种语言                   |
| **开源免费**     | 完全开源，免费使用             |
| **丰富情感**     | 支持多种情感选择               |
| **高质量语音**   | 优秀的语音合成质量             |
| **易于部署**     | 易于部署和集成                 |
| **离线运行**     | 模型和依赖准备好后可在本地运行 |

---

### 3.3 项目结构

```
spring-ai-ollama-audio-emoti/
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
│   │   │                   ├── api/EmotiVoiceAudioApi.java
│   │   │                   └── EmotiVoiceAudioSpeechClient.java
│   │   └── resources/
│   │       └── application.properties
```

#### 3.3.1 文件说明

- `pom.xml` - Maven 依赖配置
- `SpringAiOllamaApplication.java` - Spring Boot 应用入口
- `EmotiVoiceAudioApi.java` - 语音合成接口的调用实现
- `EmotiVoiceAudioSpeechClient.java` - 封装语音合成请求和返回结果
- `application.properties` - 应用配置文件

下面的类是第 4 节手写示例中新增的，放在 `io.github.partmeai.ollama` 包下即可。

- `EmotiVoiceController.java` - 情感语音合成 API 控制器
- `ChatEmotiController.java` - 对话情感语音 API 控制器
- `EmotiVoiceService.java` - EmotiVoice 服务
- `EmotiRequest.java` - 情感语音请求 DTO

---

## 四、实现步骤

项目中的 [EmotiVoiceAudioApi](../../../spring-ai-ollama-audio-emoti/src/main/java/io/github/partmeai/ollama/api/EmotiVoiceAudioApi.java)
默认访问
`http://localhost:8000/v1/audio/speech`，[OllamaChatTest](../../../spring-ai-ollama-audio-emoti/src/test/java/io/github/partmeai/ollama/OllamaChatTest.java) 使用 `
tts-1`、`ALLOY` 和 MP3 格式。第 4.7～4.10 节我们再自己加上 `emotion`，让一个接收 `text`、`emotion`、`speed` 的服务返回
WAV。这个接口需要另外提供。

### 4.1 安装 EmotiVoice

访问 EmotiVoice 项目：https://github.com/netease-youdao/EmotiVoice

按照项目说明安装和配置，然后启动服务。

### 4.2 测试 EmotiVoice

确保 EmotiVoice 服务正在运行并可以正常访问。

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

项目的 [pom.xml](../../../spring-ai-ollama-audio-emoti/pom.xml) 中已引入以下依赖，版本由父项目统一管理。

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

项目的 [application.properties](../../../spring-ai-ollama-audio-emoti/src/main/resources/application.properties) 中配置了
Ollama。应用默认使用 8080 端口。

```properties
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.enabled=true
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}
spring.ai.ollama.embedding.enabled=true
spring.ai.ollama.embedding.options.model=${OLLAMA_EMBED_MODEL:mxbai-embed-large}

# 下面是手写示例的配置
# EmotiVoice 配置
emotivoice.api.url=http://localhost:9880
```

### 4.7 EmotiVoice 服务实现

```java
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class EmotiVoiceService {

    @Value("${emotivoice.api.url}")
    private String emotiVoiceApiUrl;

    private final RestTemplate restTemplate;

    public EmotiVoiceService() {
        this.restTemplate = new RestTemplate();
    }

    public byte[] textToSpeech(String text, String emotion) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("text", text);
        requestBody.put("emotion", emotion);
        requestBody.put("speed", 1.0);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<byte[]> response = restTemplate.exchange(
                emotiVoiceApiUrl,
                HttpMethod.POST,
                request,
                byte[].class
        );

        return response.getBody();
    }
}
```

### 4.8 情感语音请求 DTO

```java
public class EmotiRequest {
    private String text;
    private String emotion;

    public EmotiRequest() {
    }

    public EmotiRequest(String text, String emotion) {
        this.text = text;
        this.emotion = emotion;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getEmotion() {
        return emotion;
    }

    public void setEmotion(String emotion) {
        this.emotion = emotion;
    }
}
```

### 4.9 情感语音合成控制器

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmotiVoiceController {

    private final EmotiVoiceService emotiVoiceService;

    @Autowired
    public EmotiVoiceController(EmotiVoiceService emotiVoiceService) {
        this.emotiVoiceService = emotiVoiceService;
    }

    @PostMapping("/tts/emoti")
    public ResponseEntity<byte[]> generateEmotionalSpeech(@RequestBody EmotiRequest request) {
        byte[] audio = emotiVoiceService.textToSpeech(request.getText(), request.getEmotion());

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

### 4.10 对话情感语音控制器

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
public class ChatEmotiController {

    private final ChatModel chatModel;
    private final EmotiVoiceService emotiVoiceService;

    @Autowired
    public ChatEmotiController(ChatModel chatModel, EmotiVoiceService emotiVoiceService) {
        this.chatModel = chatModel;
        this.emotiVoiceService = emotiVoiceService;
    }

    @GetMapping("/chat/emoti-tts")
    public ResponseEntity<byte[]> chatAndSpeakWithEmotion(@RequestParam String message) {
        // 使用 Ollama 生成回复
        String response = chatModel.call(message);
        
        // 使用 EmotiVoice 转换为情感语音
        byte[] audio = emotiVoiceService.textToSpeech(response, "neutral");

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

项目的 [ChatController](../../../spring-ai-ollama-audio-emoti/src/main/java/io/github/partmeai/ollama/controller/ChatController.java)
提供 `/v1/generate`、`/v1/prompt` 和 `/v1/chat/completions`，`EmbeddingController` 提供 `/v1/embedding`。下面的接口和客户端示例要加上第
4 节手写的服务和控制器后才能调用。

#### 5.1.1 接口列表

| 方法   | 路径              | 说明         |
|--------|-------------------|--------------|
| `POST` | `/tts/emoti`      | 情感语音合成 |
| `GET`  | `/chat/emoti-tts` | 对话情感语音 |

#### 5.1.2 请求/响应示例

##### 情感语音合成

**请求：**

```
POST /tts/emoti
Content-Type: application/json

{
  "text": "你好，很高兴认识你！",
  "emotion": "happy"
}
```

**响应：**

```
Content-Type: audio/wav
Content-Disposition: attachment; filename="speech.wav"

[音频二进制数据]
```

##### 对话情感语音

**请求：**

```
GET /chat/emoti-tts?message=你好
```

**响应：**

```
Content-Type: audio/wav
Content-Disposition: attachment; filename="response.wav"

[音频二进制数据]
```

---

### 5.2 cURL 调用

#### 5.2.1 情感语音合成

```bash
curl -X POST "http://localhost:8080/tts/emoti" \
  -H "Content-Type: application/json" \
  -d '{
    "text": "你好，很高兴认识你！",
    "emotion": "happy"
  }' \
  --output speech.wav
```

#### 5.2.2 对话情感语音

```bash
curl -G "http://localhost:8080/chat/emoti-tts" --data-urlencode "message=你好" \
  --output response.wav
```

---

## 六、测试方法

### 6.1 编译

```bash
# 在仓库根目录打包
mvn -pl spring-ai-ollama-audio-emoti -am package
```

### 6.2 运行

```bash
java -jar spring-ai-ollama-audio-emoti/target/spring-ai-ollama-audio-emoti-1.0.0-SNAPSHOT.jar
```

---

启动应用后，另开终端测试对话接口。返回的 `generation` 字段是生成的文字。

```bash
curl -fsS -G http://localhost:8080/v1/generate --data-urlencode "message=用一句话介绍自己"
```

要试一下项目中的语音调用，可以在 IDE
里运行测试目录下 [OllamaChatTest](../../../spring-ai-ollama-audio-emoti/src/test/java/io/github/partmeai/ollama/OllamaChatTest.java)
的 `main` 方法。它单独指定了 `qwen:7b`，需要先准备好该模型。它使用 `EmotiVoiceAudioSpeechClient` 读取字节数组，需要启动兼容
`/v1/audio/speech` 的服务。

## 七、最佳实践

### 7.1 常见问题

#### Q1: EmotiVoice 支持哪些情感？

EmotiVoice 支持多种情感，包括中性、开心、悲伤、生气、惊讶等，可以根据文本内容选择合适的情感。

#### Q2: 如何选择合适的情感？

根据文本内容和应用场景选择合适的情感，例如问候语可以用开心，道歉可以用悲伤等。

#### Q3: 如何提高响应速度？

可以使用音频缓存来提高响应速度，缓存常见文本的语音结果。

---

## 八、相关资源

- **EmotiVoice 官方项目**：https://github.com/netease-youdao/EmotiVoice
- **Ollama 官方文档**：https://ollama.com/docs
- **Spring AI GitHub**：https://github.com/spring-projects/spring-ai
- **示例项目源码**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-audio-emoti

---

### 8.1 许可证

- **EmotiVoice**：Apache 2.0
- **Spring AI**：Apache 2.0
- **Ollama**：MIT
- **本项目**：Apache 2.0

EmotiVoice 采用 Apache 2.0 开源许可证。

---

### 8.2 致谢

- **感谢网易有道 EmotiVoice 团队** 提供优秀的情感文本转语音引擎
- **感谢 Spring AI 团队** 提供 AI 能力集成框架
- **感谢 Ollama 团队** 提供本地大语言模型
- **感谢开源社区** 提供丰富的技术资源
