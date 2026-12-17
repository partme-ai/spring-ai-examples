package io.github.partmeai.ollama.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.partmeai.ollama.autoconfigure.UnifiedTtsConnectionProperties;
import org.springframework.ai.model.ApiKey;
import org.springframework.ai.model.NoopApiKey;
import org.springframework.ai.model.SimpleApiKey;
import org.springframework.ai.retry.RetryUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.Assert;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

/**
 * 封装语音接口的 HTTP 调用及其请求响应对象。
 *
 * <p>在 HTTP 边界定义语音接口的路径和协议对象，供上层客户端或模型处理输入参数和服务响应。
 *
 * @author hiwepy@gmail.com
 * @since 2025-10-19
 */
public class UnifiedTtsAudioApi {

    /** 未单独设置时使用的默认值，表示语音合成使用的音色，初始值为 {@code "zh-CN-XiaoxiaoNeural"}。 */
    public static final String DEFAULT_VOICE = "zh-CN-XiaoxiaoNeural";
    /** 未单独设置时使用的默认值，表示语音播放或合成速度，初始值为 {@code 1.1F}。 */
    public static final Float DEFAULT_SPEED = 1.1F;
    /** 未单独设置时使用的默认值，表示语音音高设置，初始值为 {@code 1.0F}。 */
    public static final Float DEFAULT_PITCH = 1.0F;
    /** 未单独设置时使用的默认值，表示播放或合成的音量设置，初始值为 {@code 0.9F}。 */
    public static final Float DEFAULT_VOLUME = 0.9F;
    /** 未单独设置时使用的默认值，表示服务使用的音频或文本格式，初始值为 {@code "mp3"}。 */
    public static final String DEFAULT_FORMAT = "mp3";
    /** 访问语音服务使用的默认鉴权值。 */
    public static final String API_KEY = "X-API-Key";

    /** 发送同步 HTTP 请求的客户端。 */
    private final RestClient restClient;
    /** 发送异步或流式 HTTP 请求的客户端。 */
    private final WebClient webClient;

    /**
     * Create a new audio api.
     * @param baseUrl api base URL.
     * @param apiKey UnifiedTts apiKey.
     * @param headers the http headers to use.
     * @param restClientBuilder RestClient builder.
     * @param webClientBuilder WebClient builder.
     * @param responseErrorHandler Response error handler.
     */
    public UnifiedTtsAudioApi(String baseUrl, ApiKey apiKey, MultiValueMap<String, String> headers,
                              RestClient.Builder restClientBuilder, WebClient.Builder webClientBuilder,
                              ResponseErrorHandler responseErrorHandler) {

        Consumer<HttpHeaders> authHeaders = h -> {
            headers.forEach(h::addAll);
        };

        // @formatter:off
        this.restClient = restClientBuilder.clone()
                .baseUrl(baseUrl)
                .defaultHeaders(authHeaders)
                .defaultStatusHandler(responseErrorHandler)
                .defaultRequest(requestHeadersSpec -> {
                    if (!(apiKey instanceof NoopApiKey)) {
                        requestHeadersSpec.header(API_KEY, apiKey.getValue());
                    }
                })
                .build();

        this.webClient = webClientBuilder.clone()
                .baseUrl(baseUrl)
                .defaultHeaders(authHeaders)
                .defaultRequest(requestHeadersSpec -> {
                    if (!(apiKey instanceof NoopApiKey)) {
                        requestHeadersSpec.header(API_KEY, apiKey.getValue());
                    }
                })
                .build(); // @formatter:on
    }

    /**
     * 创建用于配置 {@code UnifiedTtsAudioApi} 的构建器。
     *
     * @return 用于逐项配置的新构建器
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * TTS is an AI model that converts text to natural sounding spoken text.
     * <a href="https://unifiedtts.com/zh/api-docs/models">TTS</a>
     *
     * <p>保存音频合成请求使用的模型标识，供配置请求或选择服务端模型。
     *
     * @author luffy
     * @since 2025-10-19
     */
    public enum TtsModel {

        // @formatter:off
        /**
         * Edge TTS model
         */
        @JsonProperty("edge-tts")
        EDGE_TTS("edge-tts"),
        /**
         * Azure TTS model
         */
        @JsonProperty("azure-tts")
        AZURE_TTS("azure-tts"),
        /**
         * CosyVoice v1 model
         */
        @JsonProperty("cosyvoice-v1")
        COSYVOICE_V1("cosyvoice-v1"),
        /**
         * CosyVoice v2 model
         */
        @JsonProperty("cosyvoice-v2")
        COSYVOICE_V2("cosyvoice-v2"),
        /**
         * Sambert v1 model
         */
        @JsonProperty("sambert-v1")
        SAMBERT_V1("sambert-v1"),
        /**
         * Speech 2.5 HD Preview model
         */
        @JsonProperty("speech-2.5-hd-preview")
        SPEECH_2_5_HD_PREVIEW("speech-2.5-hd-preview"),
        /**
         * Speech 2.5 Turbo Preview model
         */
        @JsonProperty("speech-2.5-turbo-preview")
        SPEECH_2_5_TURBO_PREVIEW("speech-2.5-turbo-preview"),
        /**
         * Speech 02 HD model
         */
        @JsonProperty("speech-02-hd")
        SPEECH_02_HD("speech-02-hd"),
        /**
         * Speech 02 Turbo model
         */
        @JsonProperty("speech-02-turbo")
        SPEECH_02_TURBO("speech-02-turbo"),
        /**
         * Speech 01 HD model
         */
        @JsonProperty("speech-01-hd")
        SPEECH_01_HD("speech-01-hd"),
        /**
         * Speech 01 Turbo model
         */
        @JsonProperty("speech-01-turbo")
        SPEECH_01_TURBO("speech-01-turbo"),
        /**
         * Eleven Flash v2 model
         */
        @JsonProperty("eleven_flash_v2")
        ELEVEN_FLASH_V2("eleven_flash_v2"),
        /**
         * Eleven Flash v2.5 model
         */
        @JsonProperty("eleven_flash_v2_5")
        ELEVEN_FLASH_V2_5("eleven_flash_v2_5"),
        /**
         * Eleven Turbo v2 model
         */
        @JsonProperty("eleven_turbo_v2")
        ELEVEN_TURBO_V2("eleven_turbo_v2"),
        /**
         * Eleven Turbo v2.5 model
         */
        @JsonProperty("eleven_turbo_v2_5")
        ELEVEN_TURBO_V2_5("eleven_turbo_v2_5"),
        /**
         * Eleven Multilingual v2 model
         */
        @JsonProperty("eleven_multilingual_v2")
        ELEVEN_MULTILINGUAL_V2("eleven_multilingual_v2");

        // @formatter:on

        /**
         * 枚举值在接口中的字符串表示。
         */
        public final String value;

        /**
         * 使用传入的参数初始化 {@code TtsModel}。
         *
         * @param value 传给接口或经过映射的值
         */
        TtsModel(String value) {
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
     * 承载语音服务提供的模型列表响应。
     *
     * <p>将服务端模型目录的返回内容封装为独立响应，供调用方选择后续合成使用的模型。
     *
     * @param success   本次处理是否成功
     * @param message   提交给当前处理流程的消息
     * @param timestamp 响应中附带的时间标记
     * @param data      服务响应中的数据内容
     * @author hiwepy@gmail.com
     * @since 2025-10-19
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SpeechModelResponse(
            @JsonProperty("success") Boolean success,
            @JsonProperty("message") String message,
            @JsonProperty("timestamp") Long timestamp,
            @JsonProperty("data") List<String> data) {
    }

    /**
     * 承载指定语音模型可用的音色响应。
     *
     * <p>将音色查询返回的结果与实际合成请求区分，供调用方先查询模型可用音色再构造合成参数。
     *
     * @param success   本次处理是否成功
     * @param message   提交给当前处理流程的消息
     * @param errorCode 用于区分失败原因的错误码
     * @param timestamp 响应中附带的时间标记
     * @param data      服务响应中的数据内容
     * @author hiwepy@gmail.com
     * @since 2025-10-19
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SpeechModelVoiceResponse(
            @JsonProperty("success") Boolean success,
            @JsonProperty("message") String message,
            @JsonProperty("errorCode") String errorCode,
            @JsonProperty("timestamp") Long timestamp,
            @JsonProperty("data") List<ModelVoice> data) {

        /**
         * 描述可用于语音合成的模型音色。
         *
         * <p>表示语音模型可选的一条音色记录，供后续合成调用选择对应标识。
         *
         * @param voiceId     语音服务用于选择音色的标识
         * @param voiceName   语音服务所用的音色名称
         * @param gender      音色所标注的性别信息
         * @param description 功能或对象的文字说明
         * @author hiwepy@gmail.com
         * @since 2025-10-19
         */
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public record ModelVoice(
                @JsonProperty("voiceId") String voiceId,
                @JsonProperty("voiceName") String voiceName,
                @JsonProperty("gender") String gender,
                @JsonProperty("description") String description) {
        }

    }

    /**
     * Request to generates audio from the input text.
     *
     * <p>在语音合成请求中携带文本、音色、格式及后端支持的其他合成选项。
     *
     * @param text   The input text to convert to speech.
     * @param model  服务使用的模型名称或模型配置
     * @param voice  语音合成使用的音色
     * @param format 服务使用的音频或文本格式
     * @param speed  语音播放或合成速度
     * @param pitch  语音音高设置
     * @param volume 播放或合成的音量设置
     * @author hiwepy@gmail.com
     * @since 2025-10-19
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SpeechRequest(
            @JsonProperty("model") TtsModel model, // TTS模型名称，可通过模型列表接口获取
            @JsonProperty("text") String text, // 要转换为语音的文本内容（最大支持10,000字符）
            @JsonProperty("voice") String voice, // 音色ID，每个模型下的音色唯一标识
            @JsonProperty("format") AudioResponseFormat format, // 输出音频格式，支持mp3、wav等，默认mp3
            @JsonProperty("speed") float speed, // 语速倍率，范围0.5-2.0，默认1.0
            @JsonProperty("pitch") float pitch, // 音调倍率，范围0.5-2.0，默认1.0
            @JsonProperty("volume") float volume // 音量倍率，范围0.5-2.0，默认1.0
    ) {

        /**
         * 创建用于配置 {@code SpeechRequest} 的构建器。
         *
         * @return 用于逐项配置的新构建器
         */
        public static Builder builder() {
            return new Builder();
        }

        /**
         * Builder for the SpeechRequest.
         *
         * <p>逐项填写 {@code SpeechRequest} 的 {@code model}、{@code input}、{@code voice}、{@code responseFormat}、{@code speed} 等参数，调用 {@code build()} 后得到配置完成的实例。
         *
         * @author luffy
         * @since 2025-10-19
         */
        public static class Builder {

            /** 服务使用的模型名称或模型配置。 */
            private TtsModel model = TtsModel.EDGE_TTS;

            /** 本次处理的输入。 */
            private String input;

            /** 语音合成使用的音色。 */
            private String voice;

            /** 服务响应格式。 */
            private AudioResponseFormat responseFormat = AudioResponseFormat.MP3;

            /** 语音播放或合成速度，初始值为 {@code 1.0F}。 */
            private Float speed = 1.0F;

            /** 语音音高设置，初始值为 {@code 1.0F}。 */
            private Float pitch = 1.0F;

            /** 播放或合成的音量设置，初始值为 {@code 1.0F}。 */
            private Float volume = 1.0F;

            /**
             * 设置服务使用的模型名称或模型配置。
             *
             * @param model 服务使用的模型名称或模型配置
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder model(TtsModel model) {
                this.model = model;
                return this;
            }

            /**
             * 设置本次处理的输入。
             *
             * @param input 本次处理的输入
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder input(String input) {
                this.input = input;
                return this;
            }

            /**
             * 设置语音合成使用的音色。
             *
             * @param voice 语音合成使用的音色
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder voice(String voice) {
                this.voice = voice;
                return this;
            }

            /**
             * 设置或读取本次调用的响应格式。
             *
             * @param responseFormat 服务响应格式
             * @return 服务响应格式
             */
            public Builder responseFormat(AudioResponseFormat responseFormat) {
                this.responseFormat = responseFormat;
                return this;
            }

            /**
             * 设置语音播放或合成速度。
             *
             * @param speed 语音播放或合成速度
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder speed(Float speed) {
                this.speed = speed;
                return this;
            }

            /**
             * 设置语音合成的音高。
             *
             * @param pitch 语音音高设置
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder pitch(Float pitch) {
                this.pitch = pitch;
                return this;
            }

            /**
             * 设置语音的音量。
             *
             * @param volume 播放或合成的音量设置
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder volume(Float volume) {
                this.volume = volume;
                return this;
            }

            /**
             * 使用当前构建器中的参数创建 {@code SpeechRequest}。
             *
             * @return 按当前配置创建的实例
             */
            public SpeechRequest build() {
                Assert.notNull(this.model, "model must not be empty");
                Assert.hasText(this.input, "input must not be empty");

                return new SpeechRequest(this.model, this.input, this.voice, this.responseFormat, this.speed, this.pitch, this.volume);
            }

        }

        /**
         * The format to audio in. Supported formats are mp3, opus, aac, wav, pcm and
         * flac. Defaults to mp3.
         *
         * <p>将选择的音频格式传给合成接口。接收方应使用与格式匹配的文件扩展名或解码器。
         *
         * @author luffy
         * @since 2025-10-19
         */
        public enum AudioResponseFormat {

            // @formatter:off
            /** MP3 音频输出格式。 */
            @JsonProperty("mp3")
            MP3("mp3"),
            /** WAV 音频输出格式。 */
            @JsonProperty("wav")
            WAV("wav");
            // @formatter:on

            /**
             * 提交给接口的格式名称。
             */
            public final String value;

            /**
             * 使用传入的参数初始化 {@code AudioResponseFormat}。
             *
             * @param value 提交给接口的格式名称
             */
            AudioResponseFormat(String value) {
                this.value = value;
            }

            /**
             * 取得枚举项传给供应端的名称或编码。
             *
             * @return 提交给接口的格式名称
             */
            public String getValue() {
                return this.value;
            }

        }
    }
    /**
     * 承载合成音频及服务返回的元数据。
     *
     * <p>供调用方读取已经合成的音频、音频文件信息或服务返回的元数据。
     *
     * @param success   本次处理是否成功
     * @param message   提交给当前处理流程的消息
     * @param timestamp 响应中附带的时间标记
     * @param data      服务响应中的数据内容
     * @author hiwepy@gmail.com
     * @since 2025-10-19
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SpeechResponse (
            @JsonProperty("success") Boolean success,
            @JsonProperty("message") String message,
            @JsonProperty("timestamp") Long timestamp,
            @JsonProperty("data") AudioFile data) {

        /**
         * 描述语音合成服务生成的音频文件。
         *
         * <p>描述服务返回的音频产物位置及相关信息，调用方可据其标识或地址定位输出。
         *
         * @param requestId 上游或调用方分配的请求标识
         * @param audioUrl  语音文件的访问地址
         * @param fileSize  文件字节数
         * @author hiwepy@gmail.com
         * @since 2025-10-19
         */
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public record AudioFile(
                @JsonProperty("request_id") String requestId,
                @JsonProperty("audio_url") String audioUrl,
                @JsonProperty("file_size") Long fileSize) {
        }

        /**
         * 使用传入的参数初始化 {@code SpeechResponse}。
         *
         * @param success   本次处理是否成功
         * @param message   提交给当前处理流程的消息
         * @param timestamp 响应中附带的时间标记
         * @param data      服务响应中的数据内容
         */
        public SpeechResponse(Boolean success, String message, Long timestamp, AudioFile data) {
            this.success = success;
            this.message = message;
            this.timestamp = timestamp;
            this.data = data;
        }

        /**
         * 取得服务响应中的数据内容。
         *
         * @return 服务响应中的数据内容
         */
        public AudioFile getData() {
            return data;
        }
        
    }

    /**
     * Request to get the list of available models.
     *
     * @return Response entity containing the list of available models.
     */
    public ResponseEntity<SpeechModelResponse> fetchModels() {
        return this.restClient.get()
                .uri("/tools/models")
                .retrieve()
                .toEntity(SpeechModelResponse.class);
    }

    /**
     * Request to get the list of available models.
     *
     * @param model 服务使用的模型名称或模型配置
     * @return Response entity containing the list of available models.
     */
    public ResponseEntity<SpeechModelVoiceResponse> fetchModelVoices(String  model) {
        return this.restClient.get()
                .uri(String.format("/tools/voices/%s", model))
                .retrieve()
                .toEntity(SpeechModelVoiceResponse.class);
    }

    /**
     * 根据返回的 {@code audio_url} 下载音频字节。
     * <p>作为可覆写的保护方法，方便单元测试替换真实下载行为。
     *
     * @param audioUrl 语音文件的访问地址
     * @return 下载得到的音频字节
     */
    public byte[] fetchAudio(String audioUrl) {
        ResponseEntity<byte[]> response = this.restClient
                .get()
                .uri(audioUrl)
                .accept(MediaType.APPLICATION_OCTET_STREAM, MediaType.valueOf("audio/mpeg"), MediaType.valueOf("audio/mp3"))
                .retrieve()
                .toEntity(byte[].class);
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            return response.getBody();
        }
        throw new IllegalStateException("Download audio failed: " + response.getStatusCode());
    }

    /**
     * 调用合成并将音频写入指定文件。
     *
     * <p>若输出路径的父目录不存在，会自动创建；失败时抛出运行时异常。
     *
     * @param audioFile  TTS 请求参数
     * @param outputPath 目标文件路径（例如 output.mp3）
     * @return 实际写入的文件路径
     */
    public Path saveToFile(UnifiedTtsAudioApi.SpeechResponse.AudioFile audioFile, Path outputPath) {
        if (audioFile == null || audioFile.audioUrl() == null) {
            throw new IllegalStateException("UnifiedTTS response missing audio_url");
        }
        byte[] data = this.fetchAudio(audioFile.audioUrl());
        try {
            if (outputPath.getParent() != null) {
                Files.createDirectories(outputPath.getParent());
            }
            Files.write(outputPath, data);
            return outputPath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to write TTS output to file: " + outputPath, e);
        }
    }

    /**
     * 调用 UnifiedTTS 同步 TTS 接口，返回 JSON 响应。
     * Request to generates audio from the input text.
     *
     * @param request The request body.
     * @return Response entity containing the audio binary.
     * @throws IllegalStateException 当服务端返回非 2xx、无内容、或 {@code success=false} 时抛出
     */
    public ResponseEntity<UnifiedTtsAudioApi.SpeechResponse> createSpeech(SpeechRequest request) {
        ResponseEntity<UnifiedTtsAudioApi.SpeechResponse> response = this.restClient
                .post()
                .uri("/v1/common/tts-sync")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toEntity(UnifiedTtsAudioApi.SpeechResponse.class);

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            return response;
        }
        throw new IllegalStateException("UnifiedTTS synthesize failed: " + response.getStatusCode());
    }

    /**
     * Builder to construct {@link UnifiedTtsAudioApi} instance.
     *
     * <p>逐项填写 {@code UnifiedTtsAudioApi} 的 {@code baseUrl}、{@code apiKey}、{@code headers}、{@code restClientBuilder}、{@code webClientBuilder} 等参数，调用 {@code build()} 后得到配置完成的实例。
     *
     * @author luffy
     * @since 2025-10-19
     */
    public static class Builder {

        /**
         * 上游服务的基础 URL。
         */
        private String baseUrl = UnifiedTtsConnectionProperties.DEFAULT_BASE_URL;

        /**
         * 访问服务使用的 API 密钥。
         */
        private ApiKey apiKey;

        /**
         * 发送给上游或从上游读取的 HTTP 请求头或响应头。
         */
        private MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();

        /**
         * 构建同步 HTTP 客户端的构建器。
         */
        private RestClient.Builder restClientBuilder = RestClient.builder();

        /**
         * 构建响应式 HTTP 客户端的构建器。
         */
        private WebClient.Builder webClientBuilder = WebClient.builder();

        /**
         * 将失败的 HTTP 响应转换为异常的处理器。
         */
        private ResponseErrorHandler responseErrorHandler = RetryUtils.DEFAULT_RESPONSE_ERROR_HANDLER;

        /**
         * 设置上游服务的基础 URL。
         *
         * @param baseUrl 上游服务的基础 URL
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder baseUrl(String baseUrl) {
            Assert.hasText(baseUrl, "baseUrl cannot be null or empty");
            this.baseUrl = baseUrl;
            return this;
        }

        /**
         * 设置访问服务使用的 API 密钥。
         *
         * @param apiKey 访问服务使用的 API 密钥
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder apiKey(ApiKey apiKey) {
            Assert.notNull(apiKey, "apiKey cannot be null");
            this.apiKey = apiKey;
            return this;
        }

        /**
         * 设置访问服务使用的 API 密钥。
         *
         * @param simpleApiKey 访问上游服务使用的简单密钥
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder apiKey(String simpleApiKey) {
            Assert.notNull(simpleApiKey, "simpleApiKey cannot be null");
            this.apiKey = new SimpleApiKey(simpleApiKey);
            return this;
        }

        /**
         * 生成或设置访问上游服务使用的 HTTP 头。
         *
         * @param headers 发送给上游或从上游读取的 HTTP 请求头或响应头
         * @return 发送给上游或从上游读取的 HTTP 请求头或响应头
         */
        public Builder headers(MultiValueMap<String, String> headers) {
            Assert.notNull(headers, "headers cannot be null");
            this.headers = headers;
            return this;
        }

        /**
         * 构建或设置同步 HTTP 客户端的构建器。
         *
         * @param restClientBuilder 构建同步 HTTP 客户端的构建器
         * @return 构建同步 HTTP 客户端的构建器
         */
        public Builder restClientBuilder(RestClient.Builder restClientBuilder) {
            Assert.notNull(restClientBuilder, "restClientBuilder cannot be null");
            this.restClientBuilder = restClientBuilder;
            return this;
        }

        /**
         * 构建或设置异步 HTTP 客户端的构建器。
         *
         * @param webClientBuilder 构建响应式 HTTP 客户端的构建器
         * @return 构建响应式 HTTP 客户端的构建器
         */
        public Builder webClientBuilder(WebClient.Builder webClientBuilder) {
            Assert.notNull(webClientBuilder, "webClientBuilder cannot be null");
            this.webClientBuilder = webClientBuilder;
            return this;
        }

        /**
         * 提供处理失败 HTTP 响应的组件。
         *
         * @param responseErrorHandler 将失败的 HTTP 响应转换为异常的处理器
         * @return 将失败的 HTTP 响应转换为异常的处理器
         */
        public Builder responseErrorHandler(ResponseErrorHandler responseErrorHandler) {
            Assert.notNull(responseErrorHandler, "responseErrorHandler cannot be null");
            this.responseErrorHandler = responseErrorHandler;
            return this;
        }

        /**
         * 使用当前构建器中的参数创建 {@code UnifiedTtsAudioApi}。
         *
         * @return 按当前配置创建的实例
         */
        public UnifiedTtsAudioApi build() {
            Assert.notNull(this.apiKey, "apiKey must be set");
            return new UnifiedTtsAudioApi(this.baseUrl, this.apiKey, this.headers, this.restClientBuilder,
                    this.webClientBuilder, this.responseErrorHandler);
        }

    }
}
