package io.github.partmeai.ollama.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.ai.util.JsonHelper;
import org.springframework.boot.context.properties.bind.ConstructorBinding;

import java.util.List;
import java.util.Map;

/**
 * API 请求对象定义
 *
 * <p>包含 Ollama API 交互所需的请求数据结构，如函数工具定义和聊天补全请求。</p>
 *
 * <p>将示例使用的对话消息、工具定义、流式片段和嵌入响应表示为可序列化对象。请求和响应使用各自的记录类型，便于分别核对字段与服务端协议。
 *
 * @author teachingai
 * @since 2024-05-05
 */
public class ApiRequest {


    // --------------------------------------------------------------------------
    // Chat & Streaming Chat
    // --------------------------------------------------------------------------

    /**
     * The reason the model stopped generating tokens.
     * 模型推理终止的原因
     *
     * <p>记录服务端给出的生成终止状态，供调用方区分正常结束、达到限制或进入工具处理等情况。
     *
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    public enum ChatCompletionFinishReason {

        /**
         * 推理自然结束或触发停止词
         */
        @JsonProperty("stop") STOP,
        /**
         * 到达 tokens 长度上限
         */
        @JsonProperty("length") LENGTH,
        /**
         * 模型推理内容被安全审核接口拦截。请注意，针对此类内容，请用户自行判断并决定是否撤回已公开的内容
         */
        @JsonProperty("sensitive") SENSITIVE,
        /**
         * 模型命中函数
         */
        @JsonProperty("tool_calls") TOOL_CALLS,
        /**
         * 模型推理异常
         */
        @JsonProperty("network_error") NETWORK_ERROR

    }

    /**
     * List of well-known 智普AI chat models.
     * https://open.bigmodel.cn/dev/api#language
     *
     * <p>
     * 智普AI AI provides three API endpoints featuring five leading Large Language
     * Models:
     * </p>
     * <ul>
     * <li><b>GLM_3_TURBO</b> - chatglm3</li>
     * <li><b>GLM_4</b> - chatglm4</li>
     * <li><b>GLM_4V</b> - chatglm4v</li>
     * </ul>
     *
     * <p>保存对话请求所用的预设供应端模型标识。序列化或配置时使用枚举所携带的协议值。
     *
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    public enum ChatModel {

        /**
         * 使用上游模型或嵌入标识 {@code glm-3-turbo}。
         */
        GLM_3_TURBO("glm-3-turbo"),
        /**
         * 使用上游模型或嵌入标识 {@code glm-4}。
         */
        GLM_4("glm-4"),
        /**
         * 使用上游模型或嵌入标识 {@code glm-4v}。
         */
        GLM_4V("glm-4v");

        /**
         * 请求中使用的模型标识。
         */
        private final String value;

        /**
         * 使用传入的参数初始化 {@code ChatModel}。
         *
         * @param value 请求中使用的模型标识
         */
        ChatModel(String value) {
            this.value = value;
        }

        /**
         * 取得枚举项传给供应端的名称或编码。
         *
         * @return 请求中使用的模型标识
         */
        public String getValue() {
            return this.value;
        }

    }

    /**
     * List of well-known 智普AI embedding models.
     * https://open.bigmodel.cn/dev/api#text_embedding
     *
     * <p>保存嵌入服务所用的预设模型标识，供配置或构造向量化请求。
     *
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    public enum EmbeddingModel {

        /**
         * 使用上游模型或嵌入标识 {@code embedding-2}。
         */
        @JsonProperty("embedding-2") EMBED("embedding-2");

        /**
         * 枚举值在接口中的字符串表示。
         */
        private final String value;

        /**
         * 使用传入的参数初始化 {@code EmbeddingModel}。
         *
         * @param value 传给接口或经过映射的值
         */
        EmbeddingModel(String value) {
            this.value = value;
        }

        /**
         * 取得枚举项传给供应端的名称或编码。
         *
         * @return 传给接口或经过映射的值
         */
        public String getValue() {
            return this.value;
        }

    }

    /**
     * Represents a tool the model may call. Currently, only functions are supported as a
     * tool.
     *
     * <p>将工具类型与函数定义组合，用于在模型请求中声明可选工具。具体执行由注册该工具的应用负责。
     *
     * @param type     The type of the tool. Currently, only 'function' is supported.
     * @param function The function definition.
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record FunctionTool(@JsonProperty("type") Type type, @JsonProperty("function") Function function) {

        /**
         * Create a tool of type 'function' and the given function definition.
         *
         * @param function function definition.
         */
        @ConstructorBinding
        public FunctionTool(Function function) {
            this(Type.FUNCTION, function);
        }

        /**
         * Create a tool of type 'function' and the given function definition.
         *
         * <p>表达函数工具定义的类型值，序列化后参与对话请求的工具声明。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-05-05
         */
        public enum Type {

            /**
             * Function tool type.
             */
            @JsonProperty("function")
            FUNCTION

        }

        /**
         * Function definition.
         *
         * <p>描述函数名、用途及参数结构。服务端可据此向模型说明何时选择函数以及如何构造参数。
         *
         * @param description A description of what the function does, used by the model
         *                    to choose when and how to call the function.
         * @param name        The name of the function to be called. Must be a-z, A-Z, 0-9, or
         *                    contain underscores and dashes, with a maximum length of 64.
         * @param parameters  The parameters the functions accepts, described as a JSON
         *                    Schema object. To describe a function that accepts no parameters, provide the
         *                    value {"type": "object", "properties": {}}.
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-05-05
         */
        public record Function(@JsonProperty("description") String description, @JsonProperty("name") String name,
                               @JsonProperty("parameters") Map<String, Object> parameters) {

            /**
             * Create tool function definition.
             *
             * @param description tool function description.
             * @param name        tool function name.
             * @param jsonSchema  tool function schema as json.
             */
            @ConstructorBinding
            public Function(String description, String name, String jsonSchema) {
                this(description, name, new JsonHelper().fromJsonToMap(jsonSchema));
            }
        }
    }

    /**
     * 聊天补全请求对象
     *
     * <p>封装调用聊天模型所需的参数。</p>
     *
     * <p>把对话历史和推理选项一起编码为请求。模型选择、采样参数和工具候选均由这些组件传递给服务端。
     *
     * @param model       所要调用的模型编码
     * @param messages    调用语言模型时，将当前对话信息列表作为提示输入给模型， 按照 {"role": "user", "content": "你好"} 的json 数组形式进行传参； 可能的消息类型包括 System message、User message、Assistant message 和 Tool message。
     * @param requestId   由用户端传参，需保证唯一性；用于区分每次请求的唯一标识，用户端不传时平台会默认生成。
     * @param doSample    do_sample 为 true 时启用采样策略，do_sample 为 false 时采样策略 temperature、top_p 将不生效。默认值为 true。
     * @param stream      使用同步调用时，此参数应当设置为 fasle 或者省略。表示模型生成完所有内容后一次性返回所有内容。默认值为 false。
     *                    如果设置为 true，模型将通过标准 Event Stream ，逐块返回模型生成内容。Event Stream 结束时会返回一条data: [DONE]消息。
     * @param temperature 采样温度，控制输出的随机性，必须为正数。
     *                    取值范围是：(0.0,1.0]，不能等于 0，默认值为 0.95,值越大，会使输出更随机，更具创造性；值越小，输出会更加稳定或确定
     *                    建议您根据应用场景调整 top_p 或 temperature 参数，但不要同时调整两个参数
     * @param topP        用温度取样的另一种方法，称为核取样。
     *                    取值范围是：(0.0, 1.0) 开区间，不能等于 0 或 1，默认值为 0.7
     *                    模型考虑具有 top_p 概率质量tokens的结果
     *                    例如：0.1 意味着模型解码器只考虑从前 10% 的概率的候选集中取tokens
     *                    建议您根据应用场景调整 top_p 或 temperature 参数，但不要同时调整两个参数
     * @param maxTokens   模型输出最大 tokens，最大输出为8192，默认值为1024
     * @param stop        停止生成的标识列表，当生成内容包含这些标识时停止生成
     * @param tools       可供模型调用的工具列表
     * @param toolChoice  模型选择工具的策略
     * @param user        用户标识，用于追踪和监控
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ChatCompletionRequest(
            @JsonProperty("request_id") String requestId,
            @JsonProperty("model") String model,
            @JsonProperty("messages") List<ChatCompletionMessage> messages,
            @JsonProperty("do_sample") Boolean doSample,
            @JsonProperty("stream") Boolean stream,
            @JsonProperty("temperature") Double temperature,
            @JsonProperty("top_p") Double topP,
            @JsonProperty("max_tokens") Integer maxTokens,
            @JsonProperty("stop") List<String> stop,
            @JsonProperty("tools") List<FunctionTool> tools,
            @JsonProperty("tool_choice") String toolChoice,
            @JsonProperty("user_id") String user) {

        /**
         * Shortcut constructor for a chat completion request with the given messages and model.
         *
         * @param requestId   A unique identifier for the request.
         * @param model       ID of the model to use.
         * @param messages    A list of messages comprising the conversation so far.
         * @param temperature What sampling temperature to use, between 0 and 1.
         */
        public ChatCompletionRequest(String requestId, String model, List<ChatCompletionMessage> messages, Double temperature) {
            this(requestId, model, messages, null, null, temperature, null,
                    null, null, null, null, null);
        }

        /**
         * Shortcut constructor for a chat completion request with the given messages, model and control for streaming.
         *
         * @param requestId   A unique identifier for the request.
         * @param model       ID of the model to use.
         * @param messages    A list of messages comprising the conversation so far.
         * @param temperature What sampling temperature to use, between 0 and 1.
         * @param stream      If set, partial message deltas will be sent.Tokens will be sent as data-only server-sent events
         *                    as they become available, with the stream terminated by a data: [DONE] message.
         */
        public ChatCompletionRequest(String requestId, String model, List<ChatCompletionMessage> messages, Double temperature, boolean stream) {
            this(requestId, model, messages, null, stream, temperature, null, null, null, null, null, null);
        }

        /**
         * Shortcut constructor for a chat completion request with the given messages, model, tools and tool choice.
         * Streaming is set to false, temperature to 0.8 and all other parameters are null.
         *
         * @param requestId  A unique identifier for the request.
         * @param model      ID of the model to use.
         * @param messages   A list of messages comprising the conversation so far.
         * @param tools      A list of tools the model may call. Currently, only functions are supported as a tool.
         * @param toolChoice Controls which (if any) function is called by the model.
         */
        public ChatCompletionRequest(String requestId,
                                     String model,
                                     List<ChatCompletionMessage> messages,
                                     List<FunctionTool> tools,
                                     String toolChoice) {
            this(requestId, model, messages, null, false, 0.95d, null, null, null, tools, toolChoice, null);
        }

        /**
         * Shortcut constructor for a chat completion request with the given messages, model, tools and tool choice.
         * Streaming is set to false, temperature to 0.8 and all other parameters are null.
         *
         * @param requestId A unique identifier for the request.
         * @param messages  A list of messages comprising the conversation so far.
         * @param stream    If set, partial message deltas will be sent.Tokens will be sent as data-only server-sent events
         *                  as they become available, with the stream terminated by a data: [DONE] message.
         */
        public ChatCompletionRequest(String requestId, List<ChatCompletionMessage> messages, Boolean stream) {
            this(requestId, null, messages, null, stream, null, null, null, null, null, null, null);
        }

        /**
         * 用于控制模型是如何选择要调用的函数，仅当工具类型为function时补充。默认为auto，当前仅支持auto
         *
         * <p>携带对话请求中的工具选择模式，供服务端判断是否可自行选择工具或需要遵从调用方指定。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-05-05
         */
        public enum ToolChoice {

            /**
             * 由上游服务自动选择处理模型。
             */
            @JsonProperty("auto") AUTO

        }

        /**
         * Helper factory that creates a tool_choice of type 'none', 'auto' or selected function by name.
         *
         * <p>构造对话请求中指定名称的函数选择值，供需要显式选择工具的调用方使用。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-05-05
         */
        public static class ToolChoiceBuilder {
            /**
             * Model can pick between generating a message or calling a function.
             */
            public static final String AUTO = "none";
            /**
             * Model will not call a function and instead generates a message
             */
            public static final String NONE = "none";

            /**
             * Specifying a particular function forces the model to call that function.
             *
             * @param functionName 用于定位工具或函数的名称
             * @return 供请求指定工具的 JSON 表示
             */
            public static String FUNCTION(String functionName) {
                return new JsonHelper().toJson(Map.of("type", "function", "function", Map.of("name", functionName)));
            }
        }

    }

    /**
     * 承载一次聊天请求或模型响应中的消息。
     *
     * <p>消息角色决定正文在会话中的用途。工具调用相关字段用于携带模型给出的结构化调用信息或对应标识。
     *
     * @param content   此消息的正文内容
     * @param role      消息所属的角色
     * @param name      当前条目或上游模型的名称
     * @param toolCalls 模型请求执行的工具调用
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ChatCompletionMessage(
            @JsonProperty("content") String content,
            @JsonProperty("role") Role role,
            @JsonProperty("name") String name,
            @JsonProperty("tool_calls") List<ToolCall> toolCalls) {

        /**
         * Create a chat completion message with the given content and role. All other fields are null.
         *
         * @param content The contents of the message.
         * @param role    The role of the author of this message.
         */
        public ChatCompletionMessage(String content, Role role) {
            this(content, role, null, null);
        }

        /**
         * The role of the author of this message.
         *
         * <p>将对话参与方或消息用途编码为协议值，使服务端能区分系统指令、用户输入、助手输出及工具结果。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-05-05
         */
        public enum Role {
            /**
             * System message.
             */
            @JsonProperty("system") SYSTEM,
            /**
             * User message.
             */
            @JsonProperty("user") USER,
            /**
             * Assistant message.
             */
            @JsonProperty("assistant") ASSISTANT
        }

        /**
         * The relevant tool call.
         *
         * <p>承载模型要求执行的某一次调用及其标识。调用方可以用该标识关联实际工具处理结果。
         *
         * @param id       The ID of the tool call. This ID must be referenced when you submit the tool outputs in using the
         *                 Submit tool outputs to run endpoint.
         * @param type     The type of tool call the output is required for. For now, this is always function.
         * @param function The function definition.
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-05-05
         */
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public record ToolCall(
                @JsonProperty("id") String id,
                @JsonProperty("type") String type,
                @JsonProperty("function") ChatCompletionFunction function) {
        }

        /**
         * The function definition.
         *
         * <p>保存模型选择的函数名及参数表示，供工具执行前解析和校验。
         *
         * @param name      The name of the function.
         * @param arguments The arguments that the model expects you to pass to the function.
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-05-05
         */
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public record ChatCompletionFunction(
                @JsonProperty("name") String name,
                @JsonProperty("arguments") String arguments) {
        }
    }

    /**
     * 模型同步调用响应内容
     * Represents a chat completion response returned by model, based on the provided
     * input.
     *
     * <p>承载完整响应中的候选、模型标识与用量等信息，供同步调用方选择和解释最终生成结果。
     *
     * @param id        A unique identifier for the chat completion.
     * @param created   The Unix timestamp (in seconds) of when the chat completion was
     *                  created.
     * @param model     The model used for the chat completion.
     * @param choices   A list of chat completion choices.
     * @param usage     Usage statistics for the completion request.
     * @param object    待比较的对象
     * @param requestId 上游或调用方分配的请求标识
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ChatCompletion(
            @JsonProperty("id") String id,
            @JsonProperty("object") String object,
            @JsonProperty("created") Long created,
            @JsonProperty("model") String model,
            @JsonProperty("choices") List<Choice> choices,
            @JsonProperty("request_id") String requestId,
            @JsonProperty("usage") Usage usage) {
        // @formatter:on

        /**
         * Chat completion choice.
         *
         * <p>描述一个同步响应候选。索引可区分同一请求中的多个候选，结束原因用于解释该候选为何停止生成。
         *
         * @param index The index of the choice in the list of choices.
         * @param message A chat completion message generated by the model.
         * @param finishReason The reason the model stopped generating tokens.
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-05-05
         */
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public record Choice(
                // @formatter:off
                @JsonProperty("index") Integer index,
                @JsonProperty("message") ChatCompletionMessage message,
                @JsonProperty("finish_reason") ChatCompletionFinishReason finishReason) {
            // @formatter:on
        }
    }

    /**
     * Represents a streamed chunk of a chat completion response returned by model, based
     * on the provided input.
     *
     * <p>每个实例对应流式响应中的一个片段。解析时应按响应顺序处理，并按候选索引将增量合并到对应的结果。
     *
     * @param id        A unique identifier for the chat completion. Each chunk has the same ID.
     * @param object    The object type, which is always 'chat.completion.chunk'.
     * @param created   The Unix timestamp (in seconds) of when the chat completion was
     *                  created. Each chunk has the same timestamp.
     * @param model     The model used for the chat completion.
     * @param choices   A list of chat completion choices. Can be more than one if n is
     *                  greater than 1.
     * @param requestId 上游或调用方分配的请求标识
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ChatCompletionChunk(
            // @formatter:off
            @JsonProperty("id") String id,
            @JsonProperty("object") String object,
            @JsonProperty("created") Long created,
            @JsonProperty("model") String model,
            @JsonProperty("request_id") String requestId,
            @JsonProperty("choices") List<ChunkChoice> choices) {
        // @formatter:on

        /**
         * Chat completion choice.
         *
         * <p>描述流式片段中的单个候选增量。调用方沿用候选索引拼接后续片段。
         *
         * @param index        The index of the choice in the list of choices.
         * @param delta        A chat completion delta generated by streamed model responses.
         * @param finishReason The reason the model stopped generating tokens.
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-05-05
         */
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public record ChunkChoice(
                // @formatter:off
                @JsonProperty("index") Integer index,
                @JsonProperty("delta") ChatCompletionMessage delta,
                @JsonProperty("finish_reason") ChatCompletionFinishReason finishReason) {
            // @formatter:on
        }
    }

    // --------------------------------------------------------------------------
    // Embeddings
    // --------------------------------------------------------------------------

    /**
     * Usage statistics.
     *
     * <p>记录服务端报告的输入、输出及总 token 数，供调用侧分析模型用量。
     *
     * @param promptTokens     Number of tokens in the prompt.
     * @param totalTokens      Total number of tokens used in the request (prompt +
     *                         completion).
     * @param completionTokens Number of tokens in the generated completion. Only
     *                         applicable for completion requests.
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Usage(
            // @formatter:off
            @JsonProperty("prompt_tokens") Integer promptTokens,
            @JsonProperty("total_tokens") Integer totalTokens,
            @JsonProperty("completion_tokens") Integer completionTokens) {
        // @formatter:on
    }

    /**
     * Represents an embedding vector returned by embedding endpoint.
     *
     * <p>用索引关联输入位置与生成向量。批量响应中可根据索引将结果配对到原始输入。
     *
     * @param index     The index of the embedding in the list of embeddings.
     * @param embedding The embedding vector, which is a list of floats. The length of
     *                  vector depends on the model.
     * @param object    The object type, which is always 'embedding'.
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Embedding(
            @JsonProperty("index") Integer index,
            @JsonProperty("embedding") List<Double> embedding,
            @JsonProperty("object") String object) {

        /**
         * Create an embedding with the given index, embedding and object type set to
         * 'embedding'.
         *
         * @param index     The index of the embedding in the list of embeddings.
         * @param embedding The embedding vector, which is a list of floats. The length of
         *                  vector depends on the model.
         */
        public Embedding(Integer index, List<Double> embedding) {
            this(index, embedding, "embedding");
        }
    }

    /**
     * Creates an embedding vector representing the input text.
     *
     * <p>作为此调用流程的结构化数据载体，采用 {@code input}、{@code model} 等组件传递输入或输出。
     *
     * @param input Input text to embed, encoded as a string or array of tokens
     * @param model ID of the model to use.
     *              or base64.
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record EmbeddingRequest(
            @JsonProperty("input") String input,
            @JsonProperty("model") String model) {

    }

    /**
     * List of multiple embedding responses.
     *
     * <p>用于承载一次嵌入请求返回的多条向量记录，调用方可以结合记录索引区分输入。
     *
     * @param <T>    Type of the entities in the data list.
     * @param object Must have value "list".
     * @param data   List of entities.
     * @param model  ID of the model to use.
     * @param usage  Usage statistics for the completion request.
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record EmbeddingList<T>(
            // @formatter:off
            @JsonProperty("object") String object,
            @JsonProperty("data") List<T> data,
            @JsonProperty("model") String model,
            @JsonProperty("usage") Usage usage) {
        // @formatter:on
    }


    /**
     * The response object returned from the /embedding endpoint.
     *
     * <p>封装嵌入服务返回的向量数据，供调用方按请求的模型和输入读取结果。
     *
     * @param model  模型名称
     * @param data   模型生成的数组结果
     * @param usage  本次模型调用的 tokens 数量统计
     * @param object 结果类型，目前为 "list"
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record EmbeddingResponse(
            @JsonProperty("model") String model,
            @JsonProperty("data") List<EmbeddingResponseData> data,
            @JsonProperty("usage") EmbeddingResponseUsage usage,
            @JsonProperty("object") String object) {
    }

    /**
     * The response object returned from the /embeddings endpoint.
     *
     * <p>描述嵌入响应中的数据条目，并保存恢复输入输出对应关系所需的索引。
     *
     * @param index     结果下标
     * @param object    结果类型，目前为"embedding"
     * @param embedding embedding 的处理结果，返回向量化表征的数组，数组长度为1024
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record EmbeddingResponseData(
            @JsonProperty("index") Integer index,
            @JsonProperty("object") String object,
            @JsonProperty("embedding") List<Double> embedding) {
    }

    /**
     * 本次模型调用的 tokens 数量统计
     *
     * <p>携带嵌入服务报告的 token 计量数据，供调用端记录请求用量。
     *
     * @param promptTokens     用户输入的 tokens 数量
     * @param completionTokens 模型输出的 tokens 数量
     * @param totalTokens      总 tokens 数量
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-05-05
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record EmbeddingResponseUsage(
            @JsonProperty("prompt_tokens") Integer promptTokens,
            @JsonProperty("completion_tokens") Integer completionTokens,
            @JsonProperty("total_tokens") Integer totalTokens) {
    }

}
