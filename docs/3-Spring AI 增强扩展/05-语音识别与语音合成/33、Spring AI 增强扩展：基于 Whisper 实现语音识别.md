# 33、Spring AI 增强扩展：基于 Whisper 实现语音识别

> 基于 Spring AI 框架实现 Ollama 与 Whisper 的集成，使用本地大语言模型和 OpenAI 开源的自动语音识别模型，构建完整的语音交互应用。

---

## 一、项目概述

本项目是 Spring AI 框架下集成 Ollama 与 Whisper 的示例，展示了如何在 Java/Spring Boot 应用中使用本地大语言模型 Ollama 和
OpenAI 开源的自动语音识别（ASR）模型 Whisper，构建完整的语音交互应用，实现语音识别、文字对话的端到端解决方案。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-audio-whisper

**本地路径**：[`spring-ai-ollama-audio-whisper/`](../../../spring-ai-ollama-audio-whisper/)

### 1.2 核心功能

- ✅ 本地模型：使用 Ollama 运行本地大语言模型
- ✅ 语音识别：调用 `whisper-cli` 将不超过 10 MiB 的 WAV 音频转录为文本
- ✅ 多语言支持：支持多语言语音识别
- ✅ 语音对话（扩展示例）：语音输入 → 文字 → Ollama 对话
- ✅ 离线运行：模型和依赖准备好后可在本地运行
- ✅ 多种模型：支持多种模型大小（tiny、base、small、medium、large）
- ✅ 结果缓存（扩展方向）：可以缓存重复音频的识别结果

---

## 二、技术栈

| 技术栈      | 版本  | 说明                                             |
|-------------|-------|--------------------------------------------------|
| Java        | 17+   | 编程语言                                         |
| Spring Boot | 4.2.0 | 基础框架                                         |
| Spring AI   | 2.1.0 | AI 能力集成                                      |
| Ollama      | -     | 本地大语言模型                                   |
| whisper.cpp | -     | 使用 `whisper-cli` 调用 Whisper 模型进行语音识别 |
| Python      | 3.7+  | 可选，用于 Python 版 Whisper 示例                |

### 2.1 Whisper 模型选择

Whisper 提供多种模型大小，从快速的 tiny 模型到高精度的 large 模型：

| 模型   | 参数量 | 相对速度 | 适用场景           |
|--------|--------|----------|--------------------|
| tiny   | 39M    | 最快     | 快速识别，精度较低 |
| base   | 74M    | 快       | 一般场景           |
| small  | 244M   | 中等     | 平衡性能和精度     |
| medium | 769M   | 慢       | 高精度需求         |
| large  | 1550M  | 最慢     | 最高精度           |

---

## 三、核心架构

### 3.1 Whisper 介绍

Whisper 是 OpenAI 开源的自动语音识别（ASR）模型，支持多语言语音转文字，具有出色的语音识别质量。它支持多种语言和多种模型大小，从快速的
tiny 模型到高精度的 large 模型，可以根据需求选择合适的模型，是一个优秀的语音识别解决方案。

### 3.2 核心特性

| 特性           | 说明                           |
|----------------|--------------------------------|
| **高质量识别** | 出色的语音识别质量             |
| **多语言支持** | 支持多语言语音识别             |
| **开源免费**   | 完全开源，免费使用             |
| **多种模型**   | 支持多种模型大小               |
| **GPU 加速**   | 支持 GPU 加速                  |
| **易于部署**   | 易于部署和集成                 |
| **离线运行**   | 模型和依赖准备好后可在本地运行 |

---

### 3.3 项目结构

```
spring-ai-ollama-audio-whisper/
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
│   │   │                   └── controller/TranscriptionController.java
│   │   └── resources/
│   │       └── application.properties
```

#### 3.3.1 文件说明

- `pom.xml` - Maven 依赖配置
- `SpringAiOllamaApplication.java` - Spring Boot 应用入口
- `TranscriptionController.java` - 接收音频文件，调用本地转录程序
- `application.properties` - 应用配置文件

下面的类是第 4 节手写示例中新增的，放在 `io.github.partmeai.ollama` 包下即可。

- `WhisperController.java` - 语音识别 API 控制器
- `VoiceChatController.java` - 语音对话 API 控制器
- `MultiLanguageSTTController.java` - 多语言语音识别 API 控制器
- `WhisperService.java` - Whisper 服务

---

## 四、实现步骤

项目里，[TranscriptionController](../../../spring-ai-ollama-audio-whisper/src/main/java/io/github/partmeai/ollama/controller/TranscriptionController.java)
调用 whisper.cpp 的 `whisper-cli` 转录 WAV。想直接试一下语音识别，可以准备好可执行文件和模型后跳到第 6 节。下面第 4.1～4.4
节安装的是 Python 版 `whisper`，供第 4.9～4.12 节的手写示例使用。

### 4.1 安装 Python

如果只使用仓库的转录接口，准备好 `whisper-cli` 和对应模型文件即可。

确保安装 Python 3.7+ 版本。

### 4.2 安装 CUDA（可选，用于 GPU 加速）

```bash
# 这里检查本机 GPU 驱动。Python 示例还需要匹配 CUDA 的 PyTorch 环境。
nvidia-smi
```

### 4.3 安装 Whisper

```bash
pip install openai-whisper
```

### 4.4 测试 Whisper

```bash
whisper audio.mp3 --language Chinese --model large
```

### 4.5 安装 Ollama

访问 Ollama 官网下载并安装：https://ollama.com/

### 4.6 拉取模型

```bash
ollama pull qwen3:0.6b
# 也可以选择其他模型，例如 llama3
# ollama pull llama3
```

---

### 4.7 依赖配置

项目的 [pom.xml](../../../spring-ai-ollama-audio-whisper/pom.xml) 中已引入以下依赖，版本由父项目统一管理。

```xml
<dependencies>
    <!-- For Spring AI Common -->
    <dependency>
        <groupId>com.github.partmeai</groupId>
        <artifactId>spring-ai-common</artifactId>
       <version>${revision}</version>
    </dependency>
    <!-- For Whisper CPP -->
    <dependency>
        <groupId>io.github.ggerganov</groupId>
        <artifactId>whispercpp</artifactId>
        <version>${whispercpp.version}</version>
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

### 4.8 配置文件

项目的 [application.properties](../../../spring-ai-ollama-audio-whisper/src/main/resources/application.properties) 中配置了
Ollama。应用默认使用 8080 端口。

```properties
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.enabled=true
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}
spring.ai.ollama.embedding.enabled=true
spring.ai.ollama.embedding.options.model=${OLLAMA_EMBED_MODEL:mxbai-embed-large}

# 下面是手写示例的配置
# Whisper 配置
whisper.model=base
whisper.language=auto
```

### 4.9 Whisper 服务实现

```java
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class WhisperService {

    @Value("${whisper.model:base}")
    private String whisperModel;

    @Value("${whisper.language:auto}")
    private String defaultLanguage;

    public String transcribe(MultipartFile file) {
        return transcribe(file, defaultLanguage);
    }

    public String transcribe(MultipartFile file, String language) {
        try {
            // 保存临时文件
            Path tempFile = Files.createTempFile("whisper_", ".wav");
            Path output = tempFile.resolveSibling(tempFile.getFileName().toString().replace(".wav", ".txt"));
            try {
                try (java.io.InputStream input = file.getInputStream()) {
                    Files.copy(input, tempFile, StandardCopyOption.REPLACE_EXISTING);
                }

                // 构建 Whisper 命令
                String[] command;
                if ("auto".equals(language)) {
                    command = new String[]{
                        "whisper",
                        tempFile.toString(),
                        "--model", whisperModel,
                        "--output_format", "txt", "--output_dir", tempFile.getParent().toString()
                    };
                } else {
                    command = new String[]{
                        "whisper",
                        tempFile.toString(),
                        "--model", whisperModel,
                        "--language", language,
                        "--output_format", "txt", "--output_dir", tempFile.getParent().toString()
                    };
                }

                // 执行命令
                ProcessBuilder processBuilder = new ProcessBuilder(command);
                Process process = processBuilder.inheritIO().start();
                try {
                    if (!process.waitFor(90, java.util.concurrent.TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Whisper 转录超时");
                    }
                    if (process.exitValue() != 0) {
                        throw new IllegalStateException("Whisper 转录失败：" + process.exitValue());
                    }
                    return Files.readString(output).trim();
                } finally {
                    if (process.isAlive()) {
                        process.destroyForcibly();
                    }
                }
            } finally {
                Files.deleteIfExists(output);
                Files.deleteIfExists(tempFile);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("转录中断", e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to transcribe audio with Whisper", e);
        }
    }
}
```

### 4.10 语音识别控制器

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class WhisperController {

    private final WhisperService whisperService;

    @Autowired
    public WhisperController(WhisperService whisperService) {
        this.whisperService = whisperService;
    }

    @PostMapping("/stt/whisper")
    public String transcribeAudio(@RequestParam("file") MultipartFile file) {
        return whisperService.transcribe(file);
    }
}
```

### 4.11 语音对话控制器

```java
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class VoiceChatController {

    private final ChatModel chatModel;
    private final WhisperService whisperService;

    @Autowired
    public VoiceChatController(ChatModel chatModel, WhisperService whisperService) {
        this.chatModel = chatModel;
        this.whisperService = whisperService;
    }

    @PostMapping("/voice/chat")
    public String voiceChat(@RequestParam("file") MultipartFile file) {
        // 使用 Whisper 识别语音
        String text = whisperService.transcribe(file);
        
        // 使用 Ollama 生成回复
        return chatModel.call(text);
    }
}
```

### 4.12 多语言语音识别控制器

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class MultiLanguageSTTController {

    private final WhisperService whisperService;

    @Autowired
    public MultiLanguageSTTController(WhisperService whisperService) {
        this.whisperService = whisperService;
    }

    @PostMapping("/stt/multilang")
    public String transcribeWithLanguage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "auto") String language) {
        return whisperService.transcribe(file, language);
    }
}
```

---

## 五、完整示例

### 5.1 API 接口说明

项目已有 `POST /v1/audio/transcriptions`，接收表单字段 `file`，返回 `{"text":"识别出的文字"}`。下面的接口和客户端示例要加上第
4 节手写的服务和控制器后才能调用。

#### 5.1.1 接口列表

| 方法   | 路径             | 说明           |
|--------|------------------|----------------|
| `POST` | `/stt/whisper`   | 语音识别       |
| `POST` | `/voice/chat`    | 语音对话       |
| `POST` | `/stt/multilang` | 多语言语音识别 |

#### 5.1.2 请求/响应示例

##### 语音识别

**请求：**

```
POST /stt/whisper
Content-Type: multipart/form-data

file: [音频文件]
```

**响应：**

```
Content-Type: text/plain

你好，这是一个测试。
```

##### 语音对话

**请求：**

```
POST /voice/chat
Content-Type: multipart/form-data

file: [音频文件]
```

**响应：**

```
Content-Type: text/plain

你好！我很高兴为您服务。有什么我可以帮助您的吗？
```

##### 多语言语音识别

**请求：**

```
POST /stt/multilang?language=Chinese
Content-Type: multipart/form-data

file: [音频文件]
```

**响应：**

```
Content-Type: text/plain

你好，这是一个测试。
```

### 5.2 模型使用示例

```bash
# 使用不同模型
whisper audio.mp3 --model tiny
whisper audio.mp3 --model base
whisper audio.mp3 --model small
whisper audio.mp3 --model medium
whisper audio.mp3 --model large
```

---

### 5.3 cURL 调用

#### 5.3.1 语音识别

```bash
curl -X POST "http://localhost:8080/stt/whisper" \
  -F "file=@audio.wav"
```

#### 5.3.2 语音对话

```bash
curl -X POST "http://localhost:8080/voice/chat" \
  -F "file=@audio.wav"
```

#### 5.3.3 多语言语音识别

```bash
curl -X POST "http://localhost:8080/stt/multilang?language=Chinese" \
  -F "file=@audio.wav"
```

---

## 六、测试方法

### 6.1 编译

```bash
# 在仓库根目录打包
mvn -pl spring-ai-ollama-audio-whisper -am package
```

### 6.2 运行

把下面的路径换成本机 whisper.cpp 模型文件的实际路径。`WHISPER_CLI` 默认是 `whisper-cli`，`WHISPER_MODEL`
必须指向文件。若要上传较大音频，还要让 Spring 的 multipart 限额允许这个大小。

```bash
export WHISPER_CLI=whisper-cli
export WHISPER_MODEL=/path/to/ggml-base.bin
java -jar spring-ai-ollama-audio-whisper/target/spring-ai-ollama-audio-whisper-1.0.0-SNAPSHOT.jar \
  --spring.servlet.multipart.max-file-size=10MB \
  --spring.servlet.multipart.max-request-size=11MB
```

---

另开一个终端，上传一段 16 kHz 单声道 WAV 音频。

```bash
curl -fsS http://localhost:8080/v1/audio/transcriptions -F "file=@audio.wav"
```

控制器检查 RIFF/WAVE 文件头，音频上限为 10 MiB。格式错误返回 400，文件超限返回 413，模型文件或可执行程序不可用返回
503，转录失败或结果为空返回 422，超过 90 秒返回 504。

## 七、最佳实践

### 7.1 常见问题

#### Q1: Whisper 有哪些模型大小？

Whisper 提供多种模型大小，从快速的 tiny 模型（39M 参数）到高精度的 large 模型（1550M 参数），可以根据精度和速度需求选择合适的模型。

#### Q2: 如何选择合适的 Whisper 模型？

根据精度和速度需求选择合适的模型，一般场景可以选择 base 或 small 模型，高精度需求可以选择 medium 或 large 模型，快速识别可以选择
tiny 模型。

#### Q3: 如何提高 Whisper 的识别速度？

可以使用 GPU 加速来提高识别速度，也可以选择更小的模型来提高速度，或者缓存识别结果来提高响应速度。

---

## 八、相关资源

- **Whisper 官方项目**：https://github.com/openai/whisper
- **Whisper Hugging Face**：https://huggingface.co/openai/whisper-large-v3
- **Ollama 官方文档**：https://ollama.com/docs
- **Spring AI GitHub**：https://github.com/spring-projects/spring-ai
- **示例项目源码**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-audio-whisper

---

### 8.1 许可证

- **Whisper**：MIT
- **Spring AI**：Apache 2.0
- **Ollama**：MIT
- **本项目**：Apache 2.0

Whisper 采用 MIT 开源许可证。

---

### 8.2 致谢

- **感谢 OpenAI Whisper 团队** 提供优秀的自动语音识别模型
- **感谢 Spring AI 团队** 提供 AI 能力集成框架
- **感谢 Ollama 团队** 提供本地大语言模型
- **感谢开源社区** 提供丰富的技术资源
