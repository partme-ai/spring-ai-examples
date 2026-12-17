# 31、Spring AI 增强扩展：GLM-OCR 本地部署与集成

> 基于 Spring AI + Ollama/vLLM 实现 GLM-OCR 的本地化 OCR 服务，提供 RESTful API 接口，支持文本识别、表格识别、公式识别和关键信息提取。

## 一、项目概述

本项目是 Spring AI 框架下集成 GLM-OCR 视觉语言模型的示例，展示了如何在 Java/Spring Boot 应用中实现本地化的 OCR 服务。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-ocr-glm

**本地路径**：[`spring-ai-ollama-ocr-glm/`](../../../spring-ai-ollama-ocr-glm/)

### 1.2 核心功能

- ✅ 文本识别：识别图片中的文本内容
- ✅ 表格识别：识别图片中的表格，输出格式取决于模型
- ✅ 公式识别：识别数学公式
- ✅ 图表识别：识别图表数据
- ✅ 关键信息提取：提取文档中的关键信息
- ✅ RESTful API：标准化接口设计
- ✅ Swagger 文档：在线 API 文档

---

## 二、技术栈

| 技术栈        | 版本  | 说明             |
|---------------|-------|------------------|
| Java          | 17+   | 编程语言         |
| Spring Boot   | 4.2.0 | 基础框架         |
| Spring AI     | 2.1.0 | AI 能力集成      |
| Ollama / vLLM | -     | 模型推理服务     |
| GLM-OCR       | 0.9B  | OCR 视觉语言模型 |

## 三、核心架构

### 3.1 GLM-OCR 模型简介

> 本节内容来自 [ModelScope GLM-OCR](https://www.modelscope.cn/models/ZhipuAI/GLM-OCR) 官方页面。

#### 3.1.1 模型介绍

GLM-OCR 是一个面向复杂文档理解的多模态 OCR 模型，基于 **GLM-V 编码器-解码器架构**构建。模型引入了 **Multi-Token
Prediction (MTP)** 损失和稳定的全任务强化学习，以提高训练效率、识别准确性和泛化能力。

模型集成了以下核心组件：

| 组件                    | 说明                                                      |
|-------------------------|-----------------------------------------------------------|
| **CogViT 视觉编码器**   | 在大规模图像-文本数据上预训练，提供强大的视觉特征提取能力 |
| **轻量级跨模态连接器**  | 高效的令牌下采样，减少计算开销                            |
| **GLM-0.5B 语言解码器** | 轻量级语言模型，支持多语言生成                            |
| **PP-DocLayout-V3**     | 两阶段流水线：布局分析 + 并行识别                         |

结合基于 PP-DocLayout-V3 的两阶段流水线（布局分析和并行识别），GLM-OCR 能够在各种文档布局中提供稳健且高质量的 OCR 性能。

#### 3.1.2 核心特性

| 特性               | 说明                                                                                                       |
|--------------------|------------------------------------------------------------------------------------------------------------|
| **业界领先的性能** | OmniDocBench V1.5 得分 94.62，排名第一，在公式识别、表格识别和信息提取等主要文档理解基准上取得业界领先结果 |
| **实际场景优化**   | 针对实际业务场景设计和优化，在复杂表格、代码密集文档、印章等具有挑战性的实际布局上保持稳健性能             |
| **高效推理**       | 仅 0.9B 参数，支持 vLLM、SGLang、Ollama 部署，显著降低推理延迟和计算成本，适合高并发服务和边缘部署         |
| **易于使用**       | 完全开源，配备完整的 SDK 和推理工具链，提供简单的安装、一行调用和与现有生产流程的无缝集成                  |

#### 3.1.3 Prompt 格式

GLM-OCR 目前支持两类 Prompt 场景：

**文档解析** – 从文档中提取原始内容：

| 任务     | Prompt                 |
|----------|------------------------|
| 文本识别 | `Text Recognition:`    |
| 公式识别 | `Formula Recognition:` |
| 表格识别 | `Table Recognition:`   |

**信息提取** – 从文档中提取结构化信息，Prompt 必须遵循严格的 JSON Schema：

```
请按下列JSON格式输出图中信息:
{
    "id_number": "",
    "last_name": "",
    "first_name": "",
    "date_of_birth": "",
    "address": {
        "street": "",
        "city": "",
        "state": "",
        "zip_code": ""
    },
    "dates": {
        "issue_date": "",
        "expiration_date": ""
    },
    "sex": ""
}
```

> ⚠️ **注意**：使用信息提取时，输出必须严格遵循定义的 JSON Schema，以确保下游处理的兼容性。

---

### 3.2 项目结构

```
spring-ai-ollama-ocr-glm/
├── pom.xml                                    # Maven 配置
├── README.md                                  # 项目说明
├── .gitignore
└── src/main/
    ├── java/io/github/partmeai/ollama/
    │   ├── SpringAiOllamaOcrGlmApplication.java       # 启动类
    │   ├── config/
    │   │   ├── SwaggerConfig.java             # Swagger 配置
    │   │   └── WebConfig.java                 # Web 配置
    │   ├── controller/
    │   │   └── OcrController.java             # REST 控制器
    │   ├── service/
    │   │   └── GlmOcrService.java             # OCR 服务
    │   ├── request/
    │   │   └── OcrRequest.java                # 请求对象
    │   └── response/
    │       └── OcrResponse.java               # 响应对象
    └── resources/
        ├── application.properties             # 应用配置
        └── conf/
            └── log4j2-dev.xml                 # 日志配置
```

---

## 四、实现步骤

### 4.1 核心配置

#### 4.1.1 Maven 依赖

项目的 [pom.xml](../../../spring-ai-ollama-ocr-glm/pom.xml) 中已引入以下依赖，版本由父项目统一管理。

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.github.partmeai</groupId>
        <artifactId>spring-ai-examples</artifactId>
        <version>${revision}</version>
        <relativePath>../pom.xml</relativePath>
    </parent>

    <artifactId>spring-ai-ollama-ocr-glm</artifactId>

    <dependencies>
        <dependency>
            <groupId>com.github.partmeai</groupId>
            <artifactId>spring-ai-common</artifactId>
            <version>${revision}</version>
        </dependency>
        <dependency>
            <groupId>org.commonmark</groupId>
            <artifactId>commonmark</artifactId>
        </dependency>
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
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-log4j2</artifactId>
        </dependency>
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
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc</artifactId>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>

</project>
```

#### 4.1.2 应用配置

下面是项目的 [application.properties](../../../spring-ai-ollama-ocr-glm/src/main/resources/application.properties)。

```properties
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.enabled=true
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:glm-ocr}
spring.ai.ollama.chat.options.temperature=0.1
spring.ai.ollama.embedding.enabled=false
spring.ai.retry.max-attempts=3
spring.ai.retry.backoff.initial-interval=2000
spring.ai.retry.backoff.multiplier=2
spring.ai.retry.backoff.max-interval=5000
server.port=8080
spring.application.name=spring-ai-ollama-ocr-glm
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.api-docs.path=/api-docs
logging.config=classpath:conf/log4j2-dev.xml
```

#### 4.1.3 配置说明

| 配置项                                      | 说明            | 推荐值                      |
|---------------------------------------------|-----------------|-----------------------------|
| `spring.ai.ollama.base-url`                 | Ollama 服务地址 | `http://localhost:11434`    |
| `spring.ai.ollama.chat.options.model`       | 模型名称        | `glm-ocr`                   |
| `spring.ai.ollama.chat.options.temperature` | 温度参数        | `0.1`（较低温度保证稳定性） |
| `spring.ai.retry.max-attempts`              | 最大重试次数    | `3`                         |

---

### 4.2 代码实现详解

#### 4.2.1 启动类

**SpringAiOllamaOcrGlmApplication.java**

```java
package io.github.partmeai.ollama;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringAiOllamaOcrGlmApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiOllamaOcrGlmApplication.class, args);
    }
}
```

#### 4.2.2 请求对象

**OcrRequest.java**

```java
package io.github.partmeai.ollama.request;

import io.swagger.v3.oas.annotations.media.Schema;

public class OcrRequest {

    @Schema(description = "Base64 编码的图片数据", required = true)
    private String imageBase64;

    @Schema(description = "自定义 Prompt（可选）")
    private String prompt;

    public String getImageBase64() {
        return imageBase64;
    }

    public void setImageBase64(String imageBase64) {
        this.imageBase64 = imageBase64;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
}
```

#### 4.2.3 响应对象

**OcrResponse.java**

```java
package io.github.partmeai.ollama.response;

import io.swagger.v3.oas.annotations.media.Schema;

public class OcrResponse {

    @Schema(description = "是否成功")
    private boolean success;

    @Schema(description = "识别结果")
    private String result;

    @Schema(description = "错误信息")
    private String error;

    @Schema(description = "处理时间（毫秒）")
    private long processingTime;

    public OcrResponse() {
    }

    public OcrResponse(boolean success, String result) {
        this.success = success;
        this.result = result;
    }

    public static OcrResponse success(String result, long processingTime) {
        OcrResponse response = new OcrResponse(true, result);
        response.setProcessingTime(processingTime);
        return response;
    }

    public static OcrResponse error(String error) {
        OcrResponse response = new OcrResponse(false, null);
        response.setError(error);
        return response;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public long getProcessingTime() {
        return processingTime;
    }

    public void setProcessingTime(long processingTime) {
        this.processingTime = processingTime;
    }
}
```

#### 4.2.4 OCR 服务实现

**GlmOcrService.java**

```java
package io.github.partmeai.ollama.service;

import io.github.partmeai.ollama.response.OcrResponse;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.content.Media;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import io.github.partmeai.examples.media.ImageInput;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class GlmOcrService {

    private final OllamaChatModel chatModel;

    private static final String PROMPT_TEXT = "Text Recognition:";
    private static final String PROMPT_TABLE = "Table Recognition:";
    private static final String PROMPT_FORMULA = "Formula Recognition:";
    private static final String PROMPT_CHART = "Chart Recognition:";
    private static final String PROMPT_KIE = "Key Information Extraction:";

    @Autowired
    public GlmOcrService(OllamaChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public OcrResponse recognizeText(String imageBase64) {
        return processImage(imageBase64, PROMPT_TEXT);
    }

    public OcrResponse recognizeTable(String imageBase64) {
        return processImage(imageBase64, PROMPT_TABLE);
    }

    public OcrResponse recognizeFormula(String imageBase64) {
        return processImage(imageBase64, PROMPT_FORMULA);
    }

    public OcrResponse recognizeChart(String imageBase64) {
        return processImage(imageBase64, PROMPT_CHART);
    }

    public OcrResponse extractKeyInfo(String imageBase64) {
        return processImage(imageBase64, PROMPT_KIE);
    }

    public OcrResponse processImage(String imageBase64, String prompt) {
        long startTime = System.currentTimeMillis();

        Media imageMedia;
        try {
            imageMedia = ImageInput.decode(imageBase64);
        } catch (IllegalArgumentException ex) {
            return OcrResponse.error("请输入有效的 JPEG 或 PNG 图片");
        }
        try {
            UserMessage userMessage = UserMessage.builder().text(prompt).media(imageMedia).build();
            Prompt chatPrompt = new Prompt(List.of(userMessage));

            String result = chatModel.call(chatPrompt).getResult().getOutput().getText();

            if (!StringUtils.hasText(result)) {
                return OcrResponse.error("模型没有返回识别内容");
            }
            long processingTime = System.currentTimeMillis() - startTime;
            return OcrResponse.success(result, processingTime);
        } catch (Exception ex) {
            return OcrResponse.error("OCR 调用失败，请检查服务和模型配置");
        }
    }

    public OcrResponse processImageWithCustomPrompt(String imageBase64, String customPrompt) {
        return processImage(imageBase64, customPrompt);
    }
}
```

#### 4.2.5 REST 控制器

**OcrController.java**

```java
package io.github.partmeai.ollama.controller;

import io.github.partmeai.ollama.request.OcrRequest;
import io.github.partmeai.ollama.response.OcrResponse;
import io.github.partmeai.ollama.service.GlmOcrService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/ocr")
@Tag(name = "OCR API", description = "基于 GLM-OCR 的 OCR 识别接口")
public class OcrController {

    private final GlmOcrService ocrService;

    @Autowired
    public OcrController(GlmOcrService ocrService) {
        this.ocrService = ocrService;
    }

    @PostMapping("/text")
    @Operation(summary = "文本识别", description = "识别图片中的文本内容")
    public ResponseEntity<OcrResponse> recognizeText(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.recognizeText(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/table")
    @Operation(summary = "表格识别", description = "识别表格并转换为 Markdown 格式")
    public ResponseEntity<OcrResponse> recognizeTable(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.recognizeTable(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/formula")
    @Operation(summary = "公式识别", description = "识别数学公式")
    public ResponseEntity<OcrResponse> recognizeFormula(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.recognizeFormula(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/chart")
    @Operation(summary = "图表识别", description = "识别图表数据")
    public ResponseEntity<OcrResponse> recognizeChart(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.recognizeChart(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/kie")
    @Operation(summary = "关键信息提取", description = "提取文档中的关键信息")
    public ResponseEntity<OcrResponse> extractKeyInfo(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.extractKeyInfo(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/custom")
    @Operation(summary = "自定义 Prompt", description = "使用自定义 Prompt 进行 OCR")
    public ResponseEntity<OcrResponse> customOcr(@RequestBody OcrRequest request) {
        String prompt = request.getPrompt() != null ? request.getPrompt() : "Text Recognition:";
        OcrResponse response = ocrService.processImageWithCustomPrompt(request.getImageBase64(), prompt);
        return ResponseEntity.ok(response);
    }
}
```

---

### 4.3 部署方式

项目的 `OllamaChatModel` 访问 Ollama 原生接口。模型名 `glm-ocr` 是配置默认值，请用 `ollama list` 核对本机支持图片输入的模型标签，名称不同时设置
`OLLAMA_CHAT_MODEL`。以下其他推理服务可以单独实验，不能直接把 OpenAI 兼容的 `/v1` 地址填到 `spring.ai.ollama.base-url`。

#### 4.3.1 Ollama 部署（推荐）

##### 安装 Ollama

```bash
# Linux/macOS
curl -fsSL https://ollama.com/install.sh | sh
```

##### 拉取并运行模型

```bash
ollama run glm-ocr
```

##### 验证服务

```bash
# CLI 方式
ollama run glm-ocr Text Recognition: ./image.png

# API 方式
curl http://localhost:11434/api/tags
```

##### 配置 Spring AI

```properties
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=glm-ocr
```

#### 4.3.2 vLLM 部署

##### 安装 vLLM

```bash
pip install -U vllm --extra-index-url https://wheels.vllm.ai/nightly
# 或使用 Docker
docker pull vllm/vllm-openai:nightly
```

##### 安装依赖

```bash
pip install git+https://github.com/huggingface/transformers.git
```

##### 启动服务

```bash
# 使用 ModelScope 镜像（国内推荐）
VLLM_USE_MODELSCOPE=true vllm serve ZhipuAI/GLM-OCR --allowed-local-media-path ./images --port 8000

# 或使用 HuggingFace
vllm serve zai-org/GLM-OCR --allowed-local-media-path ./images --port 8000
```

##### 配置 Spring AI

这里先单独检查 vLLM 的模型列表。要在 Spring AI 中调用它，需要另配 OpenAI 兼容客户端并调整服务层注入的模型。

```bash
curl http://localhost:8000/v1/models
```

#### 4.3.3 SGLang 部署

##### 安装 SGLang

```bash
# 使用 Docker
docker pull lmsysorg/sglang:dev

# 或从源码安装
pip install git+https://github.com/sgl-project/sglang.git#subdirectory=python
```

##### 安装依赖

```bash
pip install git+https://github.com/huggingface/transformers.git
```

##### 启动服务

```bash
# 使用 ModelScope 镜像
SGLANG_USE_MODELSCOPE=true python -m sglang.launch_server --model ZhipuAI/GLM-OCR --port 8080
```

---

## 五、完整示例

### 5.1 API 接口说明

[ImageInput](../../../spring-ai-common/src/main/java/io/github/partmeai/examples/media/ImageInput.java)
会根据图片内容判断格式。每次传一张 JPEG 或 PNG，解码后不超过 8 MiB，宽乘高不超过 1600 万像素。PDF 需要先转成图片。

#### 5.1.1 接口列表

| 方法 | 路径              | 说明          |
|------|-------------------|---------------|
| POST | `/v1/ocr/text`    | 文本识别      |
| POST | `/v1/ocr/table`   | 表格识别      |
| POST | `/v1/ocr/formula` | 公式识别      |
| POST | `/v1/ocr/chart`   | 图表识别      |
| POST | `/v1/ocr/kie`     | 关键信息提取  |
| POST | `/v1/ocr/custom`  | 自定义 Prompt |

#### 5.1.2 请求格式

```json
{
  "imageBase64": "base64编码的图片数据",
  "prompt": "可选的自定义Prompt"
}
```

#### 5.1.3 响应格式

```json
{
  "success": true,
  "result": "识别结果内容...",
  "error": null,
  "processingTime": 1234
}
```

---

### 5.2 官方 SDK

对于文档解析任务， **强烈推荐使用[官方 SDK](https://github.com/zai-org/GLM-OCR)**。

与仅使用模型推理相比，SDK 集成了 PP-DocLayoutV3，提供完整、易用的文档解析流水线，包括布局分析和结构化输出生成，显著减少构建端到端文档智能系统的工程开销。

> **注意**：SDK 目前仅设计用于文档解析任务。对于信息提取任务，请直接使用模型推理。

#### 5.2.1 安装 SDK

```bash
pip install glm-ocr-sdk
```

#### 5.2.2 使用示例

```python
from glm_ocr import GLMOCR

ocr = GLMOCR()

# 文档解析
result = ocr.parse_document("document.pdf")
print(result.markdown)

# 图片解析
result = ocr.parse_image("image.png")
print(result.text)
```

---

### 5.3 使用示例

#### 5.3.1 cURL 调用

```bash
# 文本识别
{ printf '%s' '{"imageBase64":"'; base64 < document.png | tr -d '\r\n'; printf '%s' '"}'; } | \
  curl -sS http://localhost:8080/v1/ocr/text \
    -H "Content-Type: application/json" --data-binary @-

# 表格识别
{ printf '%s' '{"imageBase64":"'; base64 < table.png | tr -d '\r\n'; printf '%s' '"}'; } | \
  curl -sS http://localhost:8080/v1/ocr/table \
    -H "Content-Type: application/json" --data-binary @-

# 关键信息提取
{ printf '%s' '{"imageBase64":"'; base64 < invoice.png | tr -d '\r\n'; printf '%s' '"}'; } | \
  curl -sS http://localhost:8080/v1/ocr/kie \
    -H "Content-Type: application/json" --data-binary @-
```

#### 5.3.2 Java 客户端

```java
import io.github.partmeai.ollama.response.OcrResponse;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import java.util.Base64;
import java.nio.file.Files;
import java.nio.file.Paths;

public class GlmOcrClient {
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final String baseUrl = "http://localhost:8080/v1/ocr";
    
    public String recognizeText(String imagePath) throws Exception {
        byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
        String base64 = Base64.getEncoder().encodeToString(imageBytes);
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");
        
        String body = String.format("{\"imageBase64\": \"%s\"}", base64);
        HttpEntity<String> request = new HttpEntity<>(body, headers);
        
        OcrResponse response = restTemplate.postForObject(
            baseUrl + "/text", 
            request, 
            OcrResponse.class
        );
        
        return response.isSuccess() ? response.getResult() : null;
    }
}
```

#### 5.3.3 Python 客户端

```python
import requests
import base64

class GlmOcrClient:
    def __init__(self, base_url="http://localhost:8080/v1/ocr"):
        self.base_url = base_url
    
    def recognize_text(self, image_path):
        return self._call_api(image_path, "/text")
    
    def recognize_table(self, image_path):
        return self._call_api(image_path, "/table")
    
    def extract_key_info(self, image_path):
        return self._call_api(image_path, "/kie")
    
    def _call_api(self, image_path, endpoint):
        with open(image_path, "rb") as f:
            image_base64 = base64.b64encode(f.read()).decode()
        
        response = requests.post(
            f"{self.base_url}{endpoint}",
            json={"imageBase64": image_base64}
        )
        
        result = response.json()
        if result["success"]:
            return result["result"]
        else:
            raise Exception(result["error"])

# 使用示例
client = GlmOcrClient()
text = client.recognize_text("document.png")
print(text)
```

---

## 六、测试方法

### 6.1 运行项目

#### 6.1.1 编译

```bash
# 在仓库根目录执行
mvn -pl spring-ai-ollama-ocr-glm -am package
```

#### 6.1.2 运行

```bash
java -jar spring-ai-ollama-ocr-glm/target/spring-ai-ollama-ocr-glm-1.0.0-SNAPSHOT.jar

# 或使用 Maven
mvn -pl spring-ai-common -am install -DskipTests
mvn -pl spring-ai-ollama-ocr-glm spring-boot:run
```

项目的 [GlmOcrServiceTest](../../../spring-ai-ollama-ocr-glm/src/test/java/io/github/partmeai/ollama/service/GlmOcrServiceTest.java)
用模拟模型检查了 PNG、提示词、非法输入和空结果。可以故意把 `imageBase64` 传成 `!`，检查响应里的 `success` 是否为 `false`
。HTTP 200 只表示控制器返回了结果，失败原因要看 `error`。

#### 6.1.3 访问 API 文档

启动后访问：http://localhost:8080/swagger-ui.html

---

### 6.2 性能基准

> 本节内容来自 [ModelScope GLM-OCR](https://www.modelscope.cn/models/ZhipuAI/GLM-OCR) 官方页面。

#### 6.2.1 OmniDocBench V1.5

| 模型             | 得分      | 排名   |
|------------------|-----------|--------|
| **GLM-OCR**      | **94.62** | **#1** |
| PaddleOCR-VL 1.5 | 94.50     | #2     |
| Qianfan-OCR      | 93.12     | #3     |

#### 6.2.2 文档解析与信息提取性能

![文档解析与信息提取性能](../assets/glm-ocr-performance-1.png)

#### 6.2.3 实际场景性能

![实际场景性能](../assets/glm-ocr-performance-2.png)

#### 6.2.4 推理速度

在相同硬件和测试条件下（单副本、单并发），评估不同 OCR 方法解析和导出 Markdown 文件的性能。结果显示 GLM-OCR 在 PDF 文档处理上达到
**1.86 pages/sec** 的吞吐量，在图片处理上达到 **0.67 images/sec**，显著优于同类模型。

---

## 七、最佳实践

### 7.1 常见问题

#### 7.1.1 Ollama 连接失败？

检查 Ollama 服务是否运行：

```bash
curl http://localhost:11434/api/tags
```

#### 7.1.2 模型输出格式不正确？

确保使用正确的 Prompt 格式：

```java
// 正确格式
String prompt = "Text Recognition:";  // 注意冒号
```

#### 7.1.3 国内下载模型慢？

使用 ModelScope 镜像：

```bash
# vLLM
VLLM_USE_MODELSCOPE=true vllm serve ZhipuAI/GLM-OCR --port 8080

# SGLang
SGLANG_USE_MODELSCOPE=true python -m sglang.launch_server --model ZhipuAI/GLM-OCR --port 8080
```

#### 7.1.4 内存不足？

调整 JVM 参数：

```bash
java -Xmx4g -jar spring-ai-ollama-ocr-glm/target/spring-ai-ollama-ocr-glm-1.0.0-SNAPSHOT.jar
```

---

## 八、相关资源

- **ModelScope 模型**：https://www.modelscope.cn/models/ZhipuAI/GLM-OCR
- **HuggingFace 模型**：https://huggingface.co/zai-org/GLM-OCR
- **Spring AI 文档**：https://docs.spring.io/spring-ai/reference/
- **Ollama 官网**：https://ollama.com/
- **技术报告**：[GLM-OCR Technical Report](https://arxiv.org/abs/2603.10910)

---

### 8.1 许可证

- **GLM-OCR 模型**：MIT License
- **PP-DocLayoutV3**：Apache License 2.0

完整的 OCR 流水线集成了 [PP-DocLayoutV3](https://huggingface.co/PaddlePaddle/PP-DocLayoutV3)
用于文档布局分析，用户在使用本项目时应同时遵守这两个许可证。

---

### 8.2 致谢

本项目受到以下优秀项目和社区的启发：

- [PP-DocLayout-V3](https://huggingface.co/PaddlePaddle/PP-DocLayoutV3)
- [PaddleOCR](https://github.com/PaddlePaddle/PaddleOCR)
- [MinerU](https://github.com/opendatalab/MinerU)

---


