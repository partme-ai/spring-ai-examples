# 28、Spring AI 增强扩展：生成式人工智能技术栈（GenAI Stack）：Neo4j、LangChain 与 Ollama

> 基于 Spring AI 框架实现完整的 GenAI Stack 集成，结合 Neo4j 图数据库、Ollama 本地模型，构建端到端的 RAG 应用，使用 Neo4j
> 做向量搜索。

---

## 一、项目概述

本项目展示如何使用 Spring AI 集成 GenAI Stack 的核心组件：Neo4j 图数据库、Ollama 本地模型运行时，构建强大的 RAG（检索增强生成）应用。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-rag-neo4j

**本地路径**：[`spring-ai-ollama-rag-neo4j/`](../../../spring-ai-ollama-rag-neo4j/)

**相关示例**：[Spring AI 集成 Neo4j](../../../spring-ai-ollama-rag-neo4j/)

GenAI Stack 中可以用 LangChain 串起检索和生成。这个 Java 示例用 Spring AI 来做这件事，没有引入 LangChain。

### 1.2 核心功能

- **向量存储**：使用 Neo4j 作为向量数据库，支持知识图谱和向量搜索
- **本地模型**：使用 Ollama 本地运行大语言模型和嵌入模型
- **RAG 应用**：完整的检索增强生成实现
- **知识图谱（扩展方向）**：结合图数据库的关系查询能力
- **统一集成**：Spring AI 提供的统一抽象接口

## 二、技术栈

| 技术栈      | 版本   | 说明               |
|-------------|--------|--------------------|
| Java        | 17+    | 编程语言           |
| Spring Boot | 4.2.0  | 基础框架           |
| Spring AI   | 2.1.0  | AI 能力集成        |
| Neo4j       | 5.15+  | 图数据库与向量存储 |
| Ollama      | Latest | 本地模型运行时     |

### 2.1 开发环境

确保已安装：

- JDK 17+
- Maven 3.8+
- IntelliJ IDEA 或 Eclipse
- Docker（用于运行 Neo4j）
- Ollama（本地模型运行环境）

## 三、核心架构

### 3.1 GenAI Stack 技术组件简介

GenAI Stack 集成了多个优秀的开源项目，为生成式 AI 应用提供完整的技术栈。

### 3.2 核心组件对比

| 组件      | 职责               | 特点                             |
|-----------|--------------------|----------------------------------|
| Neo4j     | 图数据库与向量存储 | 支持知识图谱、向量搜索、关系查询 |
| Ollama    | 本地模型运行时     | 支持多种开源 LLM 和嵌入模型      |
| Spring AI | AI 应用开发框架    | 统一抽象、简化集成、Spring 生态  |

### 3.3 技术架构

GenAI Stack 的典型架构：

1. **数据层**：Neo4j 存储文档向量和知识图谱
2. **模型层**：Ollama 提供 LLM 和嵌入能力
3. **应用层**：Spring AI 集成各组件，提供业务逻辑
4. **接口层**：REST API 或 Web 界面提供服务

### 3.4 项目结构

项目中，[SpringAiOllamaApplication](../../../spring-ai-ollama-rag-neo4j/src/main/java/io/github/partmeai/ollama/SpringAiOllamaApplication.java)
通过 `@Import(RagConfiguration.class)`
引入公共模块的 [RagController](../../../spring-ai-common/src/main/java/io/github/partmeai/examples/rag/RagController.java)
，负责文档写入、检索和问答。

如果想自己写一个支持批量添加文档的应用，可以按下面的结构新建 `spring-ai-genai-stack`，沿用 Neo4j 模块的父 POM，改用自己的
`artifactId`。直接运行仓库里的项目，准备好第 4.1～4.2 节的服务后，可以跳到第 6 节。

```
spring-ai-genai-stack/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io/
│   │   │       └── github/
│   │   │           └── partmeai/
│   │   │               └── genai/
│   │   │                   ├── SpringAiGenAIStackApplication.java
│   │   │                   ├── controller/
│   │   │                   │   └── RagController.java
│   │   │                   ├── service/
│   │   │                   │   └── RagService.java
│   │   │                   └── config/
│   │   │                       └── Neo4jConfig.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
└── pom.xml
```

### 3.5 核心类说明

| 类名          | 职责            |
|---------------|-----------------|
| RagService    | RAG 业务逻辑    |
| RagController | REST API 控制器 |
| Neo4jConfig   | Neo4j 配置      |

## 四、实现步骤

### 4.1 Neo4j 安装和配置

使用 Docker 启动一个供实验用的空库。先设置环境变量 `NEO4J_PASSWORD`，下面的应用和 Neo4j 使用同一密码。

```bash
# 拉取并启动 Neo4j
docker run -d \
  --name neo4j \
  -p 7474:7474 \
  -p 7687:7687 \
  -e NEO4J_AUTH=neo4j/${NEO4J_PASSWORD} \
  -e NEO4J_PLUGINS='["apoc", "graph-data-science"]' \
  neo4j:5.15-community
```

访问 Neo4j 浏览器：http://localhost:7474

- 用户名：neo4j
- 密码：`NEO4J_PASSWORD` 的值

### 4.2 Ollama 安装和配置

```bash
# 安装 Ollama
curl -fsSL https://ollama.com/install.sh | sh

# 启动服务
ollama serve

# 在另一个终端拉取项目默认使用的模型
ollama pull qwen3:0.6b
ollama pull mxbai-embed-large
```

### 4.3 Maven 依赖

项目的 [pom.xml](../../../spring-ai-ollama-rag-neo4j/pom.xml) 中已引入以下依赖，版本由父项目统一管理。

```xml
<dependencies>
    <!-- For Spring AI Common -->
    <dependency>
        <groupId>com.github.partmeai</groupId>
        <artifactId>spring-ai-common</artifactId>
        <version>${revision}</version>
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
    <!-- For LLM Observe: Spring-AI + LangFuse + Byte Buddy + AOP
    <dependency>
       <groupId>org.springframework.ai</groupId>
       <artifactId>spring-ai-langfuse-spring-boot-starter</artifactId>
    </dependency> -->
    <!-- For Chat Memory -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-chat-memory-repository-neo4j</artifactId>
    </dependency>
    <!-- For Vector Store  -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-vector-store-neo4j</artifactId>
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
        <artifactId>testcontainers-neo4j</artifactId>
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

### 4.4 应用配置

项目的 [application.properties](../../../spring-ai-ollama-rag-neo4j/src/main/resources/application.properties) 配置了
Ollama，Neo4j 的地址和认证信息需要另外提供。下面把它们一起写到扩展示例的 `application.yml` 中。

```yaml
spring:
  application:
    name: spring-ai-genai-stack
  
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: ${OLLAMA_CHAT_MODEL:qwen3:0.6b}
          temperature: 0.7
      embedding:
        options:
          model: ${OLLAMA_EMBED_MODEL:mxbai-embed-large}
  
  neo4j:
    uri: bolt://localhost:7687
    authentication:
      username: neo4j
      password: ${NEO4J_PASSWORD}

server:
  port: 8080
```

### 4.5 Neo4j 配置

```java
package io.github.partmeai.genai.config;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.neo4j.Neo4jVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Neo4jConfig {
    
    @Value("${spring.neo4j.uri}")
    private String neo4jUri;
    
    @Value("${spring.neo4j.authentication.username}")
    private String neo4jUsername;
    
    @Value("${spring.neo4j.authentication.password}")
    private String neo4jPassword;
    
    @Bean
    public Driver neo4jDriver() {
        return GraphDatabase.driver(
                neo4jUri,
                AuthTokens.basic(neo4jUsername, neo4jPassword)
        );
    }
    
    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel, Driver driver) {
        return Neo4jVectorStore.builder(driver, embeddingModel)
                .embeddingDimension(1024)
                .label("Document")
                .embeddingProperty("embedding")
                .indexName("vector-index")
                .initializeSchema(true)
                .build();
    }
}
```

### 4.6 RAG 服务

```java
package io.github.partmeai.genai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RagService {
    
    private final VectorStore vectorStore;
    private final ChatClient chatClient;
    
    public RagService(VectorStore vectorStore, ChatClient.Builder builder) {
        this.vectorStore = vectorStore;
        this.chatClient = builder.build();
    }
    
    public void addDocuments(List<Map<String, String>> docs) {
        List<Document> documents = docs.stream()
                .map(doc -> new Document(
                        doc.get("content"),
                        Map.of(
                                "source", doc.getOrDefault("source", "unknown"),
                                "category", doc.getOrDefault("category", "general")
                        )
                ))
                .toList();
        
        vectorStore.add(documents);
    }
    
    public Map<String, Object> query(String question) {
        List<Document> relevantDocs = vectorStore.similaritySearch(
                SearchRequest.builder().query(question).topK(3).build()
        );
        
        String context = relevantDocs.stream()
                .map(doc -> String.format("- %s (来源: %s)", 
                        doc.getText(),
                        doc.getMetadata().get("source")))
                .collect(Collectors.joining("\n"));
        
        String systemPrompt = String.format("""
                你是一个智能助手。请根据以下相关信息回答用户的问题。
                如果上下文中没有相关信息，请说明你无法从提供的上下文中找到答案。
                
                相关信息：
                %s
                """, context);
        
        String response = chatClient.prompt()
                .system(systemPrompt)
                .user(question)
                .call()
                .content();
        
        return Map.of(
                "question", question,
                "context", context,
                "answer", response,
                "sourceDocuments", relevantDocs.stream()
                        .map(doc -> Map.of(
                                "content", doc.getText(),
                                "metadata", doc.getMetadata()
                        ))
                        .toList()
        );
    }
    
    public List<Document> searchSimilar(String query, int topK) {
        return vectorStore.similaritySearch(
                SearchRequest.builder().query(query).topK(topK).build()
        );
    }
}
```

### 4.7 REST 控制器

```java
package io.github.partmeai.genai.controller;

import io.github.partmeai.genai.service.RagService;
import org.neo4j.driver.Driver;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rag")
public class RagController {
    
    private final RagService ragService;
    
    private final Driver driver;

    public RagController(RagService ragService, Driver driver) {
        this.ragService = ragService;
        this.driver = driver;
    }

    @GetMapping("/stats")
    public Map<String, Long> getGraphStats() {
        try (org.neo4j.driver.Session session = driver.session()) {
            long count = session.run("MATCH (d:Document) RETURN count(d) AS total")
                    .single().get("total").asLong();
            return Map.of("documents", count);
        }
    }
    
    @PostMapping("/documents")
    public Map<String, String> addDocuments(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<Map<String, String>> docs = (List<Map<String, String>>) request.get("documents");
        ragService.addDocuments(docs);
        
        return Map.of("status", "success", "message", "Documents added");
    }
    
    @PostMapping("/query")
    public Map<String, Object> query(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        return ragService.query(question);
    }
    
    @GetMapping("/search")
    public List<Document> search(@RequestParam String query,
                                  @RequestParam(defaultValue = "5") int topK) {
        return ragService.searchSimilar(query, topK);
    }
}
```

### 4.8 主应用类

```java
package io.github.partmeai.genai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringAiGenAIStackApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(SpringAiGenAIStackApplication.class, args);
    }
}
```

### 4.9 部署方式

#### 4.9.1 本地运行

本节和第 5 节使用手写的 `spring-ai-genai-stack`。默认嵌入模型对应 1024 维，换模型时要核对向量维度并使用匹配的索引。

```bash
# 启动 Neo4j
docker start neo4j

# 确保 Ollama 正在运行
ollama serve

# 在另一个终端，从仓库根目录安装公共模块再启动手写示例
mvn -pl spring-ai-common -am install -DskipTests
cd spring-ai-genai-stack
mvn spring-boot:run
```

#### 4.9.2 Docker Compose 部署

在手写应用目录下准备好打包应用的 `Dockerfile`，再创建 `docker-compose.yml`。使用 `host.docker.internal` 访问宿主机上的
Ollama，要确保容器能访问这个地址。

```yaml
version: '3.8'
services:
  neo4j:
    image: neo4j:5.15-community
    ports:
      - "7474:7474"
      - "7687:7687"
    environment:
      - NEO4J_AUTH=neo4j/${NEO4J_PASSWORD}
      - NEO4J_PLUGINS=["apoc", "graph-data-science"]
    volumes:
      - neo4j_data:/data

  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - NEO4J_PASSWORD=${NEO4J_PASSWORD}
      - SPRING_NEO4J_URI=bolt://neo4j:7687
      - SPRING_AI_OLLAMA_BASE_URL=http://host.docker.internal:11434
    depends_on:
      - neo4j

volumes:
  neo4j_data:
```

---

## 五、完整示例

### 5.1 API 接口说明

#### 5.1.1 接口总览

| 接口       | 方法 | 路径                 | 说明                     |
|------------|------|----------------------|--------------------------|
| 添加文档   | POST | `/api/rag/documents` | 添加文档到向量存储       |
| RAG 查询   | POST | `/api/rag/query`     | 使用 RAG 进行查询        |
| 相似度搜索 | GET  | `/api/rag/search`    | 执行相似度搜索           |
| 文档统计   | GET  | `/api/rag/stats`     | 统计 `Document` 节点数量 |

#### 5.1.2 接口使用示例

##### 添加文档

```bash
curl -X POST http://localhost:8080/api/rag/documents \
  -H "Content-Type: application/json" \
  -d '{
    "documents": [
      {
        "content": "Spring Boot 是一个快速开发框架，用于构建生产级别的应用。",
        "source": "spring-boot-docs",
        "category": "framework"
      },
      {
        "content": "Spring AI 提供了与各种 AI 模型的集成，包括 OpenAI、Ollama 等。",
        "source": "spring-ai-docs",
        "category": "ai"
      },
      {
        "content": "Neo4j 是一个图形数据库，支持向量搜索和复杂关系查询。",
        "source": "neo4j-docs",
        "category": "database"
      },
      {
        "content": "Ollama 是一个本地运行大语言模型的工具，支持多种开源模型。",
        "source": "ollama-docs",
        "category": "tool"
      }
    ]
  }'
```

##### RAG 查询

```bash
curl -X POST http://localhost:8080/api/rag/query \
  -H "Content-Type: application/json" \
  -d '{"question": "什么是 Spring AI？"}'
```

响应：

```json
{
  "question": "什么是 Spring AI？",
  "context": "...",
  "answer": "Spring AI 是一个用于 AI 应用开发的框架...",
  "sourceDocuments": [{"content": "...", "metadata": {"source": "spring-ai-docs"}}]
}
```

##### 相似度搜索

```bash
curl -G "http://localhost:8080/api/rag/search" --data-urlencode "query=Spring 框架" -d "topK=3"
```

### 5.2 Python 客户端

```python
import requests
import json

class GenAIStackClient:
    def __init__(self, base_url="http://localhost:8080"):
        self.base_url = base_url
    
    def add_documents(self, documents):
        response = requests.post(
            f"{self.base_url}/api/rag/documents",
            json={"documents": documents}
        )
        return response.json()
    
    def query(self, question):
        response = requests.post(
            f"{self.base_url}/api/rag/query",
            json={"question": question}
        )
        return response.json()
    
    def search(self, query, top_k=5):
        response = requests.get(
            f"{self.base_url}/api/rag/search",
            params={"query": query, "topK": top_k}
        )
        return response.json()

client = GenAIStackClient()

# 添加示例文档
documents = [
    {
        "content": "Spring Boot 是一个快速开发框架，用于构建生产级别的应用。",
        "source": "doc1",
        "category": "framework"
    },
    {
        "content": "Spring AI 提供了与各种 AI 模型的集成，包括 OpenAI、Ollama 等。",
        "source": "doc2",
        "category": "ai"
    },
    {
        "content": "Neo4j 是一个图形数据库，支持向量搜索和复杂关系查询。",
        "source": "doc3",
        "category": "database"
    }
]

print("Adding documents...")
result = client.add_documents(documents)
print(result)

# RAG 查询
print("\nQuerying...")
result = client.query("什么是 Spring AI？")
print(f"Question: {result['question']}")
print(f"Answer: {result['answer']}")

# 相似度搜索
print("\nSearching...")
results = client.search("Spring 框架", top_k=2)
for i, doc in enumerate(results):
    print(f"\nResult {i+1}:")
    print(f"Content: {doc['text']}")
    print(f"Metadata: {doc['metadata']}")
```

### 5.3 Java 客户端示例

```java
import org.springframework.web.client.RestTemplate;
import java.util.Map;

public class GenAIClient {

    private static final String BASE_URL = "http://localhost:8080/api";
    private final RestTemplate restTemplate = new RestTemplate();

    public String queryWithGraph(String question) {
        String url = BASE_URL + "/rag/query";
        return restTemplate.postForObject(url, Map.of("question", question), String.class);
    }

    public Map<String, Object> getGraphStats() {
        return restTemplate.getForObject(BASE_URL + "/rag/stats", Map.class);
    }
}
```

## 六、测试方法

### 6.1 前置检查

```bash
# 检查 Neo4j 是否运行
docker ps | grep neo4j

# 检查 Ollama 是否运行
curl http://localhost:11434/api/tags
```

### 6.2 启动应用

现在直接运行仓库里的 Neo4j 模块。在仓库根目录执行以下命令，使用第 4.1 节的实验库。开启 `initialize-schema`
会在库中初始化索引，已有索引时先确认名称和维度是否匹配。

```bash
export SPRING_NEO4J_URI=bolt://localhost:7687
export SPRING_NEO4J_AUTHENTICATION_USERNAME=neo4j
export SPRING_NEO4J_AUTHENTICATION_PASSWORD="$NEO4J_PASSWORD"
mvn -pl spring-ai-ollama-rag-neo4j -am package
java -jar spring-ai-ollama-rag-neo4j/target/spring-ai-ollama-rag-neo4j-1.0.0-SNAPSHOT.jar \
  --spring.ai.vectorstore.neo4j.embedding-dimension=1024 \
  --spring.ai.vectorstore.neo4j.initialize-schema=true
```

### 6.3 简单测试

项目接口的前缀是 `/ai/rag`，每次提交一个文本片段。先记下返回的 `id`，再看检索结果和回答的 `sources` 中有没有这条记录。

```bash
curl -fsS -X POST http://localhost:8080/ai/rag/documents \
  -H 'Content-Type: application/json' \
  -d '{"text":"Spring AI 是一个用于 AI 应用开发的框架。"}'
curl -fsS -G http://localhost:8080/ai/rag/search \
  --data-urlencode 'query=什么是 Spring AI？' -d 'topK=1'
curl -fsS -G http://localhost:8080/ai/rag/ask \
  --data-urlencode 'query=什么是 Spring AI？' -d 'topK=1'
```

如果运行的是第 4.9 节的扩展示例，使用下面的 POST 请求。

```bash
curl -X POST http://localhost:8080/api/rag/query \
  -H "Content-Type: application/json" \
  -d '{"question": "Hello"}'
```

### 6.4 性能基准

> ⚠️ 注：性能基准数据待补充。如需性能数据，请参考 [Neo4j 官方文档](https://neo4j.com/docs/)
> 或 [Ollama 官方文档](https://ollama.com/docs)。

## 七、最佳实践

1. **文档分块**：对长文档进行合理分块，提高检索精度
2. **元数据管理**：为文档添加丰富的元数据，便于筛选和过滤
3. **索引优化**：根据查询模式优化 Neo4j 索引配置
4. **缓存策略**：对频繁查询结果进行缓存
5. **监控告警**：监控 Neo4j 和 Ollama 的运行状态
6. **备份恢复**：定期备份 Neo4j 数据

### 7.1 组件推荐

| 场景       | 推荐配置                                |
|------------|-----------------------------------------|
| 小规模应用 | Neo4j Community + Ollama Llama 3.1:8b   |
| 中等规模   | Neo4j Enterprise + Ollama Llama 3.1:70b |
| 生产环境   | Neo4j Aura + 托管 LLM 服务              |

### 7.2 Neo4j 连接问题

**Q: 无法连接到 Neo4j 怎么办？**

- 确认 Docker 容器正在运行：`docker ps`
- 检查端口 7687 是否可访问
- 确认用户名密码配置正确
- 查看 Neo4j 日志：`docker logs neo4j`

**Q: Neo4j 向量索引创建失败怎么办？**

- 先核对 Neo4j 版本是否支持当前向量索引语法
- 检查 APOC 插件是否正确安装
- 查看初始化日志确认错误原因

### 7.3 RAG 效果问题

**Q: 检索结果不准确怎么办？**

- 调整 topK 参数值
- 优化文档分块策略
- 考虑使用更高质量的嵌入模型
- 调整查询文本，使其更具体

**Q: 生成的答案不相关怎么办？**

- 优化系统提示词
- 增加检索到的文档数量
- 确认检索到的文档确实包含相关信息
- 调整 LLM 的温度参数

---

## 八、相关资源

- Spring AI Neo4j Vector Store：https://docs.spring.io/spring-ai/reference/api/vectorstores/neo4j-vector-store.html
- Neo4j 官方文档：https://neo4j.com/docs/
- Ollama 官方文档：https://ollama.ai/docs
- 示例模块：spring-ai-ollama-rag-neo4j

### 8.1 许可证

本项目的许可说明见[仓库 README](../../../README.md#-许可证)。

### 8.2 致谢

- **感谢 Neo4j 团队** 提供强大的图数据库和向量搜索能力
- **感谢 Ollama 团队** 提供简单易用的本地模型运行环境
- **感谢 Spring AI 团队** 提供完善的 AI 能力集成框架
- **感谢开源社区** 提供丰富的技术资源

## 九、扩展场景

- 企业知识库问答系统
- 知识图谱驱动的智能搜索
- 复杂关系数据的智能查询
- 隐私敏感的本地 AI 应用
- 端到端的 AI 应用开发
