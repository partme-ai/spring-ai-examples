# Spring AI 示例升级验收

沿用各模块对外接口，使用 Java 17 和 Maven 聚合构建。版本以根 POM 的稳定版 BOM 为准。每个应用单独启动，配置通过环境变量覆盖。构建和普通测试不应下载模型、访问付费
API 或改动外部数据库。

- 对同一模块的控制器映射进行检查。DeepSeek 保留代码生成，推理使用独立路径。向量化同时接受 text 和 message，保留文件上传。
- 同步和流式对话均验证实际响应。会话按 ID 隔离，未指定会话时仍按请求消息处理。工具、视觉和 Agent 必须将相应输入传给模型。
- 每种 RAG 后端使用 Spring 注入的 VectorStore，写入与召回使用同一存储。无匹配时明确返回空结果。内存演示不计为外部数据库验证。
- MCP 客户端和服务端验证工具发现及调用。OCR 验证图片、非法输入与模型异常。SQL 只允许只读查询。对厂商授权、模型和向量服务分别记录真实验证条件。
- 根构建实际运行测试。外部服务验证和本地自动化分别记录结果，缺失服务明确说明。

## 在根目录构建

使用 JDK 17、Maven 3.9.16 和 Python 3。各模块是独立应用，默认使用 8080，多个示例同时运行时要指定不同的 `--server.port`。父
POM 管理 Spring Boot 4.2.0、Spring AI 2.1.0、Spring AI Alibaba 2.1.0.1 和 MCP SDK
2.2.1。依赖迁移参阅 [Spring AI 升级说明](https://docs.spring.io/spring-ai/reference/upgrade-notes.html)。

```bash
# macOS 使用本机 JDK 17，其他环境使用对应的 JAVA_HOME
export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
export PATH="$JAVA_HOME/bin:$PATH"
ollama list
export OLLAMA_BASE_URL=http://127.0.0.1:11434
export OLLAMA_CHAT_MODEL=spring-ai-chat:q8
export OLLAMA_EMBED_MODEL=spring-ai-embed:q8
python3 scripts/check-examples.py
mvn -B -ntp -T 4 clean verify
python3 -B scripts/verify-mcp.py
python3 -B scripts/verify-ollama.py generation chat embedding tools agents hotel openai sql prometheus --pgvector
```

本机两个别名对应 Qwen3-0.6B 和 Qwen3-Embedding-0.6B 的 Q8_0 权重。它们是本地名称。其他机器请根据 `ollama list`
设置已有的聊天和向量模型，或先准备 `qwen3:0.6b` 与 `mxbai-embed-large`。生成与提示词测试会访问真实 Ollama，不会自动拉取模型。
`tools` 要求模型支持工具调用。`openai` 和 `sql` 验证固定连接本机 11434 的兼容端点。没有 Docker 时单独运行不含 `--pgvector`
的命令，只能验收其余场景。

单模块打包示例为 `mvn -pl spring-ai-ollama-generation -am package`。从根目录运行
`java -jar spring-ai-ollama-generation/target/spring-ai-ollama-generation-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1`
。下面所有请求以对应应用已在本机启动为前提。启动检查脚本自行分配临时端口并关闭进程。

## 接口和判断标准

| 模块（省略 spring-ai-）                | 真实请求或判据                                                                                                                                                                                                                                                            |
|----------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| ollama-generation                      | `POST /ai/generate` 传 `{"message":"3+5 等于几"}`，检查 `success` 和 `generation`。`GET /ai/generateStream?message=hello` 流式返回文本。`GET /ai/reread?message=hello` 使用重读 Advisor                                                                                   |
| ollama-chat                            | `POST /v1/chat/completions` 传 `{"messages":[{"role":"user","content":"我的会议室是7129"}]}`。用相同的 `X-Conversation-Id` 再提问。默认内存 H2，重启不保留。会话 ID 不能替代用户鉴权                                                                                      |
| ollama-embedding                       | `GET /api/v1/embedding?text=orchid`，兼容 `message`。`curl -F file=@document.pdf http://127.0.0.1:8080/api/v1/embedding` 按页返回文本和向量，扫描件需先 OCR                                                                                                               |
| ollama-tools                           | `GET /ai/tools` 检查 `toolCalled=true` 和实际日期。模型没有选择工具时会如实返回 false                                                                                                                                                                                     |
| ollama-agents                          | `POST /ai/agents/plan` 传 `{"goal":"两天京都行程"}`，检查 `draft` 与 `reviewed`。只执行规划和复核，不预订                                                                                                                                                                 |
| project-hotel-recommend                | `GET /hotels?budget=800&minRating=4&limit=3` 根据 1133 条本地数据排序。`keyword` 按名称、地址或设施匹配，`explain=true` 增加一次模型调用。价格来自样本                                                                                                                    |
| ollama-vision、ollama-ocr-*            | 使用支持图片的模型。分别调用 `POST /v1/vision` 和 `POST /v1/ocr/custom`，传 `imageBase64` 和 `prompt`。支持 PNG、JPEG，最多 8 MiB、1600 万像素。OCR 检查响应体 `success`                                                                                                  |
| ollama-rag-*                           | 见 [17 个向量库的共用接口](2-Spring%20AI%20入门实践/RAG-SHARED.md)                                                                                                                                                                                                        |
| ollama-fine-tuning                     | [训练、导入、推理复现步骤](../spring-ai-ollama-fine-tuning/README.md)。已导入模型后可执行 `python3 -B scripts/verify-ollama.py tuned`                                                                                                                                     |
| ollama-audio-whisper                   | `WHISPER_CLI` 默认为 `whisper-cli`，必须设置 `WHISPER_MODEL` 本地文件路径。`POST /v1/audio/transcriptions` 表单字段 `file`，建议 16 kHz 单声道 WAV，最多 10 MiB。设置 `WHISPER_TEST_WAV` 和预期短语 `WHISPER_EXPECT` 后运行 `python3 -B scripts/verify-ollama.py whisper` |
| ollama-observation-prometheus          | 请求 `/v1/generate` 后检查 `/actuator/prometheus` 中的模型指标                                                                                                                                                                                                            |
| ollama-observation-langfuse            | 配置 `LANGFUSE_OTLP_ENDPOINT`、`LANGFUSE_OTLP_AUTH` 和 `TRACING_SAMPLE_RATE`。实际入库需要在接收端核对 trace                                                                                                                                                              |
| sql、oci-genai-cohere、vertexai-gemini | `POST /sql` 传 `{"question":"How many books are there?"}`。示例 H2 中有 9 本书，限制单条查询、表名、返回行数和超时。只在示例数据上执行，SQL 解析不能代替只读数据库权限                                                                                                    |
| postgresml                             | 需要安装 PostgresML 的专用实例和 `POSTGRESML_URL`、`POSTGRESML_USER`、`POSTGRESML_PASSWORD`。`/api/jdbc/query` 与 `/api/jdbc/update` 默认拒绝自定义 SQL。保留显式配置 `examples.jdbc.custom-sql-enabled`，切勿在共享数据源上开启                                          |

## MCP

先启动 server，再启动配对的 client。两个服务端都通过 Streamable HTTP 暴露 `/mcp`。WebMVC 使用 8091 和 8101，WebFlux 使用
8092 和 8102。客户端可用 `MCP_SERVER_URL` 指向对应的服务根地址。

```bash
curl -fsS http://127.0.0.1:8101/examples/mcp/tools
curl -fsS 'http://127.0.0.1:8101/examples/mcp/weekday?date=2026-12-16'
```

预期列表含 `weekday`，调用结果含 `WEDNESDAY`。这两步无需模型，`GET /examples/mcp/ask?question=...` 还需具备工具调用能力的
Ollama 模型。构建测试禁用外部 MCP 连接，`verify-mcp.py` 独立启动真正的两端。

## 外部模型与兼容网关

[Spring AI OpenAI Chat](https://docs.spring.io/spring-ai/reference/api/chat/openai-chat.html) 使用官方 SDK。`BASE_URL`
要包含对应 API 前缀，例如 `https://api.openai.com/v1`、智谱的 `/api/paas/v4`、千帆的 `/v2`。不要再拼接 `/chat/completions`
。密钥从运行环境注入。测试进程使用离线占位值，不能用于真实服务。

| 模块                                                                                                      | 运行前核对                                                                                                                                                                                               |
|-----------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| openai                                                                                                    | `OPENAI_API_KEY`、`OPENAI_BASE_URL`、`OPENAI_CHAT_MODEL`。图像调用使用 `OPENAI_IMAGE_MODEL`，`POST /imagegen` 可返回 `b64_json` 或 HTTPS 重定向                                                          |
| deepseek、anthropic、mistralai、stabilityai                                                               | 对应前缀 `DEEPSEEK`、`ANTHROPIC`、`MISTRALAI`、`STABILITYAI` 加 `_API_KEY`。DeepSeek 普通和推理模型可分别用 `DEEPSEEK_MODEL` 与 `DEEPSEEK_REASONER_MODEL` 指定                                           |
| amazon-bedrock、vertexai-gemini                                                                           | 使用所选云项目的默认授权链和区域。Google 还需设置 `GOOGLE_CLOUD_PROJECT`、`GOOGLE_CLOUD_LOCATION` 和获准使用的模型                                                                                       |
| qwen、moonshotai、zhipuai、qianfan、minimax、huggingface、stepfun                                         | 兼容接口分别以 `QWEN`、`MOONSHOTAI`、`ZHIPUAI`、`QIANFAN`、`MINIMAX`、`HUGGINGFACE`、`STEPFUN` 为变量前缀，加 `_API_KEY`、`_BASE_URL` 和 `_MODEL`。SQL 示例沿用 `ZHIPUAI` 前缀                           |
| azure-openai、coze、huaweiai-gallery、huaweiai-pangu、llmsfreeapi、oci-genai-cohere、sensenova、watsonxai | 这些示例要求预先部署或分配兼容网关。前缀为模块后缀大写，连字符转换为下划线，例如 `AZURE_OPENAI_BASE_URL`、`AZURE_OPENAI_MODEL`。默认 `localhost:8000/v1` 与 `default` 只是配置占位，不能直连厂商专有协议 |

带嵌入接口的兼容模块还需确认服务支持 embeddings 并设置 `_EMBED_MODEL`。聊天可调用不代表嵌入、图像或工具调用可用。

## 2026-12-16 本地验收

- JDK 17.0.21、Maven 3.9.16 下执行 `clean verify`。父工程与 67 个子模块全部成功，Surefire 汇总 94 个测试，失败、错误和跳过均为
  0。产物为 66 个可执行应用和一个共享库。
- 训练数据校验的两个 Python 测试通过。LoRA 合并后的实际推理结果为 `Floor 17.`。
- 文本和兼容参数两次嵌入均返回 1024 维向量。普通无书签 PDF 上传可提取包含会议室信息的页面并生成向量。
- PGVector 的两条数据经 topK=1 检索命中目标文档并回答 17 楼。两组 MCP 均发现 `weekday`，对于 2026-12-16 返回 `WEDNESDAY`。
- 本机使用 Whisper tiny.en 转录合成英语测试音频。模型路径和 WAV 由环境变量提供，不随 Git 分发。

## 验收范围

本机实际验证覆盖 Ollama 文本与两轮记忆、向量和无目录 PDF、工具、两轮规划、酒店推荐、LoRA 训练与推理、Whisper 转录、Prometheus
指标、MCP 两组工具发现及调用、PGVector 隔离容器、OpenAI 兼容请求和 H2 书目查询。其他向量库、付费厂商、专用视觉与 OCR 模型、TTS
外部服务及 Langfuse 接收端还需要对应环境验证。OCR 测试替代了推理模型，UnifiedTTS 使用本地 HTTP 测试服务。
