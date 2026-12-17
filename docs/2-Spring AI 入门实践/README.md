# Spring AI 入门实践

> 基于 Spring Boot 3.5.6 和 Spring AI 1.1.4 的完整学习指南（具体版本以仓库根 [`pom.xml`](../../pom.xml) 中
> `spring-boot-starter-parent` / `spring-ai.version` 为准）。 **权威文档**
> 请优先查阅 [Spring AI Reference](https://docs.spring.io/spring-ai/reference/index.html)。

## 📚 文章目录

先完成[环境准备与快速开始](../1-Spring%20AI%20基础教程/1、Spring%20AI%20基础教程：环境准备与快速开始.md)。下面 34
篇按学习顺序排列。第一次学习可以先读 14 篇主线，再选读 20 篇配套实践。

### 第一阶段：文本生成与对话

| 篇号 | 文章                                                                                                   | 阅读建议 | 对应模块或说明                                                      |
|------|--------------------------------------------------------------------------------------------------------|----------|---------------------------------------------------------------------|
| 1    | [文本生成（Chat Completion API）](1、Spring%20AI%20入门实践：文本生成（Chat%20Completion%20API）.md)   | 主线     | [`spring-ai-ollama-generation`](../../spring-ai-ollama-generation/) |
| 2    | [多轮对话与会话记忆（Chat Memory）](2、Spring%20AI%20入门实践：多轮对话与会话记忆（Chat%20Memory）.md) | 主线     | [`spring-ai-ollama-chat`](../../spring-ai-ollama-chat/)             |
| 3    | [提示工程（Prompt Engineering）](3、Spring%20AI%20入门实践：提示工程（Prompt%20Engineering）.md)       | 主线     | [`spring-ai-ollama-prompt`](../../spring-ai-ollama-prompt/)         |

### 第二阶段：工具调用与智能体

| 篇号 | 文章                                                                                     | 阅读建议 | 对应模块或说明                                              |
|------|------------------------------------------------------------------------------------------|----------|-------------------------------------------------------------|
| 4    | [工具调用（Tool Calling）](4、Spring%20AI%20入门实践：工具调用（Tool%20Calling）.md)     | 主线     | [`spring-ai-ollama-tools`](../../spring-ai-ollama-tools/)   |
| 4.1  | [基于 Ollama 实现工具调用](4.1、Spring%20AI%20入门实践：基于%20Ollama%20实现工具调用.md) | 配套     | [`spring-ai-ollama-tools`](../../spring-ai-ollama-tools/)   |
| 5    | [智能体（Agents）](5、Spring%20AI%20入门实践：智能体（Agents）.md)                       | 主线     | [`spring-ai-ollama-agents`](../../spring-ai-ollama-agents/) |
| 5.1  | [基于 Ollama 实现智能体](5.1、Spring%20AI%20入门实践：基于%20Ollama%20实现智能体.md)     | 配套     | [`spring-ai-ollama-agents`](../../spring-ai-ollama-agents/) |
| 6    | [模型上下文协议（MCP）](6、Spring%20AI%20入门实践：模型上下文协议（MCP）.md)             | 主线     | `spring-ai-ollama-mcp-*`                                    |

### 第三阶段：文本嵌入与检索增强生成

| 篇号 | 文章                                                                                             | 阅读建议 | 对应模块或说明                                                      |
|------|--------------------------------------------------------------------------------------------------|----------|---------------------------------------------------------------------|
| 7    | [文本嵌入（Embeddings）](7、Spring%20AI%20入门实践：文本嵌入（Embeddings）.md)                   | 主线     | [`spring-ai-ollama-embedding`](../../spring-ai-ollama-embedding/)   |
| 8    | [向量数据库（Vector Databases）](8、Spring%20AI%20入门实践：向量数据库（Vector%20Databases）.md) | 主线     | `spring-ai-ollama-rag-*`                                            |
| 9    | [检索增强生成（RAG）](9、Spring%20AI%20入门实践：检索增强生成（RAG）.md)                         | 主线     | [`spring-ai-ollama-rag-chroma`](../../spring-ai-ollama-rag-chroma/) |

### 第四阶段：检索增强生成（RAG） 与向量数据库实践（配套选读）

RAG 教程使用 Chroma，配套实践见第 9.2 篇。其他向量库按项目需要选读，公共接口和验证方法见 [RAG 共用说明](RAG-SHARED.md)。

| 篇号 | 文章                                                                                                                                      | 对应模块或说明                                                                    |
|------|-------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------|
| 9.1  | [检索增强生成（RAG） 与 PGvector 向量数据库](9.1、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20PGvector%20向量数据库.md)            | [`spring-ai-ollama-rag-pgvector`](../../spring-ai-ollama-rag-pgvector/)           |
| 9.2  | [检索增强生成（RAG） 与 Chroma 向量数据库](9.2、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20Chroma%20向量数据库.md)                | [`spring-ai-ollama-rag-chroma`](../../spring-ai-ollama-rag-chroma/)               |
| 9.3  | [检索增强生成（RAG） 与 Milvus 向量数据库](9.3、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20Milvus%20向量数据库.md)                | [`spring-ai-ollama-rag-milvus`](../../spring-ai-ollama-rag-milvus/)               |
| 9.4  | [检索增强生成（RAG） 与 Neo4j 向量数据库](9.4、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20Neo4j%20向量数据库.md)                  | [`spring-ai-ollama-rag-neo4j`](../../spring-ai-ollama-rag-neo4j/)                 |
| 9.5  | [检索增强生成（RAG） 与 Pinecone 向量数据库](9.5、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20Pinecone%20向量数据库.md)            | [`spring-ai-ollama-rag-pinecone`](../../spring-ai-ollama-rag-pinecone/)           |
| 9.6  | [检索增强生成（RAG） 与 Qdrant 向量数据库](9.6、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20Qdrant%20向量数据库.md)                | [`spring-ai-ollama-rag-qdrant`](../../spring-ai-ollama-rag-qdrant/)               |
| 9.7  | [检索增强生成（RAG） 与 Redis Vector Search](9.7、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20Redis%20Vector%20Search.md)          | [`spring-ai-ollama-rag-redis`](../../spring-ai-ollama-rag-redis/)                 |
| 9.8  | [检索增强生成（RAG） 与 Weaviate 向量数据库](9.8、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20Weaviate%20向量数据库.md)            | [`spring-ai-ollama-rag-weaviate`](../../spring-ai-ollama-rag-weaviate/)           |
| 9.9  | [检索增强生成（RAG） 与 Cassandra 向量数据库](9.9、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20Cassandra%20向量数据库.md)          | [`spring-ai-ollama-rag-cassandra`](../../spring-ai-ollama-rag-cassandra/)         |
| 9.10 | [检索增强生成（RAG） 与 Couchbase 向量数据库](9.10、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20Couchbase%20向量数据库.md)         | [`spring-ai-ollama-rag-couchbase`](../../spring-ai-ollama-rag-couchbase/)         |
| 9.11 | [检索增强生成（RAG） 与 Elasticsearch 向量数据库](9.11、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20Elasticsearch%20向量数据库.md) | [`spring-ai-ollama-rag-elasticsearch`](../../spring-ai-ollama-rag-elasticsearch/) |
| 9.12 | [检索增强生成（RAG） 与 MongoDB 向量数据库](9.12、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20MongoDB%20向量数据库.md)             | [`spring-ai-ollama-rag-mongodb`](../../spring-ai-ollama-rag-mongodb/)             |
| 9.13 | [检索增强生成（RAG） 与 OpenSearch 向量数据库](9.13、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20OpenSearch%20向量数据库.md)       | [`spring-ai-ollama-rag-opensearch`](../../spring-ai-ollama-rag-opensearch/)       |
| 9.14 | [检索增强生成（RAG） 与 GemFire 向量数据库](9.14、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20GemFire%20向量数据库.md)             | [`spring-ai-ollama-rag-gemfire`](../../spring-ai-ollama-rag-gemfire/)             |
| 9.15 | [检索增强生成（RAG） 与 MariaDB 向量数据库](9.15、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20MariaDB%20向量数据库.md)             | [`spring-ai-ollama-rag-mariadb`](../../spring-ai-ollama-rag-mariadb/)             |
| 9.16 | [检索增强生成（RAG） 与 Oracle 向量数据库](9.16、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20Oracle%20向量数据库.md)               | [`spring-ai-ollama-rag-oracle`](../../spring-ai-ollama-rag-oracle/)               |
| 9.17 | [检索增强生成（RAG） 与 Typesense 向量数据库](9.17、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20Typesense%20向量数据库.md)         | [`spring-ai-ollama-rag-typesense`](../../spring-ai-ollama-rag-typesense/)         |

### 第五阶段：多模态应用

| 篇号 | 文章                                                                                                        | 阅读建议 | 对应模块或说明                                              |
|------|-------------------------------------------------------------------------------------------------------------|----------|-------------------------------------------------------------|
| 10   | [基于 Stability AI 实现图片生成](10、Spring%20AI%20入门实践：基于%20Stability%20AI%20实现图片生成.md)       | 主线     | [`spring-ai-stabilityai`](../../spring-ai-stabilityai/)     |
| 11   | [基于 Ollama 实现图像识别（Vision）](11、Spring%20AI%20入门实践：基于%20Ollama%20实现图像识别（Vision）.md) | 主线     | [`spring-ai-ollama-vision`](../../spring-ai-ollama-vision/) |
| 12   | [语音与音频处理](12、Spring%20AI%20入门实践：语音与音频处理.md)                                             | 主线     | `spring-ai-ollama-audio-*`                                  |

### 第六阶段：模型微调

| 篇号 | 文章                                                                                                          | 阅读建议 | 对应模块或说明                                                        |
|------|---------------------------------------------------------------------------------------------------------------|----------|-----------------------------------------------------------------------|
| 13   | [微调模型的部署与调用](13、Spring%20AI%20入门实践：微调模型的部署与调用.md)                                   | 主线     | [`spring-ai-ollama-fine-tuning`](../../spring-ai-ollama-fine-tuning/) |
| 14   | [基于 SmolLM2 和 LoRA 实现模型微调](14、Spring%20AI%20入门实践：基于%20SmolLM2%20和%20LoRA%20实现模型微调.md) | 主线     | [`spring-ai-ollama-fine-tuning`](../../spring-ai-ollama-fine-tuning/) |
| 14.1 | [模型微调的 18 个实验](14.1、Spring%20AI%20入门实践：模型微调的%2018%20个实验.md)                             | 配套     | [`spring-ai-ollama-fine-tuning`](../../spring-ai-ollama-fine-tuning/) |

先学习如何调用已有的微调模型，再训练并部署 SmolLM2。18 个实验沿用第 14 篇的 Python 环境和模型。

## 🎯 学习目标

### 知识目标

- 掌握 Spring AI 核心概念和 API
- 理解 AI 应用开发的最佳实践
- 学会集成各种 AI 模型和服务
- 掌握 RAG 和向量数据库的使用

### 技能目标

- 能够独立开发 Spring AI 应用
- 掌握多模态 AI 能力集成
- 学会构建智能代理和工具调用
- 具备 AI 应用性能优化能力

### 项目目标

- 完成 14 篇主线文章的学习
- 构建完整的 AI 应用示例
- 形成可复用的开发模板
- 建立最佳实践指南

## 📖 学习路径

- **基础阶段**　掌握文本生成、多轮对话、提示工程和工具调用，完成对话与工具示例。
- **进阶阶段**　学习智能体、MCP、文本嵌入、向量数据库和 RAG，搭建智能文档助手。
- **高级阶段**
  　学习图片生成、图像识别、语音处理和模型微调。监控、调用追踪和进阶训练见[增强扩展](../3-Spring%20AI%20增强扩展/README.md)。

## 🛠️ 技术栈

### 核心框架

- **Spring Boot 3.5.6** — 应用框架（见父 POM）
- **Spring AI 1.1.4** — AI 集成框架（`spring-ai.version`）
- **Java 17** — 编程语言

### AI 模型

- **Ollama** — 本地推理
- **OpenAI / Azure / Anthropic / Bedrock** 等 — 云厂商示例模块
- **Stability AI** 等 — 图像示例

### 向量数据库（示例覆盖）

- **Chroma、Elasticsearch、Redis、PgVector、Milvus** 等 — 见各 `spring-ai-ollama-rag-*` 模块

### 开发工具

- **Maven** — 构建
- **Docker** — 可选，用于向量库 / 中间件
- **Prometheus / Langfuse** — 可观测性示例

## 📁 项目结构（文档与示例）

```
spring-ai-examples/
├── docs/
│   ├── README.md                                    # 文档总入口（四层归类）
│   ├── 1-Spring AI 基础教程/                        # 环境准备与快速开始
│   ├── 2-Spring AI 入门实践/                        # 14 篇主线、20 篇配套实践及 RAG-SHARED.md
│   ├── 3-Spring AI 增强扩展/                        # 七个专题
│   ├── 4-Spring AI 项目实践/                        # 业务案例与项目实践
│   ├── README-TEMPLATE.md、architecture-diagrams.md
│   └── …
├── spring-ai-ollama-generation/
├── spring-ai-ollama-chat/
├── …
└── pom.xml
```

## 🚀 快速开始

### 1. 环境准备

```bash
java -version
mvn -version
# 可选：本地 Ollama
curl -fsSL https://ollama.com/install.sh | sh
```

### 2. 进入工程

```bash
cd spring-ai-examples
```

### 3. 运行示例（节选）

```bash
cd spring-ai-ollama-generation && mvn spring-boot:run
cd ../spring-ai-ollama-chat && mvn spring-boot:run
```

### 4. 阅读顺序

按上方文章目录的顺序阅读。学完主线后，可按需选读[增强扩展](../3-Spring%20AI%20增强扩展/README.md)
或进入[项目实践](../4-Spring%20AI%20项目实践/README.md)。

## 📝 写作规范

1. **引言** — 背景与学习目标
2. **理论基础** — 核心概念
3. **环境准备** — JDK、Ollama、向量库/API Key 等
4. **官方文档** — [Spring AI Reference](https://docs.spring.io/spring-ai/reference/index.html) 相关章节链接
5. **代码与项目结构** — 须与 `spring-ai-examples` 中真实包路径、类名一致
6. **运行与验证** — `mvn spring-boot:run`、端口、接口或 Knife4j
7. **最佳实践与扩展阅读**

## 📄 许可证

本项目采用 MIT 许可证，详见 `LICENSE`。

---

[文档总目录](../README.md) · [基础教程](../1-Spring%20AI%20基础教程/README.md) · [增强扩展](../3-Spring%20AI%20增强扩展/README.md) · [项目实践](../4-Spring%20AI%20项目实践/README.md)
