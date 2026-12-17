# 38、Spring AI 增强扩展：基于 UnifiedTTS 集成多种语音合成引擎

> 基于 Spring AI 框架实现 Ollama 与 UnifiedTTS 的集成，使用本地大语言模型和统一的文本转语音框架，构建完整的语音交互应用。

---

## 一、项目概述

本项目是 Spring AI 框架下集成 Ollama 与 UnifiedTTS 的示例，展示了如何在 Java/Spring Boot 应用中使用本地大语言模型 Ollama
和统一的文本转语音框架 UnifiedTTS，灵活选择不同的 TTS 引擎，构建完整的语音交互应用，实现文本生成和语音转换的端到端解决方案。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-audio-unifiedtts

**本地路径**：[`spring-ai-ollama-audio-unifiedtts/`](../../../spring-ai-ollama-audio-unifiedtts/)

### 1.2 核心功能

- ✅ 本地模型：使用 Ollama 运行本地大语言模型
- ✅ 统一语音合成：查询可用模型和音色，调用 UnifiedTTS 后端合成语音
- ✅ 多引擎支持（扩展示例）：支持多种 TTS 引擎（ChatTTS、Edge-TTS、EmotiVoice、MARS5-TTS 等）
- ✅ 灵活切换：灵活切换不同的 TTS 引擎
- ✅ 对话转语音（测试示例）：将 Ollama 对话直接转换为语音
- ✅ 网络要求：默认连接 UnifiedTTS 在线服务，本地部署需另配后端
- ✅ 音频缓存（扩展方向）：可以缓存重复文本的合成结果

---

## 二、技术栈

| 技术栈      | 版本  | 说明                |
|-------------|-------|---------------------|
| Java        | 17+   | 编程语言            |
| Spring Boot | 4.2.0 | 基础框架            |
| Spring AI   | 2.1.0 | AI 能力集成         |
| Ollama      | -     | 本地大语言模型      |
| UnifiedTTS  | -     | 统一 TTS 框架       |
| Python      | 3.7+  | UnifiedTTS 运行环境 |

### 2.1 支持的 TTS 引擎

项目中 `TtsModel` 枚举包含 `EDGE_TTS`、`AZURE_TTS`、`COSYVOICE_V1`、`COSYVOICE_V2` 等。下表是第 4.7 节手写服务的引擎名称，需要由对应的后端实现。

| 引擎           | 说明       |
|----------------|------------|
| `chattts`      | ChatTTS    |
| `edge-tts`     | Edge-TTS   |
| `emotivoice`   | EmotiVoice |
| `mars5-tts`    | MARS5-TTS  |
| 其他自定义引擎 | 自定义引擎 |

---

## 三、核心架构

### 3.1 UnifiedTTS 介绍

UnifiedTTS 是一个统一的文本转语音框架，整合了多种 TTS 引擎，提供统一的接口，允许用户灵活选择不同的 TTS 引擎。它支持
ChatTTS、Edge-TTS、EmotiVoice、MARS5-TTS 等多种流行的 TTS 引擎，是一个灵活的文本转语音解决方案。

### 3.2 核心特性

| 特性           | 说明                                             |
|----------------|--------------------------------------------------|
| **统一接口**   | 统一的接口，多种 TTS 引擎                        |
| **多引擎支持** | 支持多种 TTS 引擎                                |
| **灵活切换**   | 灵活切换不同的 TTS 引擎                          |
| **易于集成**   | 易于部署和集成                                   |
| **开源免费**   | 完全开源，免费使用                               |
| **统一配置**   | 统一的配置管理                                   |
| **网络要求**   | 默认连接 UnifiedTTS 在线服务，本地部署需另配后端 |

---

### 3.3 项目结构

```
spring-ai-ollama-audio-unifiedtts/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io/
│   │   │       └── github/
│   │   │           └── partmeai/
│   │   │               └── ollama/
│   │   │                   ├── SpringAiOllamaApplication.java
│   │   │                   ├── api/UnifiedTtsAudioApi.java
│   │   │                   ├── autoconfigure/UnifiedTtsAudioSpeechAutoConfiguration.java
│   │   │                   └── UnifiedTtsAudioSpeechModel.java
│   │   └── resources/
│   │       └── application.properties
```

#### 3.3.1 文件说明

- `pom.xml` - Maven 依赖配置
- `SpringAiOllamaApplication.java` - Spring Boot 应用入口
- `UnifiedTtsAudioApi.java` - 语音合成接口的调用实现
- `UnifiedTtsAudioSpeechModel.java` - 封装语音合成请求和返回结果
- `application.properties` - 应用配置文件

下面的类是第 4 节手写示例中新增的，放在 `io.github.partmeai.ollama` 包下即可。

- `UnifiedTTSController.java` - 统一语音合成 API 控制器
- `MultiEngineTTSController.java` - 多引擎语音合成 API 控制器
- `ChatUnifiedTTSController.java` - 对话语音合成 API 控制器
- `UnifiedTTSService.java` - UnifiedTTS 服务
- `UnifiedTTSRequest.java` - 统一语音合成请求 DTO

---

## 四、实现步骤

项目中的 [UnifiedTtsAudioSpeechAutoConfiguration](../../../spring-ai-ollama-audio-unifiedtts/src/main/java/io/github/partmeai/ollama/autoconfigure/UnifiedTtsAudioSpeechAutoConfiguration.java)
创建
`UnifiedTtsAudioSpeechModel`。[UnifiedTtsAudioApi](../../../spring-ai-ollama-audio-unifiedtts/src/main/java/io/github/partmeai/ollama/api/UnifiedTtsAudioApi.java)
调用 `POST /v1/common/tts-sync`，返回的 `AudioFile` 包含请求 ID、音频地址和文件大小。第 4.7～4.11 节我们再手写一个多引擎服务，约定以
`text`、`engine`、`speed` 调用本地接口并取回 WAV。

### 4.1 安装 UnifiedTTS

使用项目自带的客户端时，在环境变量 `UNIFIEDTTS_API_KEY` 中配置自己的密钥。运行第 4.7 节的扩展示例时，按所用后端的说明启动本地服务。

### 4.2 测试 UnifiedTTS

确保 UnifiedTTS 服务正在运行并可以正常访问。

### 4.3 安装 Ollama

访问 Ollama 官网下载并安装：https://ollama.com/

### 4.4 拉取模型

```bash
# 第 4.11 节手写对话接口使用的模型
ollama pull qwen3:0.6b
# 也可以选择其他模型，例如 llama3
# ollama pull llama3
```

---

### 4.5 依赖配置

项目的 [pom.xml](../../../spring-ai-ollama-audio-unifiedtts/pom.xml) 中已引入以下依赖，版本由父项目统一管理。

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
    <!-- For Markdown
             unifiedtts-core
    spring-ai-autoconfigure-tts-unified
     -->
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

项目的 [application.properties](../../../spring-ai-ollama-audio-unifiedtts/src/main/resources/application.properties)
中配置了 UnifiedTTS 客户端。

```properties
spring.ai.unifiedtts.base-url=https://unifiedtts.com
spring.ai.unifiedtts.api-key=${UNIFIEDTTS_API_KEY:}
spring.ai.unifiedtts.audio.speech.options.model=edge_tts
spring.ai.unifiedtts.audio.speech.options.voice=zh-CN-XiaoxiaoNeural
spring.ai.unifiedtts.audio.speech.options.response-format=mp3
spring.ai.unifiedtts.audio.speech.options.speed=1.0
spring.ai.unifiedtts.audio.speech.options.pitch=1.0
spring.ai.unifiedtts.audio.speech.options.volume=1.0

# 下面是手写示例的配置
# Ollama 配置
spring.ai.ollama.chat.options.model=qwen3:0.6b

# UnifiedTTS 配置
unifiedtts.api.url=http://localhost:8765
```

### 4.7 UnifiedTTS 服务实现

```java
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class UnifiedTTSService {

    @Value("${unifiedtts.api.url}")
    private String unifiedttsApiUrl;

    private final RestTemplate restTemplate;

    public UnifiedTTSService() {
        this.restTemplate = new RestTemplate();
    }

    public byte[] textToSpeech(String text, String engine) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("text", text);
        requestBody.put("engine", engine);
        requestBody.put("speed", 1.0);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<byte[]> response = restTemplate.exchange(
                unifiedttsApiUrl,
                HttpMethod.POST,
                request,
                byte[].class
        );

        return response.getBody();
    }
}
```

### 4.8 统一语音合成请求 DTO

```java
public class UnifiedTTSRequest {
    private String text;
    private String engine;

    public UnifiedTTSRequest() {
    }

    public UnifiedTTSRequest(String text, String engine) {
        this.text = text;
        this.engine = engine;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getEngine() {
        return engine;
    }

    public void setEngine(String engine) {
        this.engine = engine;
    }
}
```

### 4.9 统一语音合成控制器

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UnifiedTTSController {

    private final UnifiedTTSService unifiedTTSService;

    @Autowired
    public UnifiedTTSController(UnifiedTTSService unifiedTTSService) {
        this.unifiedTTSService = unifiedTTSService;
    }

    @PostMapping("/tts/unified")
    public ResponseEntity<byte[]> generateSpeech(@RequestBody UnifiedTTSRequest request) {
        byte[] audio = unifiedTTSService.textToSpeech(request.getText(), request.getEngine());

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

### 4.10 多引擎语音合成控制器

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MultiEngineTTSController {

    private final UnifiedTTSService unifiedTTSService;

    @Autowired
    public MultiEngineTTSController(UnifiedTTSService unifiedTTSService) {
        this.unifiedTTSService = unifiedTTSService;
    }

    @PostMapping("/tts/multi-engine")
    public ResponseEntity<byte[]> generateSpeechWithEngine(
            @RequestParam String text,
            @RequestParam(defaultValue = "chattts") String engine) {
        byte[] audio = unifiedTTSService.textToSpeech(text, engine);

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

### 4.11 对话语音合成控制器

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
public class ChatUnifiedTTSController {

    private final ChatModel chatModel;
    private final UnifiedTTSService unifiedTTSService;

    @Autowired
    public ChatUnifiedTTSController(ChatModel chatModel, UnifiedTTSService unifiedTTSService) {
        this.chatModel = chatModel;
        this.unifiedTTSService = unifiedTTSService;
    }

    @GetMapping("/chat/unified-tts")
    public ResponseEntity<byte[]> chatAndSpeak(@RequestParam String message) {
        // 使用 Ollama 生成回复
        String response = chatModel.call(message);
        
        // 使用 UnifiedTTS 转换为语音
        byte[] audio = unifiedTTSService.textToSpeech(response, "chattts");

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

这个模块提供 `UnifiedTtsAudioSpeechModel`，没有内置的语音合成控制器。下面的接口和客户端示例要加上第 4 节手写的服务和控制器后才能调用。

#### 5.1.1 接口列表

| 方法   | 路径                | 说明           |
|--------|---------------------|----------------|
| `POST` | `/tts/unified`      | 统一语音合成   |
| `POST` | `/tts/multi-engine` | 多引擎语音合成 |
| `GET`  | `/chat/unified-tts` | 对话语音合成   |

#### 5.1.2 请求/响应示例

##### 统一语音合成

**请求：**

```
POST /tts/unified
Content-Type: application/json

{
  "text": "你好，欢迎使用 UnifiedTTS！",
  "engine": "chattts"
}
```

**响应：**

```
Content-Type: audio/wav
Content-Disposition: attachment; filename="speech.wav"

[音频二进制数据]
```

##### 多引擎语音合成

**请求：**

```
POST /tts/multi-engine?text=Hello&engine=edge-tts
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
GET /chat/unified-tts?message=你好
```

**响应：**

```
Content-Type: audio/wav
Content-Disposition: attachment; filename="response.wav"

[音频二进制数据]
```

---

### 5.2 cURL 调用

#### 5.2.1 统一语音合成

```bash
curl -X POST "http://localhost:8080/tts/unified" \
  -H "Content-Type: application/json" \
  -d '{
    "text": "你好，欢迎使用 UnifiedTTS！",
    "engine": "chattts"
  }' \
  --output speech.wav
```

#### 5.2.2 多引擎语音合成

```bash
curl -X POST "http://localhost:8080/tts/multi-engine?text=Hello&engine=edge-tts" \
  --output speech.wav
```

#### 5.2.3 对话语音合成

```bash
curl -G "http://localhost:8080/chat/unified-tts" --data-urlencode "message=你好" \
  --output response.wav
```

---

## 六、测试方法

### 6.1 编译

项目的 [SpringAiOllamaApplicationTests](../../../spring-ai-ollama-audio-unifiedtts/src/test/java/io/github/partmeai/ollama/SpringAiOllamaApplicationTests.java)
在本机启动临时 HTTP 服务，检查 `hello world` 是否发送成功，并断言音频地址为 `/hello.wav`、文件大小为
128。[OllamaUnifiedTtsTest](../../../spring-ai-ollama-audio-unifiedtts/src/test/java/io/github/partmeai/ollama/OllamaUnifiedTtsTest.java)
还用模拟对象检查了响应信息。这两项测试都不会生成可播放的语音。

```bash
# 在仓库根目录打包
mvn -pl spring-ai-ollama-audio-unifiedtts -am package
```

### 6.2 运行

```bash
java -jar spring-ai-ollama-audio-unifiedtts/target/spring-ai-ollama-audio-unifiedtts-1.0.0-SNAPSHOT.jar
```

---

使用真实服务时，可以在 Spring 管理的类中注入 `UnifiedTtsAudioSpeechModel`，像测试中一样调用。先设置 `UNIFIEDTTS_API_KEY`
，确认服务可用并了解调用费用。

```java
import io.github.partmeai.ollama.UnifiedTtsAudioSpeechModel;
import org.springframework.stereotype.Service;

@Service
public class SpeechExample {
    private final UnifiedTtsAudioSpeechModel model;

    public SpeechExample(UnifiedTtsAudioSpeechModel model) {
        this.model = model;
    }

    public String synthesize(String text) {
        return model.call(text).audioUrl();
    }
}
```

## 七、最佳实践

### 7.1 常见问题

#### Q1: UnifiedTTS 支持哪些 TTS 引擎？

UnifiedTTS 支持多种 TTS 引擎，包括 ChatTTS、Edge-TTS、EmotiVoice、MARS5-TTS 等，可以根据应用需求灵活选择合适的 TTS 引擎。

#### Q2: 如何选择合适的 TTS 引擎？

根据应用需求选择合适的 TTS 引擎，例如需要情感表达可以选择 EmotiVoice，需要高质量语音可以选择 MARS5-TTS，需要多语言支持可以选择
Edge-TTS。

#### Q3: 如何提高响应速度？

可以使用音频缓存来提高响应速度，缓存常见文本的语音结果，监控不同引擎的语音质量和性能。

---

## 八、相关资源

- **UnifiedTTS 官方网站**：https://unifiedtts.com/
- **Ollama 官方文档**：https://ollama.com/docs
- **Spring AI GitHub**：https://github.com/spring-projects/spring-ai
- **示例项目源码**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-audio-unifiedtts

---

### 8.1 许可证

- **UnifiedTTS**：Apache 2.0
- **Spring AI**：Apache 2.0
- **Ollama**：MIT
- **本项目**：Apache 2.0

UnifiedTTS 采用 Apache 2.0 开源许可证。

---

### 8.2 致谢

- **感谢 UnifiedTTS 社区** 提供优秀的统一文本转语音框架
- **感谢 Spring AI 团队** 提供 AI 能力集成框架
- **感谢 Ollama 团队** 提供本地大语言模型
- **感谢开源社区** 提供丰富的技术资源
