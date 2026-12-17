package io.github.partmeai.ollama;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.util.Assert;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;


/**
 * 封装示例所需的 Ollama 原生接口调用。
 *
 * <p>在原生 HTTP 接口层组织 Ollama 生成、对话和嵌入请求，同时承载非流式响应与流式响应片段的协议对象。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-27
 */
public class MyOllamaApi {


    /**
     * 上游请求体缺失时使用的错误描述，初始值为 {@code "The request body can not be null."}。
     */
    public static final String REQUEST_BODY_NULL_ERROR = "The request body can not be null.";
    /**
     * 当前类使用的日志记录器。
     */
    private static final Log logger = LogFactory.getLog(MyOllamaApi.class);
    /**
     * 未单独设置时使用的默认值，表示上游服务的基础 URL，初始值为 {@code "http://localhost:11434"}。
     */
    private final static String DEFAULT_BASE_URL = "http://localhost:11434";
    /**
     * 将失败的 HTTP 响应转换为异常的处理器。
     */
    private final ResponseErrorHandler responseErrorHandler;

    /**
     * 发送同步 HTTP 请求的客户端。
     */
    private final RestClient restClient;

    /**
     * 发送异步或流式 HTTP 请求的客户端。
     */
    private final WebClient webClient;

    /**
     * Default constructor that uses the default localhost url.
     */
    public MyOllamaApi() {
        this(DEFAULT_BASE_URL);
    }

    /**
     * Crate a new OllamaApi instance with the given base url.
     *
     * @param baseUrl The base url of the Ollama server.
     */
    public MyOllamaApi(String baseUrl) {
        this(baseUrl, RestClient.builder());
    }

    /**
     * Crate a new OllamaApi instance with the given base url and
     * {@link RestClient.Builder}.
     *
     * @param baseUrl           The base url of the Ollama server.
     * @param restClientBuilder The {@link RestClient.Builder} to use.
     */
    public MyOllamaApi(String baseUrl, RestClient.Builder restClientBuilder) {

        this.responseErrorHandler = new MyOllamaApi.OllamaResponseErrorHandler();

        Consumer<HttpHeaders> defaultHeaders = headers -> {
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        };

        this.restClient = restClientBuilder.baseUrl(baseUrl).defaultHeaders(defaultHeaders).build();

        this.webClient = WebClient.builder().baseUrl(baseUrl).defaultHeaders(defaultHeaders).build();
    }

    /**
     * Generate a completion for the given prompt.
     *
     * @param completionRequest Completion request.
     * @return Completion response.
     */
    public MyOllamaApi.GenerateResponse generate(MyOllamaApi.GenerateRequest completionRequest) {
        Assert.notNull(completionRequest, REQUEST_BODY_NULL_ERROR);
        Assert.isTrue(completionRequest.stream() == false, "Stream mode must be disabled.");

        return this.restClient.post()
                .uri("/api/generate")
                .body(completionRequest)
                .retrieve()
                .onStatus(this.responseErrorHandler)
                .body(MyOllamaApi.GenerateResponse.class);
    }

    // --------------------------------------------------------------------------
    // Generate & Streaming Generate
    // --------------------------------------------------------------------------

    /**
     * Generate a streaming completion for the given prompt.
     *
     * @param completionRequest Completion request. The request must set the stream
     *                          property to true.
     * @return Completion response as a {@link Flux} stream.
     */
    public Flux<MyOllamaApi.GenerateResponse> generateStreaming(MyOllamaApi.GenerateRequest completionRequest) {
        Assert.notNull(completionRequest, REQUEST_BODY_NULL_ERROR);
        Assert.isTrue(completionRequest.stream(), "Request must set the steam property to true.");

        return webClient.post()
                .uri("/api/generate")
                .body(Mono.just(completionRequest), MyOllamaApi.GenerateRequest.class)
                .retrieve()
                .bodyToFlux(MyOllamaApi.GenerateResponse.class)
                .handle((data, sink) -> {
                    if (logger.isTraceEnabled()) {
                        logger.trace(data);
                    }
                    sink.next(data);
                });
    }

    /**
     * Generate the next message in a chat with a provided model.
     * <p>
     * This is a streaming endpoint (controlled by the 'stream' request property), so
     * there will be a series of responses. The final response object will include
     * statistics and additional data from the request.
     *
     * @param chatRequest Chat request.
     * @return Chat response.
     */
    public MyOllamaApi.ChatResponse chat(MyOllamaApi.ChatRequest chatRequest) {
        Assert.notNull(chatRequest, REQUEST_BODY_NULL_ERROR);
        Assert.isTrue(!chatRequest.stream(), "Stream mode must be disabled.");

        return this.restClient.post()
                .uri("/api/chat")
                .body(chatRequest)
                .retrieve()
                .onStatus(this.responseErrorHandler)
                .body(MyOllamaApi.ChatResponse.class);
    }

    /**
     * Streaming response for the chat completion request.
     *
     * @param chatRequest Chat request. The request must set the stream property to true.
     * @return Chat response as a {@link Flux} stream.
     */
    public Flux<MyOllamaApi.ChatResponse> streamingChat(MyOllamaApi.ChatRequest chatRequest) {
        Assert.notNull(chatRequest, REQUEST_BODY_NULL_ERROR);
        Assert.isTrue(chatRequest.stream(), "Request must set the steam property to true.");

        return webClient.post()
                .uri("/api/chat")
                .body(Mono.just(chatRequest), MyOllamaApi.GenerateRequest.class)
                .retrieve()
                .bodyToFlux(MyOllamaApi.ChatResponse.class)
                .handle((data, sink) -> {
                    if (logger.isTraceEnabled()) {
                        logger.trace(data);
                    }
                    sink.next(data);
                });
    }

    /**
     * Generate embeddings from a model.
     *
     * @param embeddingRequest Embedding request.
     * @return Embedding response.
     */
    public MyOllamaApi.EmbeddingResponse embeddings(MyOllamaApi.EmbeddingRequest embeddingRequest) {
        Assert.notNull(embeddingRequest, REQUEST_BODY_NULL_ERROR);

        return this.restClient.post()
                .uri("/api/embeddings")
                .body(embeddingRequest)
                .retrieve()
                .onStatus(this.responseErrorHandler)
                .body(MyOllamaApi.EmbeddingResponse.class);
    }

    // --------------------------------------------------------------------------
    // Chat & Streaming Chat
    // --------------------------------------------------------------------------

    /**
     * 将供应端 HTTP 错误转换为客户端异常。
     *
     * <p>检查上游 HTTP 状态，并在遇到失败响应时提取服务端信息转换为异常。
     *
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-27
     */
    private static class OllamaResponseErrorHandler implements ResponseErrorHandler {

        /**
         * 判断响应状态是否需要按错误处理。
         *
         * @param response 上游服务返回的响应
         * @return 响应表示失败时为 {@code true}
         * @throws IOException 读取或写入 I/O 数据失败时
         */
        @Override
        public boolean hasError(ClientHttpResponse response) throws IOException {
            return response.getStatusCode().isError();
        }

        /**
         * 读取失败响应并抛出相应的客户端异常。
         *
         * @param url      请求或资源的访问地址
         * @param method   本次调用使用的 HTTP 方法
         * @param response 上游服务返回的响应
         * @throws IOException 读取或写入 I/O 数据失败时
         */
        @Override
        public void handleError(URI url, HttpMethod method, ClientHttpResponse response) throws IOException {
            if (response.getStatusCode().isError()) {
                int statusCode = response.getStatusCode().value();
                String statusText = response.getStatusText();
                String message = StreamUtils.copyToString(response.getBody(), java.nio.charset.StandardCharsets.UTF_8);
                logger.warn(String.format("[%s] %s - %s", statusCode, statusText, message));
                throw new RuntimeException(String.format("[%s] %s - %s", statusCode, statusText, message));
            }
        }

    }

    /**
     * The request object sent to the /generate endpoint.
     *
     * <p>用于向 Ollama 生成端点传递提示、模型名称与推理选项，调用方可据此选择响应方式和上下文参数。
     *
     * @param model     (required) The model to use for completion.
     * @param prompt    (required) The prompt(s) to generate completions for.
     * @param format    (optional) The format to return the response in. Currently the only
     *                  accepted value is "json".
     * @param options   (optional) additional model parameters listed in the documentation
     *                  for the Modelfile such as temperature.
     * @param system    (optional) system prompt to (overrides what is defined in the Modelfile).
     * @param template  (optional) the full prompt or prompt template (overrides what is
     *                  defined in the Modelfile).
     * @param context   the context parameter returned from a previous request to /generate,
     *                  this can be used to keep a short conversational memory.
     * @param stream    (optional) if false the response will be returned as a single
     *                  response object, rather than a stream of objects.
     * @param raw       (optional) if true no formatting will be applied to the prompt and no
     *                  context will be returned. You may choose to use the raw parameter if you are
     *                  specifying a full templated prompt in your request to the API, and are managing
     *                  history yourself.
     * @param images    请求所包含的图像数据
     * @param keepAlive 模型在请求结束后继续留在服务端的时长配置
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-27
     */
    @JsonInclude(Include.NON_NULL)
    public record GenerateRequest(
            @JsonProperty("model") String model,
            @JsonProperty("prompt") String prompt,
            @JsonProperty("format") String format,
            @JsonProperty("options") Map<String, Object> options,
            @JsonProperty("system") String system,
            @JsonProperty("template") String template,
            @JsonProperty("context") List<Integer> context,
            @JsonProperty("stream") Boolean stream,
            @JsonProperty("raw") Boolean raw,
            @JsonProperty("images") List<String> images,
            @JsonProperty("keep_alive") String keepAlive) {

        /**
         * Short cut constructor to create a CompletionRequest without options.
         *
         * @param model  The model used for completion.
         * @param prompt The prompt(s) to generate completions for.
         * @param stream Whether to stream the response.
         */
        public GenerateRequest(String model, String prompt, Boolean stream) {
            this(model, prompt, null, null, null, null, null, stream, null, null, null);
        }

        /**
         * Short cut constructor to create a CompletionRequest without options.
         *
         * @param model            The model used for completion.
         * @param prompt           The prompt(s) to generate completions for.
         * @param enableJsonFormat Whether to return the response in json format.
         * @param stream           Whether to stream the response.
         */
        public GenerateRequest(String model, String prompt, boolean enableJsonFormat, Boolean stream) {
            this(model, prompt, (enableJsonFormat) ? "json" : null, null, null, null, null, stream, null, null, null);
        }

        /**
         * Create a CompletionRequest builder.
         *
         * @param prompt The prompt(s) to generate completions for.
         * @return 用于逐项配置的新构建器
         */
        public static MyOllamaApi.GenerateRequest.Builder builder(String prompt) {
            return new MyOllamaApi.GenerateRequest.Builder(prompt);
        }

        /**
         * 逐项设置 {@code GenerateRequest} 的参数并创建实例。
         *
         * <p>逐项填写 {@code GenerateRequest} 的 {@code prompt}、{@code model}、{@code format}、{@code options}、{@code system} 等参数，调用 {@code build()} 后得到配置完成的实例。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-27
         */
        public static class Builder {

            /**
             * 用于指导模型处理本次输入的提示。
             */
            private final String prompt;
            /**
             * 服务使用的模型名称或模型配置。
             */
            private String model;
            /**
             * 服务使用的音频或文本格式。
             */
            private String format;
            /**
             * 模型调用或客户端构建所用的选项。
             */
            private Map<String, Object> options;
            /**
             * 可选的系统提示词。
             */
            private String system;
            /**
             * 用于渲染输入的模板。
             */
            private String template;
            /**
             * 当前调用携带的上下文。
             */
            private List<Integer> context;
            /**
             * 是否要求上游以流式响应返回。
             */
            private Boolean stream;
            /**
             * 原始内容输出选项。
             */
            private Boolean raw;
            /**
             * 请求所包含的图像数据。
             */
            private List<String> images;
            /**
             * 模型在请求结束后继续留在服务端的时长配置。
             */
            private String keepAlive;

            /**
             * 使用传入的参数初始化 {@code Builder}。
             *
             * @param prompt 用于指导模型处理本次输入的提示
             */
            public Builder(String prompt) {
                this.prompt = prompt;
            }

            /**
             * 指定服务使用的模型名称或模型配置。
             *
             * @param model 服务使用的模型名称或模型配置
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.GenerateRequest.Builder withModel(String model) {
                this.model = model;
                return this;
            }

            /**
             * 指定服务使用的音频或文本格式。
             *
             * @param format 服务使用的音频或文本格式
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.GenerateRequest.Builder withFormat(String format) {
                this.format = format;
                return this;
            }

            /**
             * 指定模型调用或客户端构建所用的选项。
             *
             * @param options 模型调用或客户端构建所用的选项
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.GenerateRequest.Builder withOptions(Map<String, Object> options) {
                this.options = options;
                return this;
            }

            /**
             * 指定模型调用或客户端构建所用的选项。
             *
             * @param options 模型调用或客户端构建所用的选项
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.GenerateRequest.Builder withOptions(OllamaChatOptions options) {
                this.options = options.toMap();
                return this;
            }

            /**
             * 指定可选的系统提示词。
             *
             * @param system 可选的系统提示词
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.GenerateRequest.Builder withSystem(String system) {
                this.system = system;
                return this;
            }

            /**
             * 指定用于渲染输入的模板。
             *
             * @param template 用于渲染输入的模板
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.GenerateRequest.Builder withTemplate(String template) {
                this.template = template;
                return this;
            }

            /**
             * 指定当前调用携带的上下文。
             *
             * @param context 当前调用携带的上下文
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.GenerateRequest.Builder withContext(List<Integer> context) {
                this.context = context;
                return this;
            }

            /**
             * 指定是否要求上游以流式响应返回。
             *
             * @param stream 是否要求上游以流式响应返回
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.GenerateRequest.Builder withStream(Boolean stream) {
                this.stream = stream;
                return this;
            }

            /**
             * 指定原始内容输出选项。
             *
             * @param raw 原始内容输出选项
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.GenerateRequest.Builder withRaw(Boolean raw) {
                this.raw = raw;
                return this;
            }

            /**
             * 指定请求所包含的图像数据。
             *
             * @param images 请求所包含的图像数据
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.GenerateRequest.Builder withImages(List<String> images) {
                this.images = images;
                return this;
            }

            /**
             * 指定模型在请求结束后继续留在服务端的时长配置。
             *
             * @param keepAlive 模型在请求结束后继续留在服务端的时长配置
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.GenerateRequest.Builder withKeepAlive(String keepAlive) {
                this.keepAlive = keepAlive;
                return this;
            }

            /**
             * 使用当前构建器中的参数创建 {@code MyOllamaApi.GenerateRequest}。
             *
             * @return 按当前配置创建的实例
             */
            public MyOllamaApi.GenerateRequest build() {
                return new MyOllamaApi.GenerateRequest(model, prompt, format, options, system, template, context, stream, raw, images, keepAlive);
            }

        }
    }

    /**
     * The response object returned from the /generate endpoint. To calculate how fast the
     * response is generated in tokens per second (token/s), divide eval_count /
     * eval_duration.
     *
     * <p>承载 Ollama 文本生成的内容与请求运行信息。同步调用读取完整内容，流式请求应逐条读取直到完成。
     *
     * @param model              The model used for completion.
     * @param createdAt          When the request was made.
     * @param response           The completion response. Empty if the response was streamed, if not
     *                           streamed, this will contain the full response
     * @param done               Whether this is the final response. If true, this response may be
     *                           followed by another response with the following, additional fields: context,
     *                           prompt_eval_count, prompt_eval_duration, eval_count, eval_duration.
     * @param context            Encoding of the conversation used in this response, this can be sent
     *                           in the next request to keep a conversational memory.
     * @param totalDuration      Time spent generating the response.
     * @param loadDuration       Time spent loading the model.
     * @param promptEvalCount    Number of times the prompt was evaluated.
     * @param promptEvalDuration Time spent evaluating the prompt.
     * @param evalCount          Number of tokens in the response.
     * @param evalDuration       Time spent generating the response.
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-27
     */
    @JsonInclude(Include.NON_NULL)
    public record GenerateResponse(
            @JsonProperty("model") String model,
            @JsonProperty("created_at") Instant createdAt,
            @JsonProperty("response") String response,
            @JsonProperty("done") Boolean done,
            @JsonProperty("context") List<Integer> context,
            @JsonProperty("total_duration") Duration totalDuration,
            @JsonProperty("load_duration") Duration loadDuration,
            @JsonProperty("prompt_eval_count") Integer promptEvalCount,
            @JsonProperty("prompt_eval_duration") Duration promptEvalDuration,
            @JsonProperty("eval_count") Integer evalCount,
            @JsonProperty("eval_duration") Duration evalDuration) {
    }

    /**
     * Chat message object.
     *
     * <p>封装一次原生对话中的角色和正文，包含图像时随对应消息提交给模型。
     *
     * @param role    The role of the message of type {@link MyOllamaApi.Message.Role}.
     * @param content The content of the message.
     * @param images  The list of base64-encoded images to send with the message.
     *                Requires multimodal models such as llava or bakllava.
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-27
     */
    @JsonInclude(Include.NON_NULL)
    public record Message(
            @JsonProperty("role") MyOllamaApi.Message.Role role,
            @JsonProperty("content") String content,
            @JsonProperty("images") List<String> images) {

        /**
         * 创建用于配置 {@code Message} 的构建器。
         *
         * @param role 消息所属的角色
         * @return 用于逐项配置的新构建器
         */
        public static MyOllamaApi.Message.Builder builder(MyOllamaApi.Message.Role role) {
            return new MyOllamaApi.Message.Builder(role);
        }

        /**
         * The role of the message in the conversation.
         *
         * <p>将对话参与方或消息用途编码为协议值，使服务端能区分系统指令、用户输入、助手输出及工具结果。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-27
         */
        public enum Role {

            /**
             * System message type used as instructions to the model.
             */
            @JsonProperty("system") SYSTEM,
            /**
             * User message type.
             */
            @JsonProperty("user") USER,
            /**
             * Assistant message type. Usually the response from the model.
             */
            @JsonProperty("assistant") ASSISTANT;

        }

        /**
         * 逐项设置 {@code Message} 的参数并创建实例。
         *
         * <p>逐项填写 {@code Message} 的 {@code role}、{@code content}、{@code images} 等参数，调用 {@code build()} 后得到配置完成的实例。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-27
         */
        public static class Builder {

            /**
             * 消息所属的角色。
             */
            private final MyOllamaApi.Message.Role role;
            /**
             * 此消息的正文内容。
             */
            private String content;
            /**
             * 请求所包含的图像数据。
             */
            private List<String> images;

            /**
             * 使用传入的参数初始化 {@code Builder}。
             *
             * @param role 消息所属的角色
             */
            public Builder(MyOllamaApi.Message.Role role) {
                this.role = role;
            }

            /**
             * 指定此消息的正文内容。
             *
             * @param content 此消息的正文内容
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.Message.Builder withContent(String content) {
                this.content = content;
                return this;
            }

            /**
             * 指定请求所包含的图像数据。
             *
             * @param images 请求所包含的图像数据
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.Message.Builder withImages(List<String> images) {
                this.images = images;
                return this;
            }

            /**
             * 使用当前构建器中的参数创建 {@code MyOllamaApi.Message}。
             *
             * @return 按当前配置创建的实例
             */
            public MyOllamaApi.Message build() {
                return new MyOllamaApi.Message(role, content, images);
            }

        }
    }

    /**
     * Chat request object.
     *
     * <p>将按时间排列的消息与模型选项一起发往原生对话端点。
     *
     * @param model     The model to use for completion.
     * @param messages  The list of messages to chat with.
     * @param stream    Whether to stream the response.
     * @param format    The format to return the response in. Currently, the only accepted
     *                  value is "json".
     * @param keepAlive The duration to keep the model loaded in ollama while idle. https://pkg.go.dev/time#ParseDuration
     * @param options   Additional model parameters. You can use the {@link OllamaChatOptions} builder
     *                  to create the options then {@link OllamaChatOptions#toMap()} to convert the options into a
     *                  map.
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-27
     */
    @JsonInclude(Include.NON_NULL)
    public record ChatRequest(
            @JsonProperty("model") String model,
            @JsonProperty("messages") List<MyOllamaApi.Message> messages,
            @JsonProperty("stream") Boolean stream,
            @JsonProperty("format") String format,
            @JsonProperty("keep_alive") String keepAlive,
            @JsonProperty("options") Map<String, Object> options) {

        /**
         * 创建用于配置 {@code ChatRequest} 的构建器。
         *
         * @param model 服务使用的模型名称或模型配置
         * @return 用于逐项配置的新构建器
         */
        public static MyOllamaApi.ChatRequest.Builder builder(String model) {
            return new MyOllamaApi.ChatRequest.Builder(model);
        }

        /**
         * 逐项设置 {@code ChatRequest} 的参数并创建实例。
         *
         * <p>逐项填写 {@code ChatRequest} 的 {@code model}、{@code messages}、{@code stream}、{@code format}、{@code keepAlive} 等参数，调用 {@code build()} 后得到配置完成的实例。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-27
         */
        public static class Builder {

            /**
             * 服务使用的模型名称或模型配置。
             */
            private final String model;
            /**
             * 按上下文顺序提供给模型的消息列表。
             */
            private List<MyOllamaApi.Message> messages = List.of();
            /**
             * 是否要求上游以流式响应返回，初始值为 {@code false}。
             */
            private boolean stream = false;
            /**
             * 服务使用的音频或文本格式。
             */
            private String format;
            /**
             * 模型在请求结束后继续留在服务端的时长配置。
             */
            private String keepAlive;
            /**
             * 模型调用或客户端构建所用的选项。
             */
            private Map<String, Object> options = Map.of();

            /**
             * 使用传入的参数初始化 {@code Builder}。
             *
             * @param model 服务使用的模型名称或模型配置
             */
            public Builder(String model) {
                Assert.notNull(model, "The model can not be null.");
                this.model = model;
            }

            /**
             * 指定按上下文顺序提供给模型的消息列表。
             *
             * @param messages 按上下文顺序提供给模型的消息列表
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.ChatRequest.Builder withMessages(List<MyOllamaApi.Message> messages) {
                this.messages = messages;
                return this;
            }

            /**
             * 指定是否要求上游以流式响应返回。
             *
             * @param stream 是否要求上游以流式响应返回
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.ChatRequest.Builder withStream(boolean stream) {
                this.stream = stream;
                return this;
            }

            /**
             * 指定服务使用的音频或文本格式。
             *
             * @param format 服务使用的音频或文本格式
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.ChatRequest.Builder withFormat(String format) {
                this.format = format;
                return this;
            }

            /**
             * 指定模型在请求结束后继续留在服务端的时长配置。
             *
             * @param keepAlive 模型在请求结束后继续留在服务端的时长配置
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.ChatRequest.Builder withKeepAlive(String keepAlive) {
                this.keepAlive = keepAlive;
                return this;
            }

            /**
             * 指定模型调用或客户端构建所用的选项。
             *
             * @param options 模型调用或客户端构建所用的选项
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.ChatRequest.Builder withOptions(Map<String, Object> options) {
                Objects.requireNonNull(options, "The options can not be null.");

                this.options = OllamaChatOptions.filterNonSupportedFields(options);
                return this;
            }

            /**
             * 指定模型调用或客户端构建所用的选项。
             *
             * @param options 模型调用或客户端构建所用的选项
             * @return 当前配置对象，便于继续设置其他选项
             */
            public MyOllamaApi.ChatRequest.Builder withOptions(OllamaChatOptions options) {
                Objects.requireNonNull(options, "The options can not be null.");
                this.options = OllamaChatOptions.filterNonSupportedFields(options.toMap());
                return this;
            }

            /**
             * 使用当前构建器中的参数创建 {@code MyOllamaApi.ChatRequest}。
             *
             * @return 按当前配置创建的实例
             */
            public MyOllamaApi.ChatRequest build() {
                return new MyOllamaApi.ChatRequest(model, messages, stream, format, keepAlive, options);
            }
        }
    }

    // --------------------------------------------------------------------------
    // Embeddings
    // --------------------------------------------------------------------------

    /**
     * Ollama chat response object.
     *
     * <p>承载原生对话返回的消息、完成状态及可用的生成指标。
     *
     * @param model              The model name used for completion.
     * @param createdAt          When the request was made.
     * @param message            The response {@link MyOllamaApi.Message} with {@link MyOllamaApi.Message.Role#ASSISTANT}.
     * @param done               Whether this is the final response. For streaming response only the
     *                           last message is marked as done. If true, this response may be followed by another
     *                           response with the following, additional fields: context, prompt_eval_count,
     *                           prompt_eval_duration, eval_count, eval_duration.
     * @param totalDuration      Time spent generating the response.
     * @param loadDuration       Time spent loading the model.
     * @param promptEvalCount    number of tokens in the prompt.(*)
     * @param promptEvalDuration time spent evaluating the prompt.
     * @param evalCount          number of tokens in the response.
     * @param evalDuration       time spent generating the response.
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-27
     * @see <a href=
     * "https://github.com/jmorganca/ollama/blob/main/docs/api.md#generate-a-chat-completion">Chat
     * Completion API</a>
     * @see <a href="https://github.com/jmorganca/ollama/blob/main/api/types.go">Ollama
     * Types</a>
     */
    @JsonInclude(Include.NON_NULL)
    public record ChatResponse(
            @JsonProperty("model") String model,
            @JsonProperty("created_at") Instant createdAt,
            @JsonProperty("message") MyOllamaApi.Message message,
            @JsonProperty("done") Boolean done,
            @JsonProperty("total_duration") Duration totalDuration,
            @JsonProperty("load_duration") Duration loadDuration,
            @JsonProperty("prompt_eval_count") Integer promptEvalCount,
            @JsonProperty("prompt_eval_duration") Duration promptEvalDuration,
            @JsonProperty("eval_count") Integer evalCount,
            @JsonProperty("eval_duration") Duration evalDuration) {
    }

    /**
     * Generate embeddings from a model.
     *
     * <p>作为此调用流程的结构化数据载体，采用 {@code model}、{@code prompt}、{@code keepAlive}、{@code options} 等组件传递输入或输出。
     *
     * @param model     The name of model to generate embeddings from.
     * @param prompt    The text to generate embeddings for.
     * @param options   Additional model parameters listed in the documentation for the
     *                  Modelfile such as temperature.
     * @param keepAlive 模型在请求结束后继续留在服务端的时长配置
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-27
     */
    @JsonInclude(Include.NON_NULL)
    public record EmbeddingRequest(
            @JsonProperty("model") String model,
            @JsonProperty("prompt") String prompt,
            @JsonProperty("keep_alive") Duration keepAlive,
            @JsonProperty("options") Map<String, Object> options) {

        /**
         * short cut constructor to create a EmbeddingRequest without options.
         *
         * @param model  The name of model to generate embeddings from.
         * @param prompt The text to generate embeddings for.
         */
        public EmbeddingRequest(String model, String prompt) {
            this(model, prompt, null, null);
        }
    }

    /**
     * The response object returned from the /embedding endpoint.
     *
     * <p>封装嵌入服务返回的向量数据，供调用方按请求的模型和输入读取结果。
     *
     * @param embedding The embedding generated from the model.
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-27
     */
    @JsonInclude(Include.NON_NULL)
    public record EmbeddingResponse(
            @JsonProperty("embedding") List<Double> embedding) {
    }

}
