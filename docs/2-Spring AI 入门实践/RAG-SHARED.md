# 用同一组接口验证 17 个向量库

每个 `spring-ai-ollama-rag-*` 应用只启动一个存储后端。启动类通过 `@Import(RagConfiguration.class)`
注册 [RagController](../../spring-ai-common/src/main/java/io/github/partmeai/examples/rag/RagController.java)。Spring AI
的 `VectorStore` 负责写入和相似度检索，`ChatClient` 使用召回内容生成回答。测试中的 `SimpleVectorStore` 用于演示算法，不代表外部数据库可用。

```mermaid
flowchart LR
    A[上传文本] --> B{输入有效}
    B -->|否| C[400]
    B -->|是| D[VectorStore.add]
    D --> E[(当前模块的向量库)]
    Q[问题和 topK] --> F[similaritySearch]
    E --> F
    F --> G{有文本片段}
    G -->|否| H[空来源与未找到提示]
    G -->|是| I[ChatClient]
    I --> J[回答和来源]
    I -->|无文本| K[502]
```

## 先在独立容器中验证

按[运行指南](../upgrade-acceptance.md)配置 Ollama 并完成构建。启动 Docker，在仓库根目录运行下列命令。

```bash
python3 -B scripts/verify-ollama.py pgvector
```

脚本在回环地址的随机端口启动一个临时 `pgvector/pgvector:pg16` 容器。PostgreSQL 使用 256 MiB
的临时内存盘和新生成的密码。脚本写入会议室和香料两条互不相关的文本。取一条结果时，搜索结果和回答来源都必须指向会议室的文档
ID，回答还必须包含 17。脚本退出时停止并删除容器。默认维度为 1024，换用其他嵌入模型时要同步设置 `PGVECTOR_DIMENSIONS`
并使用匹配的全新索引。

## 手动请求

以下请求会保存文档，仅用于专用的示例库。PGVector 连接读取 `PGVECTOR_URL`、`PGVECTOR_USER`、`PGVECTOR_PASSWORD`。默认
`PGVECTOR_INITIALIZE_SCHEMA=false`，应预先准备表和索引。示例未实现用户权限或数据隔离。

```bash
java -jar spring-ai-ollama-rag-pgvector/target/spring-ai-ollama-rag-pgvector-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

在另一个终端执行以下请求。每条文本为独立片段，长度限制 1 至 8000 个字符。搜索和问答的 `query` 最多 2000 字符，`topK` 默认
3，范围 1 至 20。

```bash
api=http://127.0.0.1:8080/ai/rag
curl -fsS -H 'Content-Type: application/json' -d '{"text":"兰花会议室在17楼。"}' "$api/documents"
curl -fsSG "$api/search" --data-urlencode 'query=兰花会议室在哪层' --data topK=1
curl -fsSG "$api/ask" --data-urlencode 'query=兰花会议室在哪层' --data topK=1
```

写入返回 `id`。搜索返回 `id`、`text`、`score`，问答返回 `answer` 和 `sources`。没有可用片段时不调用生成模型。Top-K
可能召回弱相关文档，使用前应按数据集标定相似度阈值。

## 换用其他后端

打开对应子模块 POM 确认
Starter，再按 [Spring AI Vector Databases](https://docs.spring.io/spring-ai/reference/api/vectordbs.html)
配置连接、凭据、向量维度、集合或索引。可通过 Spring Boot 环境变量或外部配置文件覆盖。以下列出环境检查重点。

| 模块后缀                                   | 前置条件                                                              |
|--------------------------------------------|-----------------------------------------------------------------------|
| `pgvector`、`mariadb`、`oracle`            | 支持向量类型的数据库、对应 JDBC 连接及表。PGVector 还需要 vector 扩展 |
| `cassandra`、`couchbase`、`mongodb`        | 对应服务、命名空间和向量检索能力。MongoDB 使用 Atlas Vector Search    |
| `elasticsearch`、`opensearch`、`typesense` | 可访问的搜索服务与向量字段映射                                        |
| `chroma`、`milvus`、`qdrant`、`weaviate`   | 可访问的服务器及集合，注意 HTTP 与 gRPC 端口差异                      |
| `redis`、`neo4j`、`gemfire`                | 搜索或向量索引功能可用，配置数据库和索引名                            |
| `pinecone`                                 | 对应项目的访问密钥、索引及命名空间                                    |

普通上下文测试使用替代的 VectorStore 避免连接业务数据库。这里的真实读写验证覆盖 PGVector，其他后端需要在各自的隔离环境中重复写入、搜索和问答验证。
