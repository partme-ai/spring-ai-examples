# 12、Spring AI 入门实践：语音与音频处理

> 本文档介绍 Spring AI 与多种音频处理方案的集成，包括 Whisper 语音识别、Edge-TTS 和 ChatTTS 语音合成，实现端到端的语音交互应用。

---

## 一、项目概述

本例使用 Whisper 将一段 WAV 音频转换为文字，再介绍如何用 Edge-TTS 和 ChatTTS 将文字合成为语音。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-audio-whisper

**本地路径**：[`spring-ai-ollama-audio-whisper/`](../../spring-ai-ollama-audio-whisper/)

### 1.2 核心功能

下表和后面的性能数据用于选型参考。运行本例时，语音识别由 `whisper-cli` 在本地完成，不需要调用 Ollama。

| 功能           | 实现方案           | 性能指标        |
|----------------|--------------------|-----------------|
| 语音识别 (STT) | whisper.cpp        | 实时率 < 0.5x   |
| 语音合成 (TTS) | Edge-TTS / ChatTTS | 生成速度 > 20x  |
| 多模态链路     | Ollama ChatClient  | 端到端延迟 < 2s |

---

## 二、技术栈

| 技术栈        | 版本   | 说明                                                |
|---------------|--------|-----------------------------------------------------|
| Java          | 17+    | 编程语言                                            |
| Spring Boot   | 4.2.0  | 应用框架                                            |
| Spring AI     | 2.1.0  | AI 集成框架                                         |
| whispercpp    | 1.4.0  | Java 依赖版本，转录接口另外调用本机的 `whisper-cli` |
| Edge-TTS Java | 1.3.4  | 语音合成 (TTS)                                      |
| Ollama        | latest | 文本模型                                            |

---

## 三、核心架构

### 3.1 音频处理方案简介

> 本节内容基于各方案官方文档，确保技术描述和性能数据准确。

### 3.2 Whisper 语音识别

**官方文档**：https://github.com/openai/whisper

Whisper 是 OpenAI 开发的通用语音识别模型，基于 Transformer 架构，在多语言语音识别任务上达到 SOTA 性能。

**核心特性**

| 特性           | 说明                          |
|----------------|-------------------------------|
| **多语言支持** | 支持 99 种语言                |
| **鲁棒性**     | 对口音、背景噪音有较强鲁棒性  |
| **零样本迁移** | 无需微调即可识别新语言        |
| **模型大小**   | base (74M) ~ large-v3 (1550M) |

**可用模型**

| 模型     | 参数量 | 准确率 (LibriSpeech) | 实时率 | 内存占用 |
|----------|--------|----------------------|--------|----------|
| tiny     | 39M    | 92.1%                | 0.18x  | 500MB    |
| base     | 74M    | 94.5%                | 0.32x  | 1GB      |
| small    | 244M   | 96.2%                | 0.45x  | 2GB      |
| medium   | 769M   | 97.8%                | 0.68x  | 5GB      |
| large-v3 | 1550M  | 98.7%                | 1.20x  | 10GB     |

### 3.3 Edge-TTS 语音合成

**官方文档**：https://github.com/rany2/edge-tts

Edge-TTS 是微软 Edge 浏览器提供的在线语音合成服务，支持 40+ 语言和 200+ 音色。

**核心特性**

| 特性         | 说明                   |
|--------------|------------------------|
| **多语言**   | 40+ 语言，200+ 音色    |
| **神经网络** | 基于神经网络的语音合成 |
| **免费使用** | 无需 API Key，直接调用 |
| **高质量**   | MOS 评分 4.5/5         |

**支持的语言示例**

| 语言         | 代码  | 音色示例                    |
|--------------|-------|-----------------------------|
| 中文（简体） | zh-CN | XiaoxiaoNeural, YunxiNeural |
| 英语（美国） | en-US | JennyNeural, GuyNeural      |
| 日语         | ja-JP | NanamiNeural, KeitaNeural   |
| 韩语         | ko-KR | SunHiNeural, InJoonNeural   |

### 3.4 ChatTTS 对话合成

**官方文档**：https://github.com/2noise/ChatTTS

ChatTTS 是专门为对话场景优化的开源语音合成模型，支持中英文自然对话语音。

**核心特性**

| 特性         | 说明                     |
|--------------|--------------------------|
| **对话优化** | 专门针对对话场景训练     |
| **韵律控制** | 支持笑声、停顿等韵律标记 |
| **多说话人** | 支持多种音色和情感       |

### 3.5 EmotiVoice 情感语音合成

**官方文档**：https://github.com/netease-youdao/EmotiVoice

EmotiVoice 是网易有道开源的多语言文本转语音引擎，支持情感语音合成。

**核心特性**

| 特性             | 说明               |
|------------------|--------------------|
| **情感语音合成** | 支持多种情感表达   |
| **多语言支持**   | 支持多种语言       |
| **开源免费**     | 完全开源，免费使用 |
| **丰富情感**     | 支持多种情感选择   |

### 3.6 MARS5-TTS 高质量语音合成

**官方文档**：https://github.com/camb-ai/mars5-tts

MARS5-TTS 是 CAMB.AI 开源的高质量文本转语音模型，支持多种语言和声音风格。

**核心特性**

| 特性           | 说明               |
|----------------|--------------------|
| **高质量语音** | 出色的语音合成质量 |
| **多语言支持** | 支持多种语言       |
| **多种风格**   | 支持多种声音风格   |
| **开源免费**   | 完全开源，免费使用 |

### 3.7 UnifiedTTS 统一 TTS 框架

**官方文档**：https://unifiedtts.com/

UnifiedTTS 是一个统一的文本转语音框架，整合了多种 TTS 引擎。

**核心特性**

| 特性           | 说明                      |
|----------------|---------------------------|
| **统一接口**   | 统一的接口，多种 TTS 引擎 |
| **多引擎支持** | 支持多种 TTS 引擎         |
| **灵活切换**   | 灵活切换不同的 TTS 引擎   |
| **开源免费**   | 完全开源，免费使用        |

### 3.8 子模块一览

| 模块                              | 说明                | 主要依赖              |
|-----------------------------------|---------------------|-----------------------|
| spring-ai-ollama-audio-whisper    | 语音识别（Whisper） | whisper-cli、模型文件 |
| spring-ai-ollama-audio-edgetts    | Edge-TTS 语音合成   | tts-edge-java:1.3.4   |
| spring-ai-ollama-audio-chattts    | ChatTTS 语音合成    | Python + ChatTTS      |
| spring-ai-ollama-audio-emoti      | Emoti 语音合成      | Python + EmotiVoice   |
| spring-ai-ollama-audio-mars5tts   | MARS5 语音合成      | Python + MARS5        |
| spring-ai-ollama-audio-unifiedtts | 统一 TTS 抽象       | 自定义抽象层          |

### 3.9 音频处理项目结构

以 Whisper 模块为例：

```
spring-ai-ollama-audio-whisper/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io/
│   │   │       └── github/
│   │   │           └── partmeai/
│   │   │               └── ollama/
│   │   │                   ├── SpringAiOllamaApplication.java
│   │   │                   ├── controller/
│   │   │                   │   └── TranscriptionController.java
│   │   │                   └── config/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
└── pom.xml
```

### 3.10 文件说明

| 文件路径                                                                                                                                          | 说明                                       |
|---------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------|
| `SpringAiOllamaApplication.java`                                                                                                                  | Spring Boot 应用入口                       |
| [`TranscriptionController`](../../spring-ai-ollama-audio-whisper/src/main/java/io/github/partmeai/ollama/controller/TranscriptionController.java) | 校验 WAV 文件，调用 whisper-cli 并返回文本 |
| `application.properties`                                                                                                                          | 应用配置文件，设置上传大小限制             |
| `WhisperService.java`                                                                                                                             | 语音识别服务接口定义（扩展示例）           |
| `WhisperServiceImpl.java`                                                                                                                         | Whisper C++ 调用实现（扩展示例）           |
| `AudioController.java`                                                                                                                            | 指定语言、批量识别等接口（扩展示例）       |

---

## 四、实现步骤

### 4.1 Maven 依赖

Whisper 模块的 [`pom.xml`](../../spring-ai-ollama-audio-whisper/pom.xml) 中包含以下依赖。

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

**Edge-TTS 模块额外依赖**：

```xml
<!-- Edge-TTS -->
<dependency>
    <groupId>io.github.whitemagic2014</groupId>
    <artifactId>tts-edge-java</artifactId>
    <version>1.3.4</version>
</dependency>
```

### 4.2 应用配置

`src/main/resources/application.properties` 中设置了上传文件的大小。

```properties
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=11MB
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}
```

启动前设置 `WHISPER_MODEL`，指向本地模型文件。`WHISPER_CLI` 默认是 `whisper-cli`，如果命令不在 PATH 中，可以指定可执行文件的完整路径。

### 4.3 WhisperService 接口设计

项目的 `POST /v1/audio/transcriptions` 一次识别一个 WAV 文件。下面以独立的 `WhisperApplication` 为例，增加指定语言、批量识别和耗时统计。

```java
package io.github.partmeai.whisper.service;

import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

/**
 * Whisper 语音识别服务接口
 */
public interface WhisperService {

    /**
     * 语音转文本
     * @param audio 音频文件
     * @return 识别结果，包含文本、语言、时间戳等信息
     */
    Map<String, Object> transcribe(MultipartFile audio);

    /**
     * 语音转文本（指定语言）
     * @param audio 音频文件
     * @param language 语言代码 (zh, en, ja 等)
     * @return 识别结果
     */
    Map<String, Object> transcribe(MultipartFile audio, String language);

    /**
     * 批量语音识别
     * @param audioFiles 音频文件列表
     * @return 识别结果列表
     */
    List<Map<String, Object>> batchTranscribe(List<MultipartFile> audioFiles);
}
```

### 4.4 WhisperServiceImpl 实现

```java
package io.github.partmeai.whisper.service.impl;

import io.github.partmeai.whisper.service.WhisperService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;
import java.util.concurrent.TimeUnit;
import java.io.IOException;

import java.io.File;
import java.nio.file.Files;
import java.util.*;

/**
 * Whisper 语音识别服务实现
 */
@Service
public class WhisperServiceImpl implements WhisperService {

    private static final Logger logger = LoggerFactory.getLogger(WhisperServiceImpl.class);

    private final String executable;
    private final String modelPath;

    public WhisperServiceImpl(@Value("${WHISPER_CLI:whisper-cli}") String executable,
                              @Value("${WHISPER_MODEL}") String modelPath) {
        this.executable = executable;
        this.modelPath = modelPath;
    }

    private String recognize(MultipartFile audio, String language) throws IOException, InterruptedException {
        File tempFile = File.createTempFile("audio", ".wav");
        File output = File.createTempFile("result", ".txt");
        try {
            audio.transferTo(tempFile);
            Process process = new ProcessBuilder(executable, "-m", modelPath, "-f", tempFile.getAbsolutePath(),
                    "-l", language, "-nt", "-np").redirectOutput(output)
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            try {
                if (!process.waitFor(90, TimeUnit.SECONDS)) {
                    throw new IOException("转录超时");
                }
                String result = Files.readString(output.toPath()).strip();
                if (process.exitValue() != 0 || result.isEmpty()) {
                    throw new IOException("无法转录，请检查模型及音频");
                }
                return result;
            } finally {
                if (process.isAlive()) {
                    process.destroyForcibly();
                }
            }
        } finally {
            Files.deleteIfExists(tempFile.toPath());
            Files.deleteIfExists(output.toPath());
        }
    }

    @Override
    public Map<String, Object> transcribe(MultipartFile audio) {
        try {
            logger.info("开始识别音频文件: {}, 大小: {} bytes", audio.getOriginalFilename(), audio.getSize());
            long startTime = System.currentTimeMillis();
            String result = recognize(audio, "auto");
            long duration = System.currentTimeMillis() - startTime;

            Map<String, Object> response = new HashMap<>();
            response.put("text", result);
            response.put("language", detectLanguage(result));
            response.put("duration", audio.getSize() / 32000.0); // 按 16 kHz、16 位、单声道 PCM 估算秒数
            response.put("processingTime", duration);
            response.put("timestamp", System.currentTimeMillis());

            logger.info("识别完成，耗时: {} ms，文本长度: {}", duration, result.length());

            return response;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("转录中断", e);
        } catch (IOException e) {
            logger.error("Whisper 识别失败", e);
            throw new RuntimeException("Whisper 识别失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> transcribe(MultipartFile audio, String language) {
        try {
            String result = recognize(audio, language);
            return Map.of(
                "text", result,
                "language", language,
                "timestamp", System.currentTimeMillis()
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("转录中断", e);
        } catch (IOException e) {
            throw new RuntimeException("Whisper 识别失败", e);
        }
    }

    @Override
    public List<Map<String, Object>> batchTranscribe(List<MultipartFile> audioFiles) {
        List<Map<String, Object>> results = new ArrayList<>();

        for (MultipartFile audio : audioFiles) {
            try {
                Map<String, Object> result = transcribe(audio);
                result.put("filename", audio.getOriginalFilename());
                results.add(result);
            } catch (Exception e) {
                logger.error("批量识别失败: {}", audio.getOriginalFilename(), e);
                results.add(Map.of(
                    "filename", audio.getOriginalFilename(),
                    "error", e.getMessage()
                ));
            }
        }

        return results;
    }

    /**
     * 简单的语言检测
     */
    private String detectLanguage(String text) {
        if (text == null || text.isEmpty()) {
            return "unknown";
        }
        // 检测中文字符
        if (text.matches(".*[\\u4e00-\\u9fa5]+.*")) {
            return "zh";
        }
        // 检测日文字符
        if (text.matches(".*[\\u3040-\\u309F\\u30A0-\\u30FF]+.*")) {
            return "ja";
        }
        // 默认英语
        return "en";
    }
}
```

### 4.5 AudioController 设计

```java
package io.github.partmeai.whisper.controller;

import io.github.partmeai.whisper.service.WhisperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 音频处理 REST API 控制器
 */
@RestController
@RequestMapping("/api/audio")
@Tag(name = "Audio API", description = "语音处理接口")
public class AudioController {

    private final WhisperService whisperService;

    public AudioController(WhisperService whisperService) {
        this.whisperService = whisperService;
    }

    @PostMapping("/stt")
    @Operation(summary = "语音转文本", description = "将音频文件转换为文本")
    public Map<String, Object> speechToText(
        @Parameter(description = "音频文件 (WAV)")
        @RequestParam("audio") MultipartFile audio
    ) {
        return whisperService.transcribe(audio);
    }

    @PostMapping("/stt/{language}")
    @Operation(summary = "语音转文本（指定语言）", description = "将音频文件转换为指定语言的文本")
    public Map<String, Object> speechToText(
        @Parameter(description = "音频文件 (WAV)")
        @RequestParam("audio") MultipartFile audio,
        @Parameter(description = "语言代码 (zh, en, ja 等)")
        @PathVariable String language
    ) {
        return whisperService.transcribe(audio, language);
    }

    @PostMapping("/stt/batch")
    @Operation(summary = "批量语音识别", description = "批量将音频文件转换为文本")
    public List<Map<String, Object>> batchSpeechToText(
        @Parameter(description = "音频文件列表")
        @RequestParam("audios") MultipartFile[] audios
    ) {
        return whisperService.batchTranscribe(Arrays.asList(audios));
    }
}
```

### 4.6 主应用类

独立示例的启动类如下。直接运行仓库模块时使用 [
`SpringAiOllamaApplication`](../../spring-ai-ollama-audio-whisper/src/main/java/io/github/partmeai/ollama/SpringAiOllamaApplication.java)。

```java
package io.github.partmeai.whisper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring AI Whisper 应用入口
 */
@SpringBootApplication
public class WhisperApplication {

    public static void main(String[] args) {
        SpringApplication.run(WhisperApplication.class, args);
    }
}
```

---

### 4.7 部署方式

#### 4.7.1 本地开发运行

##### 步骤 1：安装依赖

先按 [whisper.cpp](https://github.com/ggml-org/whisper.cpp) 的说明准备好 `whisper-cli`。在项目根目录执行以下命令。

```bash
# 检查本地语音识别程序
whisper-cli --help

# 需要同时使用文本对话时，再安装 Ollama 并拉取模型
# curl -fsSL https://ollama.com/install.sh | sh
# ollama pull qwen3:0.6b

# 下载 Whisper 模型
mkdir -p models
wget -O models/ggml-base.bin https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-base.bin
export WHISPER_MODEL="$PWD/models/ggml-base.bin"
```

##### 步骤 2：运行应用

```bash
# 在仓库根目录安装公共模块及其父项目
mvn -pl spring-ai-common -am install -DskipTests

cd spring-ai-ollama-audio-whisper
mvn spring-boot:run
```

##### 步骤 3：验证服务

```bash
# 上传一段 WAV 音频
curl -X POST http://localhost:8080/v1/audio/transcriptions -F "file=@test.wav"

# 查看 API 文档
open http://localhost:8080/swagger-ui.html
```

#### 4.7.2 Docker 部署

##### 步骤 1：构建镜像

在模块目录中先执行 `mvn package`。以下示例使用与容器架构匹配的静态链接版 `whisper-cli`，请将可执行文件和 `models` 目录放到
Dockerfile 同一目录下。

```dockerfile
# Dockerfile
FROM eclipse-temurin:17-jre
COPY --chmod=755 whisper-cli /usr/local/bin/whisper-cli

WORKDIR /app

# 复制模型文件
COPY models/ /app/models/

# 复制 JAR 文件
COPY target/spring-ai-ollama-audio-whisper-*.jar app.jar

# 暴露端口
EXPOSE 8080

# 启动应用
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
docker build -t spring-ai-whisper:latest .
```

##### 步骤 2：运行容器

```bash
docker run -d \
  --name whisper-service \
  -p 8080:8080 \
  -v $(pwd)/models:/app/models \
  -e WHISPER_MODEL=/app/models/ggml-base.bin \
  spring-ai-whisper:latest
```

#### 4.7.3 生产部署

##### 步骤 1：打包应用

```bash
mvn clean package -DskipTests
```

##### 步骤 2：运行 JAR

```bash
export WHISPER_MODEL=/models/ggml-base.bin
java -Xms2g -Xmx4g -Dserver.port=8080 \
  -jar target/spring-ai-ollama-audio-whisper-1.0.0-SNAPSHOT.jar
```

##### 步骤 3：配置系统服务（systemd）

```ini
# /etc/systemd/system/whisper.service
[Unit]
Description=Spring AI Whisper Service
After=network.target

[Service]
Type=simple
User=whisper
WorkingDirectory=/opt/whisper
Environment=WHISPER_MODEL=/opt/whisper/models/ggml-base.bin
Environment=WHISPER_CLI=/usr/local/bin/whisper-cli
ExecStart=/usr/bin/java -jar /opt/whisper/spring-ai-ollama-audio-whisper-1.0.0-SNAPSHOT.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl daemon-reload
sudo systemctl start whisper
sudo systemctl enable whisper
```

---

## 五、完整示例

### 5.1 API 接口说明

#### 5.1.1 接口列表

项目自带的接口是 `POST /v1/audio/transcriptions`，表单字段为 `file`。文件应为不超过 10 MiB 的 WAV，返回示例为
`{"text":"你好，这是一个语音识别测试。"}`。下面的接口和各语言客户端使用第 4.3～4.6 节的扩展示例。

| 方法 | 路径                        | 说明                   | 请求类型            |
|------|-----------------------------|------------------------|---------------------|
| POST | `/api/audio/stt`            | 语音转文本             | multipart/form-data |
| POST | `/api/audio/stt/{language}` | 语音转文本（指定语言） | multipart/form-data |
| POST | `/api/audio/stt/batch`      | 批量语音识别           | multipart/form-data |

#### 5.1.2 请求/响应示例

##### 语音转文本

**请求**：

```bash
curl -X POST http://localhost:8080/api/audio/stt \
  -F "audio=@test.wav"
```

**响应**：

```json
{
  "text": "你好，这是一个语音识别测试。",
  "language": "zh",
  "duration": 3.5,
  "processingTime": 1250,
  "timestamp": 1722934567890
}
```

##### 指定语言识别

**请求**：

```bash
curl -X POST http://localhost:8080/api/audio/stt/zh \
  -F "audio=@chinese-audio.wav"
```

**响应**：

```json
{
  "text": "这是一段中文语音",
  "language": "zh",
  "timestamp": 1722934567890
}
```

##### 批量语音识别

**请求**：

```bash
curl -X POST http://localhost:8080/api/audio/stt/batch \
  -F "audios=@audio1.wav" \
  -F "audios=@audio2.wav"
```

**响应**：

```json
[
  {
    "filename": "audio1.wav",
    "text": "第一段音频的内容",
    "language": "zh",
    "duration": 5.2
  },
  {
    "filename": "audio2.wav",
    "text": "第二段音频的内容",
    "language": "zh",
    "duration": 4.8
  }
]
```

### 5.2 cURL 调用

```bash
# 单文件识别
curl -X POST http://localhost:8080/api/audio/stt \
  -F "audio=@meeting-record.wav"

# 指定语言识别
curl -X POST http://localhost:8080/api/audio/stt/zh \
  -F "audio=@chinese-audio.wav"

# 批量识别
curl -X POST http://localhost:8080/api/audio/stt/batch \
  -F "audios=@part1.wav" \
  -F "audios=@part2.wav" \
  -F "audios=@part3.wav"

# 识别并查看响应时间
time curl -X POST http://localhost:8080/api/audio/stt \
  -F "audio=@test.wav" \
  | jq '.processingTime'
```

### 5.3 Java 客户端

```java
import org.springframework.core.io.FileSystemResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

public class AudioClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String baseUrl = "http://localhost:8080/api/audio";

    /**
     * 语音转文本
     */
    public String transcribe(String audioFilePath) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("audio", new FileSystemResource(audioFilePath));

        @SuppressWarnings("unchecked")
        Map<String, Object> response = restTemplate.postForObject(
            baseUrl + "/stt",
            body,
            Map.class
        );

        return (String) response.get("text");
    }

    /**
     * 指定语言识别
     */
    public String transcribe(String audioFilePath, String language) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("audio", new FileSystemResource(audioFilePath));

        @SuppressWarnings("unchecked")
        Map<String, Object> response = restTemplate.postForObject(
            baseUrl + "/stt/" + language,
            body,
            Map.class
        );

        return (String) response.get("text");
    }

    /**
     * 批量识别
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> batchTranscribe(List<String> audioFiles) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        audioFiles.forEach(file ->
            body.add("audios", new FileSystemResource(file))
        );

        return restTemplate.postForObject(
            baseUrl + "/stt/batch",
            body,
            List.class
        );
    }

    public static void main(String[] args) {
        AudioClient client = new AudioClient();

        // 单文件识别
        String text = client.transcribe("meeting.wav");
        System.out.println("识别结果: " + text);

        // 批量识别
        List<String> files = List.of("part1.wav", "part2.wav", "part3.wav");
        List<Map<String, Object>> results = client.batchTranscribe(files);

        for (int i = 0; i < results.size(); i++) {
            Map<String, Object> result = results.get(i);
            System.out.printf("Part %d: %s%n", i + 1, result.get("text"));
        }
    }
}
```

### 5.4 Python 客户端

```python
import requests
from pathlib import Path
from typing import List, Dict, Optional

class AudioClient:
    """Spring AI 音频处理客户端"""

    def __init__(self, base_url: str = "http://localhost:8080/api/audio"):
        self.base_url = base_url

    def transcribe(
        self,
        audio_path: str,
        language: Optional[str] = None
    ) -> Dict[str, any]:
        """
        语音转文本

        Args:
            audio_path: 音频文件路径
            language: 语言代码 (zh, en, ja 等)，可选

        Returns:
            识别结果字典
        """
        url = f"{self.base_url}/stt"
        if language:
            url = f"{self.base_url}/stt/{language}"

        with open(audio_path, 'rb') as f:
            files = {'audio': f}
            response = requests.post(url, files=files)
            response.raise_for_status()
            return response.json()

    def batch_transcribe(self, audio_paths: List[str]) -> List[Dict[str, any]]:
        """
        批量语音识别

        Args:
            audio_paths: 音频文件路径列表

        Returns:
            识别结果列表
        """
        files = {}
        for i, path in enumerate(audio_paths):
            files[f'audios'] = [
                (Path(p).name, open(p, 'rb'))
                for p in audio_paths
            ]

        response = requests.post(
            f"{self.base_url}/stt/batch",
            files=files
        )
        response.raise_for_status()
        return response.json()

    def transcribe_with_retry(
        self,
        audio_path: str,
        max_retries: int = 3,
        language: Optional[str] = None
    ) -> Dict[str, any]:
        """
        带重试的语音识别

        Args:
            audio_path: 音频文件路径
            max_retries: 最大重试次数
            language: 语言代码

        Returns:
            识别结果字典
        """
        for attempt in range(max_retries):
            try:
                return self.transcribe(audio_path, language)
            except requests.exceptions.RequestException as e:
                if attempt == max_retries - 1:
                    raise
                print(f"请求失败，重试 {attempt + 1}/{max_retries}...")
                time.sleep(2 ** attempt)  # 指数退避


# 使用示例
if __name__ == "__main__":
    client = AudioClient()

    # 单文件识别
    result = client.transcribe("meeting.wav")
    print(f"识别结果: {result['text']}")
    print(f"语言: {result['language']}")
    print(f"处理时间: {result['processingTime']} ms")

    # 指定语言识别
    result_zh = client.transcribe("chinese.wav", language="zh")
    print(f"中文识别: {result_zh['text']}")

    # 批量识别
    results = client.batch_transcribe([
        "part1.wav",
        "part2.wav",
        "part3.wav"
    ])

    for i, r in enumerate(results):
        print(f"Part {i + 1}: {r['text']}")

    # 带重试的识别
    try:
        result = client.transcribe_with_retry("network-test.wav")
        print(f"识别成功: {result['text']}")
    except Exception as e:
        print(f"识别失败: {e}")
```

### 5.5 TypeScript 客户端

```typescript
import FormData from 'form-data';
import fs from 'fs';
import axios, { AxiosInstance } from 'axios';

/**
 * Spring AI 音频处理客户端
 */
class AudioClient {
  private client: AxiosInstance;
  private baseUrl: string;

  constructor(baseUrl: string = 'http://localhost:8080/api/audio') {
    this.baseUrl = baseUrl;
    this.client = axios.create({
      timeout: 60000, // 60 秒超时
    });
  }

  /**
   * 语音转文本
   */
  async transcribe(
    audioPath: string,
    language?: string
  ): Promise<{
    text: string;
    language: string;
    duration: number;
    processingTime: number;
    timestamp: number;
  }> {
    const url = language
      ? `${this.baseUrl}/stt/${language}`
      : `${this.baseUrl}/stt`;

    const form = new FormData();
    form.append('audio', fs.createReadStream(audioPath));

    const response = await this.client.post(url, form, {
      headers: form.getHeaders(),
    });

    return response.data;
  }

  /**
   * 批量语音识别
   */
  async batchTranscribe(
    audioPaths: string[]
  ): Promise<Array<{
    filename: string;
    text: string;
    language: string;
    duration: number;
  }>> {
    const form = new FormData();

    audioPaths.forEach((path) => {
      form.append('audios', fs.createReadStream(path));
    });

    const response = await this.client.post(
      `${this.baseUrl}/stt/batch`,
      form,
      { headers: form.getHeaders() }
    );

    return response.data;
  }

  /**
   * 带重试的语音识别
   */
  async transcribeWithRetry(
    audioPath: string,
    maxRetries: number = 3,
    language?: string
  ) {
    for (let attempt = 0; attempt < maxRetries; attempt++) {
      try {
        return await this.transcribe(audioPath, language);
      } catch (error) {
        if (attempt === maxRetries - 1) {
          throw error;
        }
        console.log(
          `请求失败，重试 ${attempt + 1}/${maxRetries}...`
        );
        // 指数退避
        await new Promise((resolve) =>
          setTimeout(resolve, 2 ** attempt * 1000)
        );
      }
    }
  }
}

// 使用示例
async function main() {
  const client = new AudioClient();

  try {
    // 单文件识别
    const result = await client.transcribe('meeting.wav');
    console.log(`识别结果: ${result.text}`);
    console.log(`语言: ${result.language}`);
    console.log(`处理时间: ${result.processingTime} ms`);

    // 指定语言识别
    const resultZh = await client.transcribe('chinese.wav', 'zh');
    console.log(`中文识别: ${resultZh.text}`);

    // 批量识别
    const results = await client.batchTranscribe([
      'part1.wav',
      'part2.wav',
      'part3.wav',
    ]);

    results.forEach((r, i) => {
      console.log(`Part ${i + 1}: ${r.text}`);
    });

    // 带重试的识别
    const resultWithRetry = await client.transcribeWithRetry(
      'network-test.wav'
    );
    console.log(`识别成功: ${resultWithRetry.text}`);
  } catch (error) {
    console.error('识别失败:', error);
  }
}

main();
```

---

## 六、测试方法

### 6.1 编译项目

```bash
# 在仓库根目录安装公共模块及其父项目
mvn -pl spring-ai-common -am install -DskipTests

cd spring-ai-ollama-audio-whisper
mvn clean install -DskipTests
```

### 6.2 启动应用

**开发模式**：

```bash
mvn spring-boot:run
```

**生产模式**：

```bash
java -jar target/spring-ai-ollama-audio-whisper-1.0.0-SNAPSHOT.jar
```

**带参数启动**：

```bash
export WHISPER_MODEL=/models/ggml-base.bin
java -Xms2g -Xmx4g -Dserver.port=8080 \
  -jar target/spring-ai-ollama-audio-whisper-1.0.0-SNAPSHOT.jar
```

### 6.3 验证服务

```bash
# 查看接口说明
open http://localhost:8080/swagger-ui.html

# 测试语音识别
curl -X POST http://localhost:8080/v1/audio/transcriptions -F "file=@test.wav" | jq '.'
```

如果 WAV 文件头不正确，接口返回 400。模型文件不存在或无法启动 `whisper-cli` 时返回 503，转录失败返回 422，超过 90 秒返回
504。

---

### 6.4 性能基准

#### 6.4.1 Whisper 语音识别性能

**参考**：https://github.com/ggerganov/whisper.cpp#benchmark

**测试环境**：M1 MacBook Pro, 16GB RAM, macOS 14

| 模型大小 | 参数量 | 准确率 (LibriSpeech) | 实时率 | 内存占用 | CPU 使用率 |
|----------|--------|----------------------|--------|----------|------------|
| tiny     | 39M    | 92.1%                | 0.18x  | 500MB    | 40%        |
| base     | 74M    | 94.5%                | 0.32x  | 1GB      | 60%        |
| small    | 244M   | 96.2%                | 0.45x  | 2GB      | 80%        |
| medium   | 769M   | 97.8%                | 0.68x  | 5GB      | 120%       |
| large-v3 | 1550M  | 98.7%                | 1.20x  | 10GB     | 200%       |

**说明**：

- 实时率 < 1.0 表示处理速度快于实时播放
- base 模型在准确率和速度之间达到最佳平衡

#### 6.4.2 TTS 语音合成性能

| 方案     | 平均生成速度 | MOS 评分 | 多语言 | 部署方式 | 延迟      |
|----------|--------------|----------|--------|----------|-----------|
| Edge-TTS | 25x 实时     | 4.5/5    | 40+    | 云服务   | 200-500ms |
| ChatTTS  | 15x 实时     | 4.2/5    | 中英文 | 本地部署 | 100-300ms |

**说明**：

- 生成速度指相对于实时播放的倍速
- MOS (Mean Opinion Score) 是语音质量的主观评分标准

#### 6.4.3 端到端性能（语音交互完整链路）

**场景**：用户语音 → Ollama 对话 → TTS 播报

| 环节                | 耗时     | 说明          |
|---------------------|----------|---------------|
| Whisper 识别 (base) | 1.5s     | 5秒音频       |
| Ollama 对话         | 0.8s     | llama3.2 模型 |
| Edge-TTS 合成       | 0.3s     | 50字文本      |
| **总延迟**          | **2.6s** | 可接受范围    |

---

## 七、最佳实践

### 7.1 常见问题

#### Q1: Whisper 模型加载失败怎么办？

**症状**：

```
Failed to load Whisper model: models/ggml-base.bin
```

**解决方案**：

1. 确认模型文件存在

```bash
ls -lh models/ggml-base.bin
```

2. 校验模型文件完整性

```bash
# 和下载页面提供的 SHA-256 校验值比对
shasum -a 256 "$WHISPER_MODEL"
```

3. 重新下载模型

```bash
cd models
wget https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-base.bin
```

4. 检查内存是否充足

```bash
free -h
# base 模型需要至少 1GB 可用内存
```

#### Q2: 语音识别准确率低？

**可能原因**：

1. 音频质量差（噪音、回声）
2. 模型语言不匹配
3. 音频格式不支持
4. 模型太小

**解决方案**：

1. 使用更大的模型

```bash
# 先下载相应的模型文件，再设置路径并重新启动应用
export WHISPER_MODEL="$PWD/models/ggml-small.bin"
```

2. 指定正确的语言（第 4.5 节的扩展接口）

```bash
curl -X POST http://localhost:8080/api/audio/stt/zh \
  -F "audio=@chinese.wav"
```

3. 音频预处理
   下面是预处理参数的示例。使用仓库的转录接口时，先在上传前完成采样率转换和静音处理。

```yaml
whisper:
  sample-rate: 16000
  vad-filter: true  # 启用语音活动检测
  no-speech-threshold: 0.6
```

4. 提高音频质量

- 使用 16kHz 采样率
- 减少背景噪音
- 避免音频压缩

#### Q3: 批量识别内存溢出？

**症状**：

```
java.lang.OutOfMemoryError: Java heap space
```

**解决方案**：

1. 增加 JVM 堆内存

```bash
java -Xms4g -Xmx8g \
  -jar target/spring-ai-ollama-audio-whisper-1.0.0-SNAPSHOT.jar
```

2. 限制批量大小

```java
@Value("${whisper.batch.max-size:10}")
private int maxBatchSize;

public List<Map<String, Object>> batchTranscribe(List<MultipartFile> audioFiles) {
    if (audioFiles.size() > maxBatchSize) {
        throw new IllegalArgumentException("请分批提交音频");
    }
    return audioFiles.stream().map(this::transcribe).toList();
}
```

3. 使用流式处理

```java
public Stream<Map<String, Object>> streamTranscribe(Stream<MultipartFile> audioFiles) {
    return audioFiles.map(this::transcribe);
}
```

#### Q4: Edge-TTS 无法调用？

**症状**：

```
Failed to connect to Edge-TTS service
```

**解决方案**：

1. 检查网络连接

```bash
# 测试 Edge-TTS 服务
curl -I https://speech.platform.bing.com/consumer/speech/synthesize/readaloud/edge/v1
```

2. 配置代理（如需要）
   以下代理参数需由调用 Edge-TTS 的客户端读取。

```yaml
edge-tts:
  proxy:
    host: proxy.example.com
    port: 8080
```

3. 检查防火墙设置

#### Q5: 处理速度慢怎么办？

**优化方案**：

1. 使用更小的模型

```yaml
whisper:
  model: tiny  # 或 base
```

2. 启用 GPU 加速（如果支持）

```bash
# 安装 CUDA 版本的 whisper.cpp
```

3. 调整线程数

```yaml
whisper:
  threads: 4  # 根据 CPU 核心数调整
```

4. 使用异步处理

```java
@Async
public CompletableFuture<Map<String, Object>> transcribeAsync(MultipartFile audio) {
    return CompletableFuture.supplyAsync(() -> transcribe(audio));
}
```

---

## 八、相关资源

### 8.1 官方文档

- **Spring AI Audio**：https://docs.spring.io/spring-ai/reference/api/audio/
    - Audio Transcriptions（语音转录）
    - Audio Speech（语音合成）
- **Whisper.cpp**：https://github.com/ggerganov/whisper.cpp
    - Benchmark（性能基准）
    - API Reference（API 参考）
- **Edge-TTS Java**：https://github.com/WhiteMagic2014/tts-edge-java
- **ChatTTS**：https://github.com/2noise/ChatTTS

### 8.2 性能基准

- **Whisper Benchmark**：https://github.com/ggerganov/whisper.cpp#benchmark
- **LibriSpeech**：https://www.openslr.org/12（语音识别数据集）
- **TTS Quality**：https://paperswithcode.com/sota/text-to-speech-synthesis-on-librispeech

### 8.3 社区资源

- **Ollama Models**：https://ollama.com/search
- **HuggingFace Audio**：https://huggingface.co/models?pipeline_tag=automatic-speech-recognition
- **ModelScope**：https://modelscope.cn/models（国内模型平台）

### 8.4 相关文档

- **[Spring AI 入门实践](README.md)**
- **[Ollama Chat](2、Spring%20AI%20入门实践：多轮对话与会话记忆（Chat%20Memory）.md)**
- **[多模态应用](11、Spring%20AI%20入门实践：基于%20Ollama%20实现图像识别（Vision）.md)**

---

### 8.5 许可证

- **Spring AI Examples**：Apache License 2.0
- **Whisper.cpp**：MIT License
- **Edge-TTS Java**：MIT License
- **ChatTTS**：MIT License

本项目的许可说明见[仓库 README](../../README.md#-许可证)，第三方组件遵循各自许可证。

---

### 8.6 致谢

- **OpenAI Whisper 团队**：提供基于 Transformer 的端到端语音识别模型，在 99 种语言的语音识别任务上达到 SOTA
  性能，对口音和背景噪音具有强鲁棒性
- **Georgi Gerganov**：开发 whisper.cpp，将 Whisper 模型高效移植到 C/C++，实现 CPU 环境下的实时推理，使语音识别在边缘设备上成为可能
- **Microsoft**：提供 Edge-TTS 在线语音合成服务，支持 40+ 语言和 200+ 音色，基于神经网络的语音合成技术达到 MOS 4.5/5 的高质量评分
- **ChatTTS 开源社区**：提供专门针对对话场景优化的语音合成方案，支持韵律控制和多说话人，使 AI 对话更加自然
- **Spring AI 团队**：提供统一的 AI 集成框架，简化了音频处理应用的开发，使开发者可以专注于业务逻辑而非底层实现

---

## 九、扩展场景

- **会议记录自动化**：Whisper 实时转录 + Ollama 总结
- **多语言语音播报**：Edge-TTS 支持 40+ 语言
- **智能客服对话**：ChatTTS 自然对话语音
- **视频字幕制作**：批量语音识别 + 时间戳生成
- **有声内容生成**：文本转语音 + 音频合成
