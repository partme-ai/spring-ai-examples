# Spring AI 增强扩展

本系列共 44 篇，按七个专题排列。可以根据使用的模型、组件和业务场景选读。

## 一、模型与平台集成

### 国际模型与云平台

| 篇号 | 文章                                                                                                                 | 对应模块或说明                                                    |
|------|----------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------|
| 1    | [集成 OpenAI](01-模型与平台集成/1、Spring%20AI%20增强扩展：集成%20OpenAI.md)                                         | [`spring-ai-openai`](../../spring-ai-openai/)                     |
| 2    | [集成 Azure OpenAI](01-模型与平台集成/2、Spring%20AI%20增强扩展：集成%20Azure%20OpenAI.md)                           | [`spring-ai-azure-openai`](../../spring-ai-azure-openai/)         |
| 3    | [集成 Anthropic Claude](01-模型与平台集成/3、Spring%20AI%20增强扩展：集成%20Anthropic%20Claude.md)                   | [`spring-ai-anthropic`](../../spring-ai-anthropic/)               |
| 4    | [集成 Google Vertex AI Gemini](01-模型与平台集成/4、Spring%20AI%20增强扩展：集成%20Google%20Vertex%20AI%20Gemini.md) | [`spring-ai-vertexai-gemini`](../../spring-ai-vertexai-gemini/)   |
| 5    | [集成 Amazon Bedrock](01-模型与平台集成/5、Spring%20AI%20增强扩展：集成%20Amazon%20Bedrock.md)                       | [`spring-ai-amazon-bedrock`](../../spring-ai-amazon-bedrock/)     |
| 6    | [集成 Mistral AI](01-模型与平台集成/6、Spring%20AI%20增强扩展：集成%20Mistral%20AI.md)                               | [`spring-ai-mistralai`](../../spring-ai-mistralai/)               |
| 7    | [集成 IBM watsonx.ai](01-模型与平台集成/7、Spring%20AI%20增强扩展：集成%20IBM%20watsonx.ai.md)                       | [`spring-ai-watsonxai`](../../spring-ai-watsonxai/)               |
| 8    | [集成 Oracle Cloud 与 Cohere](01-模型与平台集成/8、Spring%20AI%20增强扩展：集成%20Oracle%20Cloud%20与%20Cohere.md)   | [`spring-ai-oci-genai-cohere`](../../spring-ai-oci-genai-cohere/) |

### 国内模型与云平台

| 篇号 | 文章                                                                                                                              | 对应模块或说明                                                    |
|------|-----------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------|
| 9    | [集成阿里通义千问](01-模型与平台集成/9、Spring%20AI%20增强扩展：集成阿里通义千问.md)                                              | [`spring-ai-qwen`](../../spring-ai-qwen/)                         |
| 10   | [集成 DeepSeek](01-模型与平台集成/10、Spring%20AI%20增强扩展：集成%20DeepSeek.md)                                                 | [`spring-ai-deepseek`](../../spring-ai-deepseek/)                 |
| 11   | [集成智谱 AI](01-模型与平台集成/11、Spring%20AI%20增强扩展：集成智谱%20AI.md)                                                     | [`spring-ai-zhipuai`](../../spring-ai-zhipuai/)                   |
| 12   | [集成 Moonshot AI（月之暗面）](01-模型与平台集成/12、Spring%20AI%20增强扩展：集成%20Moonshot%20AI（月之暗面）.md)                 | [`spring-ai-moonshotai`](../../spring-ai-moonshotai/)             |
| 13   | [集成 MiniMax](01-模型与平台集成/13、Spring%20AI%20增强扩展：集成%20MiniMax.md)                                                   | [`spring-ai-minimax`](../../spring-ai-minimax/)                   |
| 14   | [集成阶跃星辰](01-模型与平台集成/14、Spring%20AI%20增强扩展：集成阶跃星辰.md)                                                     | [`spring-ai-stepfun`](../../spring-ai-stepfun/)                   |
| 15   | [集成商汤日日新](01-模型与平台集成/15、Spring%20AI%20增强扩展：集成商汤日日新.md)                                                 | [`spring-ai-sensenova`](../../spring-ai-sensenova/)               |
| 16   | [集成百度千帆](01-模型与平台集成/16、Spring%20AI%20增强扩展：集成百度千帆.md)                                                     | [`spring-ai-qianfan`](../../spring-ai-qianfan/)                   |
| 17   | [使用 ChatClient 调用文心一言大模型](01-模型与平台集成/17、Spring%20AI%20增强扩展：使用%20ChatClient%20调用文心一言大模型.md)     | [`spring-ai-qianfan`](../../spring-ai-qianfan/)                   |
| 18   | [集成华为 Pangu 大模型](01-模型与平台集成/18、Spring%20AI%20增强扩展：集成华为%20Pangu%20大模型.md)                               | [`spring-ai-huaweiai-pangu`](../../spring-ai-huaweiai-pangu/)     |
| 19   | [基于 Starter 集成华为 Pangu 大模型](01-模型与平台集成/19、Spring%20AI%20增强扩展：基于%20Starter%20集成华为%20Pangu%20大模型.md) | [`spring-ai-huaweiai-pangu`](../../spring-ai-huaweiai-pangu/)     |
| 20   | [集成华为 AI Gallery](01-模型与平台集成/20、Spring%20AI%20增强扩展：集成华为%20AI%20Gallery.md)                                   | [`spring-ai-huaweiai-gallery`](../../spring-ai-huaweiai-gallery/) |

百度千帆和文心一言可对照阅读，参见[百度智能云文心文档](https://cloud.baidu.com/doc/WENXINWORKSHOP/s/)。华为 Pangu
的两篇文章可配合 [`spring-ai-starter-model-huawei-pangu`](../../../spring-ai-starter-model-huawei-pangu/) 阅读。

### 模型社区与第三方平台

| 篇号 | 文章                                                                                            | 对应模块或说明                                          |
|------|-------------------------------------------------------------------------------------------------|---------------------------------------------------------|
| 21   | [集成 Hugging Face](01-模型与平台集成/21、Spring%20AI%20增强扩展：集成%20Hugging%20Face.md)     | [`spring-ai-huggingface`](../../spring-ai-huggingface/) |
| 22   | [集成 Coze（扣子）](01-模型与平台集成/22、Spring%20AI%20增强扩展：集成%20Coze（扣子）.md)       | [`spring-ai-coze`](../../spring-ai-coze/)               |
| 23   | [集成 LLMs Free API](01-模型与平台集成/23、Spring%20AI%20增强扩展：集成%20LLMs%20Free%20API.md) | [`spring-ai-llmsfreeapi`](../../spring-ai-llmsfreeapi/) |

## 二、MCP 客户端与服务器

先读[模型上下文协议（MCP）](../2-Spring%20AI%20入门实践/6、Spring%20AI%20入门实践：模型上下文协议（MCP）.md)。先启动服务器，再运行客户端。

### Spring MVC 与 WebFlux 实践

| 篇号 | 文章                                                                                                | 对应模块或说明                                                                      |
|------|-----------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------|
| 24   | [MCP WebMVC 服务器](02-MCP%20客户端与服务器/24、Spring%20AI%20增强扩展：MCP%20WebMVC%20服务器.md)   | [`spring-ai-ollama-mcp-webmvc-server`](../../spring-ai-ollama-mcp-webmvc-server/)   |
| 25   | [MCP WebMVC 客户端](02-MCP%20客户端与服务器/25、Spring%20AI%20增强扩展：MCP%20WebMVC%20客户端.md)   | [`spring-ai-ollama-mcp-webmvc-client`](../../spring-ai-ollama-mcp-webmvc-client/)   |
| 26   | [MCP WebFlux 服务器](02-MCP%20客户端与服务器/26、Spring%20AI%20增强扩展：MCP%20WebFlux%20服务器.md) | [`spring-ai-ollama-mcp-webflux-server`](../../spring-ai-ollama-mcp-webflux-server/) |
| 27   | [MCP WebFlux 客户端](02-MCP%20客户端与服务器/27、Spring%20AI%20增强扩展：MCP%20WebFlux%20客户端.md) | [`spring-ai-ollama-mcp-webflux-client`](../../spring-ai-ollama-mcp-webflux-client/) |

## 三、生成式人工智能技术栈

| 篇号 | 文章                                                                                                                                                                                            | 对应模块或说明                       |
|------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------|
| 28   | [生成式人工智能技术栈（GenAI Stack）：Neo4j、LangChain 与 Ollama](03-生成式人工智能技术栈/28、Spring%20AI%20增强扩展：生成式人工智能技术栈（GenAI%20Stack）：Neo4j、LangChain%20与%20Ollama.md) | 结合 Neo4j、LangChain 和 Ollama 使用 |

建议先读[检索增强生成（RAG）](../2-Spring%20AI%20入门实践/9、Spring%20AI%20入门实践：检索增强生成（RAG）.md)
和[Neo4j 向量数据库实践](../2-Spring%20AI%20入门实践/9.4、Spring%20AI%20入门实践：检索增强生成（RAG）%20与%20Neo4j%20向量数据库.md)。

- [Neo4j GenAI](https://neo4j.com/docs/genai/)、[LangChain](https://python.langchain.com/)、[Ollama](https://ollama.com/)
  各自文档。
- 若仅使用 **Neo4j 向量索引**，可对照 [`spring-ai-ollama-rag-neo4j`](../../spring-ai-ollama-rag-neo4j/) 模块（纯 Spring AI
  路径）。

## 四、OCR 文档识别

学完[基于 Ollama 实现图像识别（Vision）](../2-Spring%20AI%20入门实践/11、Spring%20AI%20入门实践：基于%20Ollama%20实现图像识别（Vision）.md)
后，可以选择一种 OCR 模型进行本地部署。

| 篇号 | 文章                                                                                                                | 对应模块或说明                                                            |
|------|---------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------|
| 29   | [PaddleOCR-VL 本地部署与集成](04-OCR%20文档识别/29、Spring%20AI%20增强扩展：PaddleOCR-VL%20本地部署与集成.md)       | [`spring-ai-ollama-ocr-paddleocr`](../../spring-ai-ollama-ocr-paddleocr/) |
| 30   | [DeepSeek-OCR 2 本地部署与集成](04-OCR%20文档识别/30、Spring%20AI%20增强扩展：DeepSeek-OCR%202%20本地部署与集成.md) | [`spring-ai-ollama-ocr-deepseek`](../../spring-ai-ollama-ocr-deepseek/)   |
| 31   | [GLM-OCR 本地部署与集成](04-OCR%20文档识别/31、Spring%20AI%20增强扩展：GLM-OCR%20本地部署与集成.md)                 | [`spring-ai-ollama-ocr-glm`](../../spring-ai-ollama-ocr-glm/)             |
| 32   | [Qianfan-OCR 本地部署与集成](04-OCR%20文档识别/32、Spring%20AI%20增强扩展：Qianfan-OCR%20本地部署与集成.md)         | [`spring-ai-ollama-ocr-qianfan`](../../spring-ai-ollama-ocr-qianfan/)     |

## 五、语音识别与语音合成

先读[语音与音频处理](../2-Spring%20AI%20入门实践/12、Spring%20AI%20入门实践：语音与音频处理.md)。从 Whisper 语音识别开始，再学习语音合成。

| 篇号 | 文章                                                                                                                                    | 对应模块或说明                                                                  |
|------|-----------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------|
| 33   | [基于 Whisper 实现语音识别](05-语音识别与语音合成/33、Spring%20AI%20增强扩展：基于%20Whisper%20实现语音识别.md)                         | [`spring-ai-ollama-audio-whisper`](../../spring-ai-ollama-audio-whisper/)       |
| 34   | [基于 Edge-TTS 实现语音合成](05-语音识别与语音合成/34、Spring%20AI%20增强扩展：基于%20Edge-TTS%20实现语音合成.md)                       | [`spring-ai-ollama-audio-edgetts`](../../spring-ai-ollama-audio-edgetts/)       |
| 35   | [基于 Ollama 与 ChatTTS 实现语音合成](05-语音识别与语音合成/35、Spring%20AI%20增强扩展：基于%20Ollama%20与%20ChatTTS%20实现语音合成.md) | [`spring-ai-ollama-audio-chattts`](../../spring-ai-ollama-audio-chattts/)       |
| 36   | [基于 EmotiVoice 实现情感语音合成](05-语音识别与语音合成/36、Spring%20AI%20增强扩展：基于%20EmotiVoice%20实现情感语音合成.md)           | [`spring-ai-ollama-audio-emoti`](../../spring-ai-ollama-audio-emoti/)           |
| 37   | [基于 MARS5-TTS 实现高质量语音合成](05-语音识别与语音合成/37、Spring%20AI%20增强扩展：基于%20MARS5-TTS%20实现高质量语音合成.md)         | [`spring-ai-ollama-audio-mars5tts`](../../spring-ai-ollama-audio-mars5tts/)     |
| 38   | [基于 UnifiedTTS 集成多种语音合成引擎](05-语音识别与语音合成/38、Spring%20AI%20增强扩展：基于%20UnifiedTTS%20集成多种语音合成引擎.md)   | [`spring-ai-ollama-audio-unifiedtts`](../../spring-ai-ollama-audio-unifiedtts/) |

## 六、监控与可观察性

先了解 Spring AI 的监控指标和调用追踪，再分别使用 Prometheus 和 Langfuse。

| 篇号 | 文章                                                                                  | 对应模块或说明                                                                              |
|------|---------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------|
| 39   | [监控与可观察性](06-监控与可观察性/39、Spring%20AI%20增强扩展：监控与可观察性.md)     | 指标监控与调用追踪                                                                          |
| 40   | [集成 Prometheus](06-监控与可观察性/40、Spring%20AI%20增强扩展：集成%20Prometheus.md) | [`spring-ai-ollama-observation-prometheus`](../../spring-ai-ollama-observation-prometheus/) |
| 41   | [集成 Langfuse](06-监控与可观察性/41、Spring%20AI%20增强扩展：集成%20Langfuse.md)     | [`spring-ai-ollama-observation-langfuse`](../../spring-ai-ollama-observation-langfuse/)     |

## 七、模型微调与训练

实验环境见[入门实践第 14 篇](../2-Spring%20AI%20入门实践/14、Spring%20AI%20入门实践：基于%20SmolLM2%20和%20LoRA%20实现模型微调.md)
。可以先完成[18 个微调实验](../2-Spring%20AI%20入门实践/14.1、Spring%20AI%20入门实践：模型微调的%2018%20个实验.md)
，再依次学习意图识别、多轮工具调用和训练方法对比。

| 篇号 | 文章                                                                                                                                                  | 对应模块或说明                                                        |
|------|-------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------|
| 42   | [模型微调：中文意图识别与客服动作分类](07-模型微调与训练/42、Spring%20AI%20增强扩展：模型微调：中文意图识别与客服动作分类.md)                         | [`spring-ai-ollama-fine-tuning`](../../spring-ai-ollama-fine-tuning/) |
| 43   | [模型微调：多轮对话与工具调用训练](07-模型微调与训练/43、Spring%20AI%20增强扩展：模型微调：多轮对话与工具调用训练.md)                                 | 多轮消息、工具调用与训练样本                                          |
| 44   | [模型微调：参数高效微调、蒸馏、偏好优化与强化学习](07-模型微调与训练/44、Spring%20AI%20增强扩展：模型微调：参数高效微调、蒸馏、偏好优化与强化学习.md) | 参数高效微调与训练方法对比                                            |

## 相关目录

网关的路由、限流和监控见[Spring AI Gateway 开源项目实践](../4-Spring%20AI%20项目实践/5、Spring%20AI%20项目实践：Spring%20AI%20Gateway%20开源项目实践.md)
。网关工程位于工作空间的 `spring-ai-gateway/`。

[文档总目录](../README.md) · [基础教程](../1-Spring%20AI%20基础教程/README.md) · [入门实践](../2-Spring%20AI%20入门实践/README.md) · [项目实践](../4-Spring%20AI%20项目实践/README.md)
