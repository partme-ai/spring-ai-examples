# Spring AI 基础教程

## 文章目录

- [1、环境准备与快速开始](1、Spring%20AI%20基础教程：环境准备与快速开始.md)

准备好开发环境，运行第一个 Spring AI 示例后，进入[入门实践](../2-Spring%20AI%20入门实践/README.md)学习文本生成、多轮对话和提示工程。

## 中文导读（可选）

- [CSDN：Spring AI 入门相关总览](https://blog.csdn.net/isea533/article/details/136744359) — 与当前 Spring AI 版本可能不完全一致，
  **以 Reference 与本仓库父 `pom.xml` 为准**。

## Spring AI Reference 章节映射（速查）

以下按官方文档常见结构列出入口链接，便于与 **1 基础教程 → 2 入门实践** 对照学习。

| 主题                     | Reference 入口                                                                                                                                                | 对应教程                                                                                                                                                                                                                                                             |
|--------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| 总览                     | [Introduction](https://docs.spring.io/spring-ai/reference/index.html)                                                                                         | 见上方《环境准备与快速开始》                                                                                                                                                                                                                                         |
| Chat Model / ChatClient  | [Chat Model API](https://docs.spring.io/spring-ai/reference/api/chatmodel.html)、[ChatClient](https://docs.spring.io/spring-ai/reference/api/chatclient.html) | [文本生成（Chat Completion API）](../2-Spring%20AI%20入门实践/1、Spring%20AI%20入门实践：文本生成（Chat%20Completion%20API）.md)、[多轮对话与会话记忆（Chat Memory）](../2-Spring%20AI%20入门实践/2、Spring%20AI%20入门实践：多轮对话与会话记忆（Chat%20Memory）.md) |
| Prompt                   | [Prompt](https://docs.spring.io/spring-ai/reference/api/prompt.html)                                                                                          | [提示工程（Prompt Engineering）](../2-Spring%20AI%20入门实践/3、Spring%20AI%20入门实践：提示工程（Prompt%20Engineering）.md)                                                                                                                                         |
| Tools / Function Calling | [Tools](https://docs.spring.io/spring-ai/reference/api/tools.html)                                                                                            | [工具调用（Tool Calling）](../2-Spring%20AI%20入门实践/4、Spring%20AI%20入门实践：工具调用（Tool%20Calling）.md)                                                                                                                                                     |
| Embeddings               | [Embeddings](https://docs.spring.io/spring-ai/reference/api/embeddings.html)                                                                                  | [文本嵌入（Embeddings）](../2-Spring%20AI%20入门实践/7、Spring%20AI%20入门实践：文本嵌入（Embeddings）.md)                                                                                                                                                           |
| Vector Store             | [Vector Databases](https://docs.spring.io/spring-ai/reference/api/vectordbs.html)                                                                             | [向量数据库（Vector Databases）](../2-Spring%20AI%20入门实践/8、Spring%20AI%20入门实践：向量数据库（Vector%20Databases）.md)                                                                                                                                         |
| RAG（概念与 ChatClient） | [ChatClient — RAG](https://docs.spring.io/spring-ai/reference/api/chatclient.html#_retrieval_augmented_generation)                                            | [检索增强生成（RAG）](../2-Spring%20AI%20入门实践/9、Spring%20AI%20入门实践：检索增强生成（RAG）.md)                                                                                                                                                                 |
| Image（文生图等）        | [AI Concepts — Models](https://docs.spring.io/spring-ai/reference/concepts.html#models)（图像类模型见官方各厂商 Image API 章节）                              | [基于 Stability AI 实现图片生成](../2-Spring%20AI%20入门实践/10、Spring%20AI%20入门实践：基于%20Stability%20AI%20实现图片生成.md)                                                                                                                                    |
| MCP                      | [MCP](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html)                                                                                   | [模型上下文协议（MCP）](../2-Spring%20AI%20入门实践/6、Spring%20AI%20入门实践：模型上下文协议（MCP）.md)                                                                                                                                                             |
| Observability            | [Observability](https://docs.spring.io/spring-ai/reference/observability/index.html)                                                                          | [监控与可观察性](../3-Spring%20AI%20增强扩展/06-监控与可观察性/39、Spring%20AI%20增强扩展：监控与可观察性.md)                                                                                                                                                        |
| Structured Output        | [Structured Output](https://docs.spring.io/spring-ai/reference/api/structured-output-converter.html)                                                          | 各厂商示例与 ChatClient 篇内提及                                                                                                                                                                                                                                     |

## 相关目录

[文档总目录](../README.md) · [入门实践](../2-Spring%20AI%20入门实践/README.md) · [增强扩展](../3-Spring%20AI%20增强扩展/README.md) · [项目实践](../4-Spring%20AI%20项目实践/README.md)
