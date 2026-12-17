# Spring AI 学习示例项目

> 基于 **Spring Boot 4.2.0** 与 **Spring AI 2.1.0**（版本以 `pom.xml` 中 `spring-boot-starter-parent` /
> `spring-ai.version` 为准）的多模块示例工程，覆盖 Chat、Embedding、RAG、Tool Calling、MCP、可观测性等能力。

**官方文档（验收与迁移请以官方为准）:** [Spring AI Reference](https://docs.spring.io/spring-ai/reference/index.html)

**本地教程（可选）:** [Spring AI 完整教程](https://wiki.hiwepy.com/docs/spring-ai) · **文档四层索引（基础 / 入门 / 增强 /
项目）:** [docs/README.md](docs/README.md)

**子模块 README 结构说明:** [docs/README-TEMPLATE.md](docs/README-TEMPLATE.md) · **RAG
共用说明:** [docs/2-Spring AI 入门实践/RAG-SHARED.md](docs/2-Spring%20AI%20入门实践/RAG-SHARED.md) · **架构图与调用链:**
见下文 [项目结构图与对象关系图](#项目结构图与对象关系图)

![Java](https://img.shields.io/badge/Java-17%2B-blue)
![Spring%20Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen)
![Spring%20AI](https://img.shields.io/badge/Spring%20AI-2.1.0-orange)

## 能力 → 模块 → Reference 章节（索引）

| Spring AI 能力域  | Reference 章节                                                                                                                                            | 示例模块（节选）                                                                   |
|-------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------|
| Chat / ChatClient | [Chat Model](https://docs.spring.io/spring-ai/reference/api/chatmodel.html)、[ChatClient](https://docs.spring.io/spring-ai/reference/api/chatclient.html) | `spring-ai-ollama-chat`、`spring-ai-openai`、`spring-ai-deepseek`                  |
| Embedding         | [Embeddings](https://docs.spring.io/spring-ai/reference/api/embeddings.html)                                                                              | `spring-ai-ollama-embedding`                                                       |
| RAG               | [RAG（ChatClient）](https://docs.spring.io/spring-ai/reference/api/chatclient.html#_retrieval_augmented_generation)                                       | `spring-ai-ollama-rag-*`                                                           |
| Vector Store      | [Vector Databases](https://docs.spring.io/spring-ai/reference/api/vectordbs.html)                                                                         | 同上                                                                               |
| Tool Calling      | [Tools](https://docs.spring.io/spring-ai/reference/api/tools.html)                                                                                        | `spring-ai-ollama-tools`                                                           |
| MCP               | [MCP](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html)                                                                               | `spring-ai-ollama-mcp-webmvc-*`、`spring-ai-ollama-mcp-webflux-*`                  |
| ETL / 文档        | [ETL Pipeline](https://docs.spring.io/spring-ai/reference/api/etl-pipeline.html)                                                                          | `spring-ai-ollama-embedding`（PDF 等）                                             |
| Observability     | [Observability](https://docs.spring.io/spring-ai/reference/observability/index.html)                                                                      | `spring-ai-ollama-observation-prometheus`、`spring-ai-ollama-observation-langfuse` |
| Structured Output | [Structured Output](https://docs.spring.io/spring-ai/reference/api/structured-output-converter.html)                                                      | 按模型能力选择 Structured Output Converter                                         |

各子模块的运行条件见[运行指南](docs/upgrade-acceptance.md)。RAG
向量库差异见 [docs/2-Spring AI 入门实践/RAG-SHARED.md](docs/2-Spring%20AI%20入门实践/RAG-SHARED.md)。

## 项目简介

本项目同时具备两重属性：

- Spring AI 学习示例：基于 Spring Boot 4.2.0 与 Spring AI 2.1.0（以父 `pom.xml` 为准），覆盖 AI 模型集成、Ollama 本地推理、RAG
  检索增强、语音处理、监控与日志，以及典型应用示例，具备文本、图像、语音等多模态能力。
- 博客文案配套：与博客文档一一对应，便于“实践代码 ↔
  教程文章”的同步学习与输出。详见文档：https://wiki.hiwepy.com/docs/spring-ai。

### 目录

- [📚 项目概述](#-项目概述)
- [🚀 快速开始](#-快速开始)
- [📦 项目结构](#-项目结构)
- [🎯 核心功能详解](#-核心功能详解)
- [🔗 与博客文案对应导航](#-与博客文案对应导航)
- [📖 学习路径](#-学习路径)
- [🔧 配置与部署](#-配置与部署)
- [💡 实际案例](#-实际案例)
- [📊 技术栈详情](#-技术栈详情)
- [🧪 测试与验证](#-测试与验证)
- [🐛 故障排除](#-故障排除)
- [🤝 贡献指南](#-贡献指南)
- [📚 参考资源](#-参考资源)
- [📄 许可证](#-许可证)

---

## 📚 项目概述

根构建聚合 67 个模块，包括 1 个共享库和 66 个 Spring Boot 应用。模型、向量库、MCP
客户端及服务端按应用独立运行。完整环境变量、实际接口及尚需外部服务的项目见[运行与验证指南](docs/upgrade-acceptance.md)。

## 🚀 快速开始

本地需要 JDK 17、Maven 和正在运行的 Ollama。先用 `ollama list` 查看模型，以下两个环境变量应填本机实际名称。生成和提示词测试访问真实模型。

```bash
export OLLAMA_CHAT_MODEL=qwen3:0.6b
export OLLAMA_EMBED_MODEL=mxbai-embed-large
mvn -B -ntp -pl spring-ai-ollama-generation -am package
java -jar spring-ai-ollama-generation/target/spring-ai-ollama-generation-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

在另一个终端验证响应中的 `success` 和 `generation`。

```bash
curl -fsS -H 'Content-Type: application/json' -d '{"message":"3+5 等于几？"}' http://127.0.0.1:8080/ai/generate
```

本次验证用的两个本机模型别名是 `spring-ai-chat:q8` 和 `spring-ai-embed:q8`
。首次运行建议先读[验证指南](docs/upgrade-acceptance.md)。

## 📦 项目结构

### 模块快速导航（常用）

- [spring-ai-ollama-chat](spring-ai-ollama-chat/) - 文本对话
- [spring-ai-ollama-generation](spring-ai-ollama-generation/) - 文本生成
- [spring-ai-ollama-rag-chroma](spring-ai-ollama-rag-chroma/) - RAG（Chroma）
- [spring-ai-ollama-vision](spring-ai-ollama-vision/) - 图像理解
- [spring-ai-ollama-tools](spring-ai-ollama-tools/) - 函数调用
- [spring-ai-ollama-observation-prometheus](spring-ai-ollama-observation-prometheus/) - 监控
- [spring-ai-ollama-agents](spring-ai-ollama-agents/) - 智能代理
- [spring-ai-sql](spring-ai-sql/) - SQL 生成

### 模块分类

下列树形结构与父工程 `pom.xml` 中 `<modules>` 一致（按「能力域」归类）；教程索引见 [docs/README.md](docs/README.md)。

```
spring-ai-examples/
├── pom.xml                                  # 父工程聚合与统一版本
├── docs/                                    # 教程（四层目录：1 基础 / 2 入门实践 / 3 增强扩展 / 4 项目实践）与 README-TEMPLATE 等
├── spring-ai-common/                        # 公共依赖模块
│
├── 【AI 模型集成与兼容网关 - 22 个模块】
│   ├── spring-ai-amazon-bedrock/            # AWS Bedrock
│   ├── spring-ai-anthropic/                 # Claude
│   ├── spring-ai-azure-openai/              # Azure OpenAI
│   ├── spring-ai-coze/                      # Coze / 扣子
│   ├── spring-ai-deepseek/                  # DeepSeek
│   ├── spring-ai-huaweiai-gallery/          # 华为云 Gallery
│   ├── spring-ai-huaweiai-pangu/            # 华为盘古
│   ├── spring-ai-huggingface/               # Hugging Face
│   ├── spring-ai-llmsfreeapi/               # LLMs Free API 聚合
│   ├── spring-ai-minimax/                   # MiniMax
│   ├── spring-ai-mistralai/                 # Mistral
│   ├── spring-ai-moonshotai/                # 月之暗面
│   ├── spring-ai-oci-genai-cohere/          # Oracle OCI GenAI / Cohere
│   ├── spring-ai-openai/                    # OpenAI
│   ├── spring-ai-qianfan/                   # 百度千帆
│   ├── spring-ai-qwen/                      # 阿里通义千问
│   ├── spring-ai-sensenova/                 # 商汤兼容网关
│   ├── spring-ai-stepfun/                   # 阶跃星辰
│   ├── spring-ai-stabilityai/               # Stability AI
│   ├── spring-ai-vertexai-gemini/           # Google Gemini
│   ├── spring-ai-watsonxai/                 # IBM watsonx.ai
│   └── spring-ai-zhipuai/                   # 智谱 AI
│
├── 【Ollama 核心功能 - 8 个模块】
│   ├── spring-ai-ollama-chat/               # 文本对话
│   ├── spring-ai-ollama-generation/         # 文本生成
│   ├── spring-ai-ollama-vision/             # 图像理解
│   ├── spring-ai-ollama-embedding/          # 向量嵌入
│   ├── spring-ai-ollama-tools/              # 函数调用
│   ├── spring-ai-ollama-agents/             # 智能代理
│   ├── spring-ai-ollama-prompt/             # 提示工程
│   └── spring-ai-ollama-fine-tuning/        # 模型微调
│
├── 【RAG 检索增强 - 17 个模块】
│   ├── spring-ai-ollama-rag-cassandra/
│   ├── spring-ai-ollama-rag-chroma/
│   ├── spring-ai-ollama-rag-couchbase/
│   ├── spring-ai-ollama-rag-elasticsearch/
│   ├── spring-ai-ollama-rag-gemfire/
│   ├── spring-ai-ollama-rag-mariadb/
│   ├── spring-ai-ollama-rag-milvus/
│   ├── spring-ai-ollama-rag-mongodb/
│   ├── spring-ai-ollama-rag-neo4j/
│   ├── spring-ai-ollama-rag-opensearch/
│   ├── spring-ai-ollama-rag-oracle/
│   ├── spring-ai-ollama-rag-pgvector/
│   ├── spring-ai-ollama-rag-pinecone/
│   ├── spring-ai-ollama-rag-qdrant/
│   ├── spring-ai-ollama-rag-redis/
│   ├── spring-ai-ollama-rag-typesense/
│   └── spring-ai-ollama-rag-weaviate/
│
├── 【OCR - 4 个模块】
│   ├── spring-ai-ollama-ocr-deepseek/
│   ├── spring-ai-ollama-ocr-glm/
│   ├── spring-ai-ollama-ocr-paddleocr/
│   └── spring-ai-ollama-ocr-qianfan/
│
├── 【语音处理 - 6 个模块】
│   ├── spring-ai-ollama-audio-whisper/      # Whisper 语音识别
│   ├── spring-ai-ollama-audio-chattts/      # ChatTTS 语音合成
│   ├── spring-ai-ollama-audio-edgetts/      # EdgeTTS 语音合成
│   ├── spring-ai-ollama-audio-emoti/        # Emoti 语音合成
│   ├── spring-ai-ollama-audio-mars5tts/     # MARS5 语音合成
│   └── spring-ai-ollama-audio-unifiedtts/   # 统一 TTS 接口
│
├── 【监控与日志 - 2 个模块】
│   ├── spring-ai-ollama-observation-prometheus/  # Prometheus 监控
│   └── spring-ai-ollama-observation-langfuse/      # Langfuse 追踪
│
├── 【MCP 框架 - 4 个模块】
│   ├── spring-ai-ollama-mcp-webmvc-server/       # WebMVC MCP 服务端
│   ├── spring-ai-ollama-mcp-webmvc-client/       # WebMVC MCP 客户端
│   ├── spring-ai-ollama-mcp-webflux-server/      # WebFlux MCP 服务端
│   └── spring-ai-ollama-mcp-webflux-client/      # WebFlux MCP 客户端
│
└── 【应用示例 - 3 个模块】
    ├── spring-ai-sql/                       # SQL 生成器
    ├── spring-ai-postgresml/                # PostgresML 集成
    └── spring-ai-project-hotel-recommend/   # 酒店推荐系统
```

### 项目结构图与对象关系图

**结构说明**

- 父工程 `pom.xml` 统一管理 `spring-ai.version`、`springdoc.version` 等，聚合所有子模块。
- 各子模块一般为独立 Spring Boot 可运行应用，典型包含启动类、`Controller`、`application.properties`。
- RAG 系列以 **向量库**为维度划分，演示同一套「嵌入 + 检索 + 生成」流水线在不同存储上的替换方式。

#### 对象关系图（典型调用链）

以下示意与 Spring AI 2.1.0 抽象一致；具体类名以各模块源码为准。

**以 `spring-ai-ollama-rag-neo4j` 为例（聊天）**

```mermaid
classDiagram
    SpringAiOllamaApplication --> ChatController
    ChatController --> OllamaChatModel
    ChatController ..> Prompt
    Prompt o--> Message
    Message <|-- UserMessage
    Message <|-- SystemMessage
    Message <|-- AssistantMessage
    ChatController ..> OllamaChatOptions
    OllamaChatModel --> ChatResponse
    ChatResponse --> Generation
```

- 入口类：`spring-ai-ollama-rag-neo4j/src/main/java/io/github/partmeai/ollama/SpringAiOllamaApplication.java`
- 控制器：`.../controller/ChatController.java`
- 请求 DTO：`.../request/ApiRequest.java`

**以 `spring-ai-ollama-rag-neo4j` 为例（嵌入）**

```mermaid
classDiagram
    SpringAiOllamaApplication --> EmbeddingController
    EmbeddingController --> EmbeddingModel
```

- 嵌入接口：`.../controller/EmbeddingController.java`
- 配置：`src/main/resources/application.properties`

**检索增强问答**

```mermaid
flowchart LR
    A[文档和问题] --> B[RagController]
    B --> C[VectorStore]
    C --> D[Ollama EmbeddingModel]
    C --> E[(当前向量数据库)]
    C --> F{有召回结果}
    F -->|有| G[ChatClient]
    F -->|无| H[未找到相关文档]
    G --> I[回答和来源]
```

## 🎯 核心功能详解

- 会话通过 `X-Conversation-Id` 区分，默认使用 H2 和 JDBC 消息仓库。向量化可传文本或 PDF。
- [RAG 共用说明](docs/2-Spring%20AI%20入门实践/RAG-SHARED.md) 给出文档写入、相似度检索、回答来源与临时 PGVector 容器验证。
- [MCP 验证脚本](scripts/verify-mcp.py) 会在回环地址启动 WebMVC、WebFlux 两对应用，核对工具名和真实调用结果。
- [微调示例](spring-ai-ollama-fine-tuning/README.md) 演示 LoRA 训练、合并、导入 Ollama 与 Spring AI 推理。

## 🔗 与博客文案对应导航

- 入门实践：[快速开始](https://wiki.hiwepy.com/docs/spring-ai/getting-started)
- 模型集成：[AI 模型](https://wiki.hiwepy.com/docs/spring-ai/models)
- RAG 检索：[RAG](https://wiki.hiwepy.com/docs/spring-ai/rag)
- Ollama 本地推理：[Ollama](https://wiki.hiwepy.com/docs/spring-ai/ollama)
- 语音处理：[Audio](https://wiki.hiwepy.com/docs/spring-ai/audio)
- 监控与追踪：[观察性](https://wiki.hiwepy.com/docs/spring-ai/observability)

## 📖 学习路径

先运行生成、流式输出和会话示例，再试向量化、PGVector 和工具调用。MCP 的工具发现可独立验证。多模态、语音和云厂商调用需要匹配的模型或服务。

## 🔧 配置与部署

每个模块读取自己的 `src/main/resources/application.properties` 及可选 YAML。不要向示例库提交密钥。部分厂商示例使用 OpenAI
兼容协议，需要完整的版本路径和网关授权。配置清单见[运行与验证指南](docs/upgrade-acceptance.md)。

## 💡 实际案例

- `spring-ai-project-hotel-recommend` 从本地酒店样本按预算、评分和关键字筛选，再按需调用模型生成推荐理由。
- `spring-ai-sql` 将书目问题转成 SQL，通过语法和表名检查后在示例 H2 数据上执行。
- `spring-ai-ollama-agents` 输出行程初稿和复核后的方案，便于比较两轮结果。

## 📊 技术栈详情

| 组件                  | 版本          |
|-----------------------|---------------|
| Spring Boot           | 4.2.0         |
| Spring AI             | 2.1.0         |
| Spring AI Alibaba BOM | 2.1.0.1       |
| MCP Java SDK BOM      | 2.2.1         |
| Springdoc / Knife4j   | 3.3.0 / 5.0.0 |
| Testcontainers        | 2.0.5         |

## 🧪 测试与验证

```bash
python3 scripts/check-examples.py
mvn -B -ntp -T 4 clean verify
python3 -B scripts/verify-mcp.py
python3 -B scripts/verify-ollama.py generation chat embedding tools agents hotel openai sql prometheus
# 以下验证需要 Docker
python3 -B scripts/verify-ollama.py pgvector
```

真实请求会启动已打包的
JAR，需先完成根构建。脚本会检查内容、工具调用、检索结果或指标。专用模型和外部服务的验证条件参见[验收范围](docs/upgrade-acceptance.md)。

## 🐛 故障排除

### 常见问题

**Q: Ollama 连接失败**

```bash
# 检查 Ollama 是否运行
curl http://localhost:11434/api/tags

# 启动 Ollama
ollama serve
```

**Q: 向量数据库连接超时**

```bash
# 检查数据库服务状态
docker ps

# 查看日志
docker logs <container-id>
```

**API 密钥认证失败**

检查环境变量名、服务区域、网关版本路径与模型授权。在终端只检查变量是否设置，例如 `test -n "$OPENAI_API_KEY"`，避免输出密钥。

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

### 开发规范

1. **代码风格** - 遵循 Spring 官方规范
2. **提交信息** - 清晰描述变更内容
3. **文档更新** - 新功能必须更新对应文档
4. **单元测试** - 新代码必须有测试覆盖

### 贡献流程

```bash
# 1. Fork 项目
# 2. 创建特性分支
git checkout -b feature/amazing-feature

# 3. 提交变更
git commit -m 'Add amazing feature'

# 4. 推送分支
git push origin feature/amazing-feature

# 5. 提交 Pull Request
```

---

## 📚 参考资源

### 官方文档

- [Spring AI 官方文档](https://spring.io/projects/spring-ai)
- [Spring Boot 官方指南](https://spring.io/guides)
- [Spring Data 文档](https://spring.io/projects/spring-data)

### 学习资源

- 本项目配套博客：[Spring AI 完整教程](https://wiki.hiwepy.com/docs/spring-ai)
- Spring AI 源码仓库：[github.com/spring-projects/spring-ai](https://github.com/spring-projects/spring-ai)

### 工具与库

- [Ollama](https://ollama.ai) - 本地 LLM 推理
- [Langfuse](https://langfuse.com) - LLM 可观测性
- [Chroma](https://www.trychroma.com/) - 向量数据库

---

## 📄 许可证

项目原有说明标注 MIT，当前仓库根目录缺少独立许可证文件。

---

## 👨‍💻 作者

**学习示例项目**

- 基于 Spring AI 官方最佳实践
- 适配 Spring Boot 4.2.0 和 Spring AI 2.1.0
- 与博客文案项目一一对应

---

## 📞 联系方式

- 📧 Email: partmeai@gmail.com
- 🌐 博客: https://wiki.hiwepy.com/docs/spring-ai
- 🐛 问题反馈: GitHub Issues

---

**最后更新** 2026-12-16 **项目版本**: 1.0.0-SNAPSHOT **支持的 Java 版本**: 17+

---

## 🎓 学习建议

### 为初学者

1. 从 `spring-ai-ollama-chat` 开始，理解基础概念
2. 逐步深入到提示工程、RAG、函数调用等高级主题
3. 通过实战项目巩固知识
4. 参考博客文章加深理解

### 为有经验开发者

1. 快速浏览各模块架构
2. 关注企业级应用案例
3. 学习监控和性能优化方案
4. 贡献新的集成模块

---

**祝你学习愉快！🚀**
