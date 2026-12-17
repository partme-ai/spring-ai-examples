# 34、Spring AI 增强扩展：基于 Edge-TTS 实现语音合成

> 基于 Spring AI 框架实现 Ollama 与 Edge-TTS 的集成，使用本地大语言模型和微软 Edge 浏览器文本转语音引擎的开源实现，构建完整的语音交互应用。

---

## 一、项目概述

本项目是 Spring AI 框架下集成 Ollama 与 Edge-TTS 的示例，展示了如何在 Java/Spring Boot 应用中使用本地大语言模型 Ollama
和微软 Edge 浏览器的文本转语音引擎的开源实现 Edge-TTS，构建完整的语音交互应用，实现文本生成和高质量语音转换的端到端解决方案。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-audio-edgetts

**本地路径**：[`spring-ai-ollama-audio-edgetts/`](../../../spring-ai-ollama-audio-edgetts/)

### 1.2 核心功能

- ✅ 本地模型：使用 Ollama 运行本地大语言模型
- ✅ 文本转语音：使用 Edge-TTS 进行高质量文本转语音
- ✅ 多语言支持：支持多种语言和声音
- ✅ 对话转语音（测试示例）：将 Ollama 对话直接转换为语音
- ✅ 网络要求：合成语音时需要访问在线服务
- ✅ 多声音选择：支持多种声音和音调
- ✅ 音频缓存（扩展方向）：可以缓存重复文本的合成结果

---

## 二、技术栈

| 技术栈      | 版本  | 说明                               |
|-------------|-------|------------------------------------|
| Java        | 17+   | 编程语言                           |
| Spring Boot | 4.2.0 | 基础框架                           |
| Spring AI   | 2.1.0 | AI 能力集成                        |
| Ollama      | -     | 本地大语言模型                     |
| Edge-TTS    | -     | 微软 Edge TTS 开源实现             |
| Python      | 3.7+  | 可选，用于 Python 版 Edge-TTS 示例 |

### 2.1 推荐声音

#### 2.1.1 中文声音

| 声音                   | 说明         |
|------------------------|--------------|
| `zh-CN-XiaoxiaoNeural` | 晓晓（女声） |
| `zh-CN-YunxiNeural`    | 云希（男声） |
| `zh-CN-YunyangNeural`  | 云扬（男声） |

#### 2.1.2 英文声音

| 声音                | 说明          |
|---------------------|---------------|
| `en-US-JennyNeural` | Jenny（女声） |
| `en-US-GuyNeural`   | Guy（男声）   |

---

## 三、核心架构

### 3.1 Edge-TTS 介绍

Edge-TTS 是微软 Edge 浏览器的文本转语音引擎的开源实现，提供高质量的语音合成能力。它基于 Microsoft Azure Cognitive Services
的语音技术，支持多种语言和声音，是一个优秀的文本转语音解决方案。

### 3.2 核心特性

| 特性            | 说明                                |
|-----------------|-------------------------------------|
| **高质量语音**  | 基于微软 Azure 技术，高质量语音合成 |
| **多语言支持**  | 支持多种语言和声音                  |
| **开源免费**    | 完全开源，免费使用                  |
| **Python 实现** | 基于 Python，易于集成               |
| **多声音选择**  | 支持多种声音和音调                  |
| **MP3 格式**    | 支持 MP3 音频格式                   |
| **网络要求**    | 合成语音时需要访问在线服务          |

---

### 3.3 项目结构

```
spring-ai-ollama-audio-edgetts/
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
│   │   │                   ├── api/EdgeTtsNativeAudioApi.java
│   │   │                   ├── api/EdgeTtsAudioApi.java
│   │   │                   ├── EdgeTtsAudioSpeechClient.java
│   │   │                   └── EdgeTtsNativeAudioSpeechClient.java
│   │   └── resources/
│   │       └── application.properties
```

#### 3.3.1 文件说明

- `pom.xml` - Maven 依赖配置
- `SpringAiOllamaApplication.java` - Spring Boot 应用入口
- `EdgeTtsNativeAudioApi.java` - 语音合成接口的调用实现
- `EdgeTtsNativeAudioSpeechClient.java` - 封装语音合成请求和返回结果
- `application.properties` - 应用配置文件

下面的类是第 4 节手写示例中新增的，放在 `io.github.partmeai.ollama` 包下即可。

- `EdgeTTSController.java` - 文本转语音 API 控制器
- `ChatEdgeTTSController.java` - 对话转语音 API 控制器
- `MultiLanguageTTSController.java` - 多语言语音合成 API 控制器
- `EdgeTTSService.java` - Edge-TTS 服务

---

## 四、实现步骤

项目里有两种调用方式。[EdgeTtsNativeAudioApi](../../../spring-ai-ollama-audio-edgetts/src/main/java/io/github/partmeai/ollama/api/EdgeTtsNativeAudioApi.java)
直接执行 `edge-tts` 命令，生成带独立文件名的 MP3，`EdgeTtsAudioApi` 则向 `http://127.0.0.1:9966/tts` 发送请求。下面我们用
`ProcessBuilder` 自己实现第一种方式。

### 4.1 安装 Python

确保安装 Python 3.7+ 版本。

### 4.2 安装 Edge-TTS

```bash
pip install edge-tts
```

### 4.3 测试 Edge-TTS

```bash
edge-tts --text "Hello, this is a test" --write-media test.mp3
```

### 4.4 安装 Ollama

访问 Ollama 官网下载并安装：https://ollama.com/

### 4.5 拉取模型

```bash
ollama pull qwen3:0.6b
# 也可以选择其他模型，例如 llama3
# ollama pull llama3
```

---

### 4.6 依赖配置

项目的 [pom.xml](../../../spring-ai-ollama-audio-edgetts/pom.xml) 中已引入以下依赖，版本由父项目统一管理。

```xml
<dependencies>
    <!-- For Spring AI Common -->
    <dependency>
        <groupId>com.github.partmeai</groupId>
        <artifactId>spring-ai-common</artifactId>
       <version>${revision}</version>
    </dependency>
    <!-- For Edge TTS : https://github.com/WhiteMagic2014/tts-edge-java -->
    <dependency>
        <groupId>io.github.whitemagic2014</groupId>
        <artifactId>tts-edge-java</artifactId>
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

### 4.7 配置文件

项目的 [application.properties](../../../spring-ai-ollama-audio-edgetts/src/main/resources/application.properties) 中配置了
Ollama。应用默认使用 8080 端口。

```properties
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.enabled=true
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}
spring.ai.ollama.embedding.enabled=true
spring.ai.ollama.embedding.options.model=${OLLAMA_EMBED_MODEL:mxbai-embed-large}
```

### 4.8 Edge-TTS 服务实现

```java
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Paths;

@Service
public class EdgeTTSService {

    public byte[] textToSpeech(String text) {
        return textToSpeech(text, "zh-CN-XiaoxiaoNeural");
    }

    public byte[] textToSpeech(String text, String voice) {
        try {
            // 创建临时文件
            String tempFile = Files.createTempFile("edge-tts-", ".mp3").toString();
            try {
            
                // 构建 Edge-TTS 命令
                String[] command = {
                    "edge-tts",
                    "--text", text,
                    "--voice", voice,
                    "--write-media", tempFile
                };
            
                // 执行命令
                ProcessBuilder processBuilder = new ProcessBuilder(command);
                Process process = processBuilder.inheritIO().start();
                try {
                    if (!process.waitFor(90, java.util.concurrent.TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Edge-TTS 合成超时");
                    }
                    if (process.exitValue() != 0) {
                        throw new IllegalStateException("Edge-TTS 合成失败：" + process.exitValue());
                    }
                    return Files.readAllBytes(Paths.get(tempFile));
                } finally {
                    if (process.isAlive()) {
                        process.destroyForcibly();
                    }
                }
            } finally {
                Files.deleteIfExists(Paths.get(tempFile));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("合成中断", e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate speech with Edge-TTS", e);
        }
    }
}
```

### 4.9 文本转语音控制器

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EdgeTTSController {

    private final EdgeTTSService edgeTTSService;

    @Autowired
    public EdgeTTSController(EdgeTTSService edgeTTSService) {
        this.edgeTTSService = edgeTTSService;
    }

    @PostMapping("/tts/edge")
    public ResponseEntity<byte[]> generateSpeech(@RequestBody String text) {
        byte[] audio = edgeTTSService.textToSpeech(text);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("audio/mpeg"));
        headers.setContentDisposition(org.springframework.http.ContentDisposition.attachment()
                .filename("speech.mp3").build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(audio);
    }
}
```

### 4.10 对话转语音控制器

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
public class ChatEdgeTTSController {

    private final ChatModel chatModel;
    private final EdgeTTSService edgeTTSService;

    @Autowired
    public ChatEdgeTTSController(ChatModel chatModel, EdgeTTSService edgeTTSService) {
        this.chatModel = chatModel;
        this.edgeTTSService = edgeTTSService;
    }

    @GetMapping("/chat/edge-tts")
    public ResponseEntity<byte[]> chatAndSpeak(@RequestParam String message) {
        // 使用 Ollama 生成回复
        String response = chatModel.call(message);
        
        // 使用 Edge-TTS 转换为语音
        byte[] audio = edgeTTSService.textToSpeech(response);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("audio/mpeg"));
        headers.setContentDisposition(org.springframework.http.ContentDisposition.attachment()
                .filename("response.mp3").build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(audio);
    }
}
```

### 4.11 多语言语音合成控制器

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MultiLanguageTTSController {

    private final EdgeTTSService edgeTTSService;

    @Autowired
    public MultiLanguageTTSController(EdgeTTSService edgeTTSService) {
        this.edgeTTSService = edgeTTSService;
    }

    @PostMapping("/tts/multilang")
    public ResponseEntity<byte[]> generateSpeechWithVoice(
            @RequestParam String text,
            @RequestParam(defaultValue = "zh-CN-XiaoxiaoNeural") String voice) {
        byte[] audio = edgeTTSService.textToSpeech(text, voice);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("audio/mpeg"));
        headers.setContentDisposition(org.springframework.http.ContentDisposition.attachment()
                .filename("speech.mp3").build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(audio);
    }
}
```

---

## 五、完整示例

### 5.1 API 接口说明

项目的 [ChatController](../../../spring-ai-ollama-audio-edgetts/src/main/java/io/github/partmeai/ollama/controller/ChatController.java)
提供 `/v1/generate`、`/v1/prompt` 和 `/v1/chat/completions`，`EmbeddingController` 提供 `/v1/embedding`。下面的接口和客户端示例要加上第
4 节手写的服务和控制器后才能调用。

#### 5.1.1 接口列表

| 方法   | 路径             | 说明           |
|--------|------------------|----------------|
| `POST` | `/tts/edge`      | 文本转语音     |
| `GET`  | `/chat/edge-tts` | 对话转语音     |
| `POST` | `/tts/multilang` | 多语言语音合成 |

#### 5.1.2 请求/响应示例

##### 文本转语音

**请求：**

```
POST /tts/edge
Content-Type: text/plain

你好，欢迎使用 Edge-TTS！
```

**响应：**

```
Content-Type: audio/mpeg
Content-Disposition: attachment; filename="speech.mp3"

[音频二进制数据]
```

##### 对话转语音

**请求：**

```
GET /chat/edge-tts?message=你好
```

**响应：**

```
Content-Type: audio/mpeg
Content-Disposition: attachment; filename="response.mp3"

[音频二进制数据]
```

##### 多语言语音合成

**请求：**

```
POST /tts/multilang?text=Hello&voice=en-US-JennyNeural
```

**响应：**

```
Content-Type: audio/mpeg
Content-Disposition: attachment; filename="speech.mp3"

[音频二进制数据]
```

---

### 5.2 cURL 调用

#### 5.2.1 文本转语音

```bash
curl -X POST "http://localhost:8080/tts/edge" \
  -H "Content-Type: text/plain; charset=UTF-8" \
  -d "你好，欢迎使用 Edge-TTS！" \
  --output speech.mp3
```

#### 5.2.2 对话转语音

```bash
curl -G "http://localhost:8080/chat/edge-tts" --data-urlencode "message=你好" \
  --output response.mp3
```

#### 5.2.3 多语言语音合成

```bash
curl -X POST "http://localhost:8080/tts/multilang?text=Hello&voice=en-US-JennyNeural" \
  --output speech.mp3
```

---

## 六、测试方法

### 6.1 编译

```bash
# 在仓库根目录打包
mvn -pl spring-ai-ollama-audio-edgetts -am package
```

### 6.2 运行

```bash
java -jar spring-ai-ollama-audio-edgetts/target/spring-ai-ollama-audio-edgetts-1.0.0-SNAPSHOT.jar
```

---

启动应用后，另开终端测试对话接口。返回的 `generation` 字段是生成的文字。

```bash
curl -fsS -G http://localhost:8080/v1/generate --data-urlencode "message=用一句话介绍自己"
```

要试一下项目中的语音调用，可以在 IDE
里运行测试目录下 [OllamaChatTest](../../../spring-ai-ollama-audio-edgetts/src/test/java/io/github/partmeai/ollama/OllamaChatTest.java)
的 `main` 方法。它单独指定了 `qwen2:1.5b`，需要先准备好该模型。它使用 `EdgeTtsNativeAudioSpeechClient`，请确认启动 IDE
的环境能找到 `edge-tts` 命令，并且输出目录可写。

## 七、最佳实践

### 7.1 常见问题

#### Q1: Edge-TTS 需要什么环境？

Edge-TTS 需要 Python 3.7+ 环境，需要先安装 Python，然后通过 pip 安装 Edge-TTS。

#### Q2: 如何选择合适的声音？

Edge-TTS 支持多种语言和声音，可以根据应用场景选择合适的声音。中文推荐使用 `zh-CN-XiaoxiaoNeural`，英文推荐使用
`en-US-JennyNeural`。

#### Q3: 如何提高响应速度？

可以使用音频缓存来提高响应速度，缓存常见文本的语音结果。

---

## 八、相关资源

- **Edge-TTS 官方项目**：https://github.com/rany2/edge-tts
- **Edge-TTS 声音列表**：https://speech.microsoft.com/portal/voicegallery
- **Ollama 官方文档**：https://ollama.com/docs
- **Spring AI GitHub**：https://github.com/spring-projects/spring-ai
- **示例项目源码**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-audio-edgetts

---

### 8.1 许可证

- **Edge-TTS**：GPL 3.0
- **Spring AI**：Apache 2.0
- **Ollama**：MIT
- **本项目**：Apache 2.0

Edge-TTS 采用 GPL 3.0 开源许可证。

---

### 8.2 致谢

- **感谢 Edge-TTS 社区** 提供优秀的文本转语音实现
- **感谢 Spring AI 团队** 提供 AI 能力集成框架
- **感谢 Ollama 团队** 提供本地大语言模型
- **感谢开源社区** 提供丰富的技术资源
