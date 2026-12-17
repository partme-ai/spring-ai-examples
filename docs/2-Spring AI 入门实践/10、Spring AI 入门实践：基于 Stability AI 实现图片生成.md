# 10、Spring AI 入门实践：基于 Stability AI 实现图片生成

## 一、项目概述

图片生成功能允许开发者通过文本描述来生成高质量的图像。Spring AI 提供了统一的图片生成接口，支持多种图像生成模型。本文将介绍如何使用
Spring AI 集成 Stability AI 进行图片生成，包括简单生成、自定义选项、批量生成等功能。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-stabilityai

**本地路径**：[`spring-ai-stabilityai/`](../../spring-ai-stabilityai/)

### 1.2 核心功能

本例实现了文本到图像的生成。自定义选项和批量生成见第 4.5 节的扩展示例，图片编辑、变体和异步任务需要另行接入。

- **文本到图像**：通过描述生成图像
- **自定义选项**：配置尺寸、质量、风格等
- **批量生成**：一次请求生成多张图片
- **图像编辑**：基于现有图片进行编辑
- **图像变体**：生成现有图片的变体
- **异步处理**：支持异步生成任务

## 二、技术栈

| 技术栈       | 版本  | 说明                                       |
|--------------|-------|--------------------------------------------|
| Java         | 17+   | 编程语言                                   |
| Spring Boot  | 4.2.0 | 应用框架                                   |
| Spring AI    | 2.1.0 | AI 集成框架                                |
| Maven        | 3.8+  | 项目构建和依赖管理                         |
| IDE          | -     | IntelliJ IDEA 或 Eclipse                   |
| Stability AI | -     | 使用 Stability AI API 密钥调用图像生成模型 |

## 三、核心架构

### 3.1 图片生成简介

图片生成技术通过深度学习模型将文本描述转换为视觉图像。Spring AI 提供了统一的抽象层，使得切换不同的图像生成提供商变得简单。

### 3.2 常用图像生成模型

| 模型             | 提供商       | 特点           |
|------------------|--------------|----------------|
| Stable Diffusion | Stability AI | 开源、可自定义 |
| DALL-E           | OpenAI       | 高质量、易用   |
| Midjourney       | Midjourney   | 艺术风格强     |
| Imagen           | Google       | 真实感强       |

### 3.3 核心概念

| 概念          | 说明                         |
|---------------|------------------------------|
| ImageModel    | 图像生成的统一抽象接口       |
| ImagePrompt   | 封装文本提示和生成选项       |
| ImageResponse | 包含生成结果和元数据         |
| ImageOptions  | 配置生成参数（尺寸、质量等） |

### 3.4 项目结构

```
spring-ai-stabilityai/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io/
│   │   │       └── github/
│   │   │           └── partmeai/
│   │   │               └── stabilityai/
│   │   │                   ├── SpringAiStabilityAiApplication.java
│   │   │                   └── controller/
│   │   │                       └── ChatController.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
└── pom.xml
```

### 3.5 核心类说明

| 类名                             | 职责            |
|----------------------------------|-----------------|
| `SpringAiStabilityAiApplication` | 主应用类        |
| `ChatController`                 | REST API 控制器 |

## 四、实现步骤

### 4.1 获取 API 密钥

访问 [Stability AI](https://platform.stability.ai/) 注册账户并获取 API 密钥。

### 4.2 Maven 依赖

下面是独立项目的依赖配置。仓库中的 [`pom.xml`](../../spring-ai-stabilityai/pom.xml) 使用父项目统一管理版本。

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.2.0</version>
    </parent>

    <groupId>com.github.partmeai</groupId>
    <artifactId>spring-ai-stabilityai</artifactId>
    <version>1.0.0-SNAPSHOT</version>

    <properties>
        <java.version>17</java.version>
        <spring-ai.version>2.1.0</spring-ai.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-starter-model-stability-ai</artifactId>
        </dependency>

        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.ai</groupId>
                <artifactId>spring-ai-bom</artifactId>
                <version>${spring-ai.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
</project>
```

### 4.3 应用配置

在 `src/main/resources/application.properties` 中通过环境变量读取密钥。

```properties
spring.ai.stabilityai.api-key=${STABILITYAI_API_KEY}
```

生成图片的宽度、高度和数量可以在调用时设置，具体取值以所用模型支持的范围为准。

### 4.4 主应用类

```java
package io.github.partmeai.stabilityai;

import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

@SpringBootApplication
public class SpringAiStabilityAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiStabilityAiApplication.class, args);
    }

    /**
     * 函数式路由示例：直接使用 {@link ImageModel}，避免单独引入 spring-ai-client 模块。
     */
    @Bean
    RouterFunction<ServerResponse> routes(ImageModel imageModel) {
        return RouterFunctions.route()
            .GET("/ask", req ->
                ServerResponse.ok().body(
                    imageModel.call(new ImagePrompt(req.param("question")
                            .orElse("A mountain at dawn")))))
            .build();
    }
}
```

### 4.5 REST 控制器

项目中的 [
`ChatController`](../../spring-ai-stabilityai/src/main/java/io/github/partmeai/stabilityai/controller/ChatController.java)
使用 `ImageModel`，`GET /v1/generate` 直接返回 `ImageResponse`。下面增加一个控制器，演示如何读取图片数据和自定义生成选项。

```java
package io.github.partmeai.stabilityai.controller;

import org.springframework.ai.image.Image;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.stabilityai.api.StabilityAiImageOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/demo/v1")
public class ImageGenerationController {

    private final ImageModel imageModel;

    public ImageGenerationController(ImageModel imageModel) {
        this.imageModel = imageModel;
    }

    @GetMapping("/generate")
    public Map<String, Object> generate(@RequestParam String message) {
        ImagePrompt imagePrompt = new ImagePrompt(message);
        ImageResponse response = imageModel.call(imagePrompt);
        Image image = response.getResult().getOutput();

        return Map.of(
            "url", java.util.Objects.toString(image.getUrl(), ""),
            "b64Json", java.util.Objects.toString(image.getB64Json(), "")
        );
    }

    @PostMapping("/generate")
    public Map<String, Object> generateWithOptions(@RequestBody Map<String, Object> request) {
        String prompt = (String) request.get("prompt");
        Integer width = (Integer) request.getOrDefault("width", 1024);
        Integer height = (Integer) request.getOrDefault("height", 1024);
        Integer n = (Integer) request.getOrDefault("n", 1);

        StabilityAiImageOptions options = StabilityAiImageOptions.builder()
            .width(width)
            .height(height)
            .n(Math.max(1, Math.min(n, 4)))
                .build();

        ImagePrompt imagePrompt = new ImagePrompt(prompt, options);
        ImageResponse response = imageModel.call(imagePrompt);

        List<Map<String, Object>> results = response.getResults().stream()
                .map(result -> {
                    Image image = result.getOutput();
                    return Map.<String, Object>of(
                    "url", java.util.Objects.toString(image.getUrl(), ""),
                    "b64Json", java.util.Objects.toString(image.getB64Json(), "")
                    );
                })
                .collect(Collectors.toList());

        return Map.of(
            "count", results.size(),
            "images", results
        );
    }
}
```

### 4.6 部署方式

#### 4.6.1 本地运行

```bash
# 在仓库根目录安装公共模块及其父项目
mvn -pl spring-ai-common -am install -DskipTests

cd spring-ai-stabilityai
export STABILITYAI_API_KEY=your-api-key
mvn spring-boot:run
```

#### 4.6.2 打包部署

```bash
# 在仓库根目录执行
mvn -pl spring-ai-stabilityai -am package
java -jar spring-ai-stabilityai/target/spring-ai-stabilityai-1.0.0-SNAPSHOT.jar
```

## 五、完整示例

### 5.1 API 接口说明

#### 5.1.1 接口总览

可以直接调用项目中的接口。

```bash
curl -G "http://localhost:8080/v1/generate" \
  --data-urlencode "message=A red apple on white background"
```

也可以用 `GET /ask?question=...`。两种方式都返回 `ImageResponse`。图片数据可能是 Base64，不能假定一定有 URL。以下接口和客户端示例对应第
4.5 节。

| 接口     | 方法 | 路径                | 说明                   |
|----------|------|---------------------|------------------------|
| 简单生成 | GET  | `/demo/v1/generate` | 通过 URL 参数生成图片  |
| 选项生成 | POST | `/demo/v1/generate` | 带自定义选项的图片生成 |

#### 5.1.2 接口使用示例

##### 简单生成

```bash
curl -G "http://localhost:8080/demo/v1/generate" \
  --data-urlencode "message=A red apple on white background"
```

响应：

```json
{
  "url": "",
  "b64Json": "..."
}
```

##### 自定义选项生成

```bash
curl -X POST http://localhost:8080/demo/v1/generate \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "A beautiful sunset over the ocean",
    "width": 1024,
    "height": 768,
    "n": 2
  }'
```

响应：

```json
{
  "count": 2,
  "images": [
    {"url": "", "b64Json": "..."},
    {"url": "", "b64Json": "..."}
  ]
}
```

### 5.2 Python 客户端

```python
import requests

class ImageGenerationClient:
    def __init__(self, base_url="http://localhost:8080"):
        self.base_url = base_url

    def generate(self, prompt):
        response = requests.get(
            f"{self.base_url}/demo/v1/generate",
            params={"message": prompt}
        )
        return response.json()

    def generate_with_options(self, prompt, width=1024, height=1024, n=1):
        data = {
            "prompt": prompt,
            "width": width,
            "height": height,
            "n": n
        }
        response = requests.post(
            f"{self.base_url}/demo/v1/generate",
            json=data
        )
        return response.json()

client = ImageGenerationClient()

# 简单生成
result = client.generate("一只可爱的猫咪")
print("图片 URL:", result["url"] or "图片已通过 b64Json 返回")

# 自定义选项
result = client.generate_with_options(
    "美丽的山水风景",
    width=1024,
    height=768,
    n=2
)
print(f"生成了 {result['count']} 张图片")
```

### 5.3 Java 客户端

```java
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ImageGenerationClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public ImageGenerationClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplate();
    }

    public Map<String, Object> generate(String prompt) {
        String url = baseUrl + "/demo/v1/generate?message=" + encode(prompt);
        return restTemplate.getForObject(java.net.URI.create(url), Map.class);
    }

    public Map<String, Object> generateWithOptions(String prompt, int width, int height, int n) {
        String url = baseUrl + "/demo/v1/generate";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("prompt", prompt);
        requestBody.put("width", width);
        requestBody.put("height", height);
        requestBody.put("n", n);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

        return response.getBody();
    }

    private String encode(String value) {
        try {
            return java.net.URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            throw new RuntimeException("编码失败", e);
        }
    }

    public static void main(String[] args) {
        ImageGenerationClient client = new ImageGenerationClient("http://localhost:8080");

        // 简单生成
        Map<String, Object> result = client.generate("一只可爱的猫咪");
        System.out.println("图片 URL: " + ("".equals(result.get("url")) ?
                "图片已通过 b64Json 返回" : result.get("url")));

        // 自定义选项
        result = client.generateWithOptions("美丽的山水风景", 1024, 768, 2);
        System.out.println("生成了 " + result.get("count") + " 张图片");
    }
}
```

## 六、测试方法

### 6.1 前置检查

```bash
# 设置 API 密钥
: "${STABILITYAI_API_KEY:?请先设置 STABILITYAI_API_KEY}"
```

### 6.2 启动应用

```bash
# 在仓库根目录执行
mvn -pl spring-ai-stabilityai -am package
java -jar spring-ai-stabilityai/target/spring-ai-stabilityai-1.0.0-SNAPSHOT.jar
```

### 6.3 简单测试

```bash
curl -G "http://localhost:8080/v1/generate" \
  --data-urlencode "message=Hello world"
```

### 6.4 性能基准

**待补充**：Stability AI 官方暂未提供公开的性能基准数据。

如需了解模型性能信息，请访问：

- Stability AI 官方文档：https://platform.stability.ai/docs
- Stable Diffusion 基准测试：https://platform.stability.ai/docs/benchmarking

## 七、最佳实践

1. **提示词设计**：描述越具体，生成效果越好
2. **尺寸选择**：根据用途选择合适的宽高比
3. **批量控制**：一次生成不超过4张图片
4. **安全检查**：对提示词进行合规性检查
5. **成本控制**：根据预算合理使用API

### 7.1 生成质量问题

**Q: 生成的图片质量不高怎么办？**

- 提供更详细和具体的描述
- 选择合适的模型和尺寸
- 调整生成参数（如果支持）
- 参考提示词设计指南

**Q: 如何生成特定风格的图片？**

在提示词中明确说明风格，例如：

- "印象派风格的风景画"
- "赛博朋克风格的城市夜景"
- "水彩画风格的花卉"

### 7.2 API 使用问题

**Q: API 调用失败怎么办？**

- 检查 API 密钥是否正确设置
- 确认网络连接正常
- 查看是否达到使用限额
- 检查提示词是否符合要求

**Q: 如何降低 API 使用成本？**

- 使用较小的图片尺寸
- 减少批量生成数量
- 缓存常用生成结果
- 使用本地模型替代云服务

## 八、相关资源

- Spring AI Image Client：https://docs.spring.io/spring-ai/reference/api/imageclient.html
- Stability AI 文档：https://platform.stability.ai/docs
- Stable Diffusion 模型：https://stability.ai/
- 示例模块：spring-ai-stabilityai

### 8.1 许可证

本项目的许可说明见[仓库 README](../../README.md#-许可证)。

### 8.2 致谢

感谢以下组织和项目：

- **Stability AI**：提供 Stable Diffusion 等先进的开源图像生成模型，推动 AI 图像生成技术的民主化
- **Spring AI 团队**：构建了简洁易用的 Spring AI 框架，为 Java 开发者集成 AI 能力提供了优秀的抽象层
- **Spring Boot 团队**：打造了强大的 Java 应用开发框架，为微服务开发提供了坚实基础
- **开源社区**：所有为 Spring AI 和 Stable Diffusion 生态贡献代码的开发者和研究者

正是这些优秀的工具和社区贡献，让图片生成技术在 Java 应用中变得如此简单易用。

## 九、扩展场景

- **产品原型设计**：快速生成 UI 概念图，帮助产品经理和设计师快速验证想法，缩短设计迭代周期
- **营销素材制作**：自动化生成广告 banner、社交媒体配图、宣传册插图等，降低设计成本
- **游戏美术资产**：批量生成角色设计、场景概念图、道具图标等游戏资源，提升美术生产效率
