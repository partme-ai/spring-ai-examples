# 11、Spring AI 入门实践：基于 Ollama 实现图像识别（Vision）

## 一、项目概述

图像识别（Vision）是多模态大语言模型的重要功能，允许模型理解和分析图像内容。通过 Ollama，我们可以在本地运行支持视觉的模型，并使用
Spring AI 构建图像识别应用。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-vision

**本地路径**：[`spring-ai-ollama-vision/`](../../spring-ai-ollama-vision/)

### 1.2 核心功能

- **图像识别**：通过 `/v1/vision` 提交 JPEG 或 PNG 图片，生成图片描述
- **图像问答**：在 `prompt` 中指定问题，让模型根据图片内容回答
- **多图分析（扩展示例）**：同时提交多张图片，比较图片之间的差异

## 二、技术栈

| 技术栈      | 版本        | 说明                 |
|-------------|-------------|----------------------|
| Java        | 17+         | 编程语言             |
| Spring Boot | 4.2.0       | 应用框架             |
| Spring AI   | 2.1.0       | AI 集成框架          |
| Ollama      | -           | 本地运行视觉语言模型 |
| Gemma 3     | `gemma3:4b` | 项目默认视觉模型     |

### 2.1 LLaVA

LLaVA (Large Language and Vision Assistant) 是一个优秀的开源视觉语言模型：

```bash
ollama run llava
ollama run llava:13b
ollama run llava:34b
```

### 2.2 BakLLaVA

BakLLaVA 是基于 Mistral 的视觉模型：

```bash
ollama run bakllava
```

### 2.3 Moondream

Moondream 是一个小型高效的视觉模型：

```bash
ollama run moondream
```

## 三、核心架构

### 3.1 项目结构

```
spring-ai-ollama-vision/
├── src/main/java/io/github/partmeai/ollama/
│   ├── controller/
│   │   └── ChatController.java
│   └── SpringAiOllamaApplication.java
└── src/main/resources/
    └── application.properties
```

## 四、实现步骤

### 4.1 Ollama 安装与配置

首先，您需要在本地计算机上运行 Ollama：

1. 访问 [Ollama 官网](https://ollama.com/)
2. 下载并安装适合您操作系统的版本
3. 启动 Ollama 服务
4. 拉取支持视觉的模型：

```bash
ollama pull gemma3:4b

# 也可以拉取其他视觉模型
# ollama pull llava
# ollama pull bakllava
# ollama pull moondream
```

### 4.2 添加依赖

项目的 [`pom.xml`](../../spring-ai-ollama-vision/pom.xml) 通过 `spring-ai-common` 引入了图片校验工具 `ImageInput`
。主要依赖如下。

```xml
<dependencies>
    <dependency>
        <groupId>com.github.partmeai</groupId>
        <artifactId>spring-ai-common</artifactId>
        <version>${revision}</version>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-ollama</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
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
    </dependencies>
</dependencyManagement>
```

### 4.3 配置 Ollama 连接

在 `application.properties` 文件中配置 Ollama 相关设置：

```properties
# Ollama 基础配置
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}

# Chat 模型配置
spring.ai.ollama.chat.enabled=true
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:gemma3:4b}
```

使用 LLaVA 时，在启动应用前设置 `export OLLAMA_CHAT_MODEL=llava`。

## 五、完整示例

### 5.1 图像识别基础

项目中的 [
`ChatController`](../../spring-ai-ollama-vision/src/main/java/io/github/partmeai/ollama/controller/ChatController.java)
接收 Base64 图片，调用 [
`ImageInput`](../../spring-ai-common/src/main/java/io/github/partmeai/examples/media/ImageInput.java)
检查图片的格式和大小。下面再演示文件上传、URL 和多张图片的处理方式。

```java
package io.github.partmeai.ollama.controller;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.content.Media;
import io.github.partmeai.examples.media.ImageInput;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
public class VisionController {

    private final ChatModel chatModel;

    @Autowired
    public VisionController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @PostMapping("/vision/analyze")
    public String analyzeImage(@RequestParam("file") MultipartFile file, 
                                @RequestParam(value = "question", defaultValue = "描述这张图片") String question) throws IOException {
        // 将图片转换为 Base64 或 URL
        String base64 = java.util.Base64.getEncoder().encodeToString(file.getBytes());
        Media media = ImageInput.decode(base64);
        UserMessage userMessage = UserMessage.builder().text(question).media(media).build();
        Prompt prompt = new Prompt(List.of(userMessage));
        
        return chatModel.call(prompt).getResult().getOutput().getText();
    }
}
```

### 5.2 从 URL 识别图像

从网络 URL 识别图像。示例只允许读取预先配置的图片，`VISION_IMAGE_URL` 由服务端设置为可信的 HTTPS 地址。

```java
package io.github.partmeai.ollama.controller;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.content.Media;
import io.github.partmeai.examples.media.ImageInput;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class UrlVisionController {

    private final ChatModel chatModel;
    public UrlVisionController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }
    @GetMapping("/vision/analyze-url")
    public String analyzeImageFromUrl(@RequestParam String imageUrl,
                                       @RequestParam(value = "question", defaultValue = "描述这张图片") String question) throws java.io.IOException, InterruptedException {
        if (!imageUrl.startsWith("https://") || !imageUrl.equals(System.getenv("VISION_IMAGE_URL"))) {
            throw new IllegalArgumentException("请使用已配置的图片地址");
        }
        java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder(java.net.URI.create(imageUrl))
            .timeout(java.time.Duration.ofSeconds(10)).build();
        java.net.http.HttpResponse<java.io.InputStream> response = java.net.http.HttpClient.newHttpClient()
            .send(request, java.net.http.HttpResponse.BodyHandlers.ofInputStream());
        Media media;
        try (java.io.InputStream in = response.body()) {
            if (response.statusCode() != 200) {
                throw new java.io.IOException("图片下载失败");
            }
            byte[] bytes = in.readNBytes(8 * 1024 * 1024 + 1);
            media = ImageInput.decode(java.util.Base64.getEncoder().encodeToString(bytes));
        }
        UserMessage userMessage = UserMessage.builder().text(question).media(media).build();
        Prompt prompt = new Prompt(List.of(userMessage));
        
        return chatModel.call(prompt).getResult().getOutput().getText();
    }
}
```

### 5.3 多图像分析

同时分析多张图像：

```java
package io.github.partmeai.ollama.controller;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.content.Media;
import io.github.partmeai.examples.media.ImageInput;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
public class MultiVisionController {

    private final ChatModel chatModel;
    public MultiVisionController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }
    @PostMapping("/vision/analyze-multiple")
    public String analyzeMultipleImages(@RequestParam("files") MultipartFile[] files,
                                         @RequestParam(value = "question", defaultValue = "比较这些图片") String question) throws IOException {
        List<Media> mediaList = new ArrayList<>();
        
        for (MultipartFile file : files) {
            String base64 = java.util.Base64.getEncoder().encodeToString(file.getBytes());
            mediaList.add(ImageInput.decode(base64));
        }
        
        UserMessage userMessage = UserMessage.builder().text(question).media(mediaList).build();
        Prompt prompt = new Prompt(List.of(userMessage));
        
        return chatModel.call(prompt).getResult().getOutput().getText();
    }
}
```

## 六、测试方法

### 6.1 运行应用

1. 确保 Ollama 服务正在运行
2. 启动应用：

```bash
# 在仓库根目录执行
mvn -pl spring-ai-ollama-vision -am package
java -jar spring-ai-ollama-vision/target/spring-ai-ollama-vision-1.0.0-SNAPSHOT.jar
```

3. 使用本地的 `image.jpg` 测试 `POST /v1/vision`。

```bash
python3 - <<'PY' | curl -sS "http://localhost:8080/v1/vision" \
  -H "Content-Type: application/json" --data-binary @-
import base64, json, pathlib
image = base64.b64encode(pathlib.Path("image.jpg").read_bytes()).decode()
print(json.dumps({"imageBase64": image, "prompt": "描述这张图片"}))
PY
```

返回的 `generation` 就是图片描述。图片支持 JPEG 和 PNG，解码后不超过 8 MiB。`GET /v1/generate` 用于普通文本对话。

添加第五章的扩展示例后，还可以调用以下接口。

- `POST /vision/analyze` - 上传图片进行分析
- `GET /vision/analyze-url?imageUrl=...` - 从 URL 分析图片
- `POST /vision/analyze-multiple` - 分析多张图片

## 七、最佳实践

1. **图像预处理**：优化图像大小和质量
2. **提示设计**：设计清晰的图像分析提示
3. **错误处理**：处理图像加载和处理错误
4. **性能优化**：缓存常见图像的分析结果
5. **隐私保护**：注意图像数据的隐私和安全

## 八、相关资源

- [Ollama 官方文档](https://ollama.com/docs)
- [LLaVA 模型介绍](https://llava-vl.github.io/)
- [示例项目源码](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-vision)
- [Spring AI 参考文档](https://docs.spring.io/spring-ai/reference/index.html)

### 8.1 扩展阅读

- [多轮对话与会话记忆（Chat Memory）](2、Spring%20AI%20入门实践：多轮对话与会话记忆（Chat%20Memory）.md)
- [Spring AI 图片生成](10、Spring%20AI%20入门实践：基于%20Stability%20AI%20实现图片生成.md)
- [Spring AI 文本生成基础](1、Spring%20AI%20入门实践：文本生成（Chat%20Completion%20API）.md)
