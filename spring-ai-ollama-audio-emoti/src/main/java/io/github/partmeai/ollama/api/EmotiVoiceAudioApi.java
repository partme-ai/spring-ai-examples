package io.github.partmeai.ollama.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.ai.retry.RetryUtils;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.Assert;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Turn audio into text or text into audio. Based on
 * <a href="https://platform.openai.com/docs/api-reference/audio">OpenAI Audio</a>
 *
 * <p>在 HTTP 边界定义语音接口的路径和协议对象，供上层客户端或模型处理输入参数和服务响应。
 *
 * @author Christian Tzolov
 * @since 0.8.1
 */
public class EmotiVoiceAudioApi {

    /**
     * 发送同步 HTTP 请求的客户端。
     */
    private final RestClient restClient;

    /**
     * 发送异步或流式 HTTP 请求的客户端。
     */
    private final WebClient webClient;

    /**
     * Create an new audio api.
     *
     * @param openAiToken OpenAI apiKey.
     */
    public EmotiVoiceAudioApi(String openAiToken) {
        this(ApiUtils.DEFAULT_BASE_URL, openAiToken, RestClient.builder(), WebClient.builder(),
                RetryUtils.DEFAULT_RESPONSE_ERROR_HANDLER);
    }

    /**
     * Create an new chat completion api.
     *
     * @param baseUrl              api base URL.
     * @param openAiToken          OpenAI apiKey.
     * @param restClientBuilder    RestClient builder.
     * @param responseErrorHandler Response error handler.
     */
    public EmotiVoiceAudioApi(String baseUrl, String openAiToken, RestClient.Builder restClientBuilder,
                              ResponseErrorHandler responseErrorHandler) {

        this.restClient = restClientBuilder.baseUrl(baseUrl).defaultHeaders(headers -> {
            headers.setBearerAuth(openAiToken);
        }).defaultStatusHandler(responseErrorHandler).build();

        this.webClient = WebClient.builder().baseUrl(baseUrl).defaultHeaders(headers -> {
            headers.setBearerAuth(openAiToken);
        }).defaultHeaders(ApiUtils.getJsonContentHeaders(openAiToken)).build();
    }

    /**
     * Create an new chat completion api.
     *
     * @param baseUrl              api base URL.
     * @param openAiToken          OpenAI apiKey.
     * @param restClientBuilder    RestClient builder.
     * @param webClientBuilder     WebClient builder.
     * @param responseErrorHandler Response error handler.
     */
    public EmotiVoiceAudioApi(String baseUrl, String openAiToken, RestClient.Builder restClientBuilder,
                              WebClient.Builder webClientBuilder, ResponseErrorHandler responseErrorHandler) {

        this.restClient = restClientBuilder.baseUrl(baseUrl).defaultHeaders(headers -> {
            headers.setBearerAuth(openAiToken);
        }).defaultStatusHandler(responseErrorHandler).build();

        this.webClient = webClientBuilder.baseUrl(baseUrl).defaultHeaders(headers -> {
            headers.setBearerAuth(openAiToken);
        }).defaultHeaders(ApiUtils.getJsonContentHeaders(openAiToken)).build();
    }

    /**
     * Request to generates audio from the input text.
     *
     * @param requestBody The request body.
     * @return Response entity containing the audio binary.
     */
    public ResponseEntity<byte[]> createSpeech(SpeechRequest requestBody) {
        return this.restClient.post().uri("/v1/audio/speech").body(requestBody).retrieve().toEntity(byte[].class);
    }

    /**
     * Streams audio generated from the input text.
     * <p>
     * This method sends a POST request to the OpenAI API to generate audio from the
     * provided text. The audio is streamed back as a Flux of ResponseEntity objects, each
     * containing a byte array of the audio data.
     *
     * @param requestBody The request body containing the details for the audio
     *                    generation, such as the input text, model, voice, and response format.
     * @return A Flux of ResponseEntity objects, each containing a byte array of the audio
     * data.
     */
    public Flux<ResponseEntity<byte[]>> stream(SpeechRequest requestBody) {

        return webClient.post()
                .uri("/v1/audio/speech")
                .body(Mono.just(requestBody), SpeechRequest.class)
                .accept(MediaType.APPLICATION_OCTET_STREAM)
                .exchangeToFlux(clientResponse -> {
                    HttpHeaders headers = clientResponse.headers().asHttpHeaders();
                    return clientResponse.bodyToFlux(byte[].class)
                            .map(bytes -> ResponseEntity.ok().headers(headers).body(bytes));
                });
    }

    /**
     * Transcribes audio into the input language.
     *
     * @param requestBody The request body.
     * @return Response entity containing the transcribed text in either json or text
     * format.
     */
    public ResponseEntity<?> createTranscription(TranscriptionRequest requestBody) {
        return createTranscription(requestBody, requestBody.responseFormat().getResponseType());
    }

    /**
     * Transcribes audio into the input language. The response type is specified by the
     * responseType parameter.
     *
     * @param <T>          The response type.
     * @param requestBody  The request body.
     * @param responseType The response type class.
     * @return Response entity containing the transcribed text in the responseType format.
     */
    public <T> ResponseEntity<T> createTranscription(TranscriptionRequest requestBody, Class<T> responseType) {

        MultiValueMap<String, Object> multipartBody = new LinkedMultiValueMap<>();
        multipartBody.add("file", new ByteArrayResource(requestBody.file()) {
            /**
             * 取得文件名称。
             *
             * @return 文件名称
             */
            @Override
            public String getFilename() {
                return "audio.webm";
            }
        });
        multipartBody.add("model", requestBody.model());
        multipartBody.add("language", requestBody.language());
        multipartBody.add("prompt", requestBody.prompt());
        multipartBody.add("response_format", requestBody.responseFormat().getValue());
        multipartBody.add("temperature", requestBody.temperature());
        if (requestBody.granularityType() != null) {
            Assert.isTrue(requestBody.responseFormat() == TranscriptResponseFormat.VERBOSE_JSON,
                    "response_format must be set to verbose_json to use timestamp granularities.");
            multipartBody.add("timestamp_granularities[]", requestBody.granularityType().getValue());
        }

        return this.restClient.post()
                .uri("/v1/audio/transcriptions")
                .body(multipartBody)
                .retrieve()
                .toEntity(responseType);
    }

    /**
     * Translates audio into English.
     *
     * @param requestBody The request body.
     * @return Response entity containing the transcribed text in either json or text
     * format.
     */
    public ResponseEntity<?> createTranslation(TranslationRequest requestBody) {
        return createTranslation(requestBody, requestBody.responseFormat().getResponseType());
    }

    /**
     * Translates audio into English. The response type is specified by the responseType
     * parameter.
     *
     * @param <T>          The response type.
     * @param requestBody  The request body.
     * @param responseType The response type class.
     * @return Response entity containing the transcribed text in the responseType format.
     */
    public <T> ResponseEntity<T> createTranslation(TranslationRequest requestBody, Class<T> responseType) {

        MultiValueMap<String, Object> multipartBody = new LinkedMultiValueMap<>();
        multipartBody.add("file", new ByteArrayResource(requestBody.file()) {
            /**
             * 取得文件名称。
             *
             * @return 文件名称
             */
            @Override
            public String getFilename() {
                return "audio.webm";
            }
        });
        multipartBody.add("model", requestBody.model());
        multipartBody.add("prompt", requestBody.prompt());
        multipartBody.add("response_format", requestBody.responseFormat().getValue());
        multipartBody.add("temperature", requestBody.temperature());

        return this.restClient.post()
                .uri("/v1/audio/translations")
                .body(multipartBody)
                .retrieve()
                .toEntity(responseType);
    }

    /**
     * TTS is an AI model that converts text to natural sounding spoken text. We offer two
     * different model variates, tts-1 is optimized for real time text to speech use cases
     * and tts-1-hd is optimized for quality. These models can be used with the Speech
     * endpoint in the Audio API. Reference:
     * <a href="https://platform.openai.com/docs/models/tts">TTS</a>
     *
     * <p>保存音频合成请求使用的模型标识，供配置请求或选择服务端模型。
     *
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-30
     */
    public enum TtsModel {

        // @formatter:off
        /**
         * The latest text to speech model, optimized for speed.
         */
        @JsonProperty("tts-1") TTS_1("tts-1"),
        /**
         * The latest text to speech model, optimized for quality.
         */
        @JsonProperty("tts-1-hd") TTS_1_HD("tts-1-hd");
        // @formatter:on

        /**
         * 提交给语音接口的音色编码。
         */
        public final String value;

        /**
         * 使用传入的参数初始化 {@code TtsModel}。
         *
         * @param value 提交给语音接口的音色编码
         */
        TtsModel(String value) {
            this.value = value;
        }

        /**
         * 取得枚举项传给供应端的名称或编码。
         *
         * @return 提交给语音接口的音色编码
         */
        public String getValue() {
            return this.value;
        }

    }

    /**
     * <a href="https://platform.openai.com/docs/models/whisper">Whisper</a> is a
     * general-purpose speech recognition model. It is trained on a large dataset of
     * diverse audio and is also a multi-task model that can perform multilingual speech
     * recognition as well as speech translation and language identification. The Whisper
     * v2-large model is currently available through our API with the whisper-1 model
     * name.
     *
     * <p>保存语音识别请求所接受的 Whisper 模型标识，供构造转录参数时使用。
     *
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-30
     */
    public enum WhisperModel {

        // @formatter:off
        /** 语音合成可选音色 {@code whisper-1}。 */
        @JsonProperty("whisper-1") WHISPER_1("whisper-1");
        // @formatter:on

        /**
         * 提交给语音接口的音色编码。
         */
        public final String value;

        /**
         * 使用传入的参数初始化 {@code WhisperModel}。
         *
         * @param value 提交给语音接口的音色编码
         */
        WhisperModel(String value) {
            this.value = value;
        }

        /**
         * 取得枚举项传给供应端的名称或编码。
         *
         * @return 提交给语音接口的音色编码
         */
        public String getValue() {
            return value;
        }

    }

    /**
     * The format of the transcript and translation outputs, in one of these options:
     * json, text, srt, verbose_json, or vtt. Defaults to json.
     *
     * <p>决定转录或翻译响应的表现形式。该取值影响调用方应按纯文本、结构化数据还是字幕来读取响应。
     *
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-30
     */
    public enum TranscriptResponseFormat {

        // @formatter:off
        /** 语音合成可选音色 {@code json}。 */
        @JsonProperty("json") JSON("json", StructuredResponse.class),
        /** 语音合成可选音色 {@code text}。 */
        @JsonProperty("text") TEXT("text", String.class),
        /** 语音合成可选音色 {@code srt}。 */
        @JsonProperty("srt") SRT("srt", String.class),
        /** 语音合成可选音色 {@code verbose_json}。 */
        @JsonProperty("verbose_json") VERBOSE_JSON("verbose_json", StructuredResponse.class),
        /** 语音合成可选音色 {@code vtt}。 */
        @JsonProperty("vtt") VTT("vtt", String.class);
        // @formatter:on

        /**
         * 提交给语音接口的音色编码。
         */
        public final String value;

        /**
         * 用于反序列化或表达输出的响应类型。
         */
        public final Class<?> responseType;

        /**
         * 使用传入的参数初始化 {@code TranscriptResponseFormat}。
         *
         * @param value        提交给语音接口的音色编码
         * @param responseType 用于反序列化或表达输出的响应类型
         */
        TranscriptResponseFormat(String value, Class<?> responseType) {
            this.value = value;
            this.responseType = responseType;
        }

        /**
         * 检查文件名或类型是否表示 JSON。
         *
         * @return 符合检查条件时为 {@code true}
         */
        public boolean isJsonType() {
            return this == JSON || this == VERBOSE_JSON;
        }

        /**
         * 取得枚举项传给供应端的名称或编码。
         *
         * @return 提交给语音接口的音色编码
         */
        public String getValue() {
            return this.value;
        }

        /**
         * 取得用于反序列化或表达输出的响应类型。
         *
         * @return 用于反序列化或表达输出的响应类型
         */
        public Class<?> getResponseType() {
            return this.responseType;
        }

    }

    /**
     * Request to generates audio from the input text. Reference:
     * <a href="https://platform.openai.com/docs/api-reference/audio/createSpeech">Create
     * Speech</a>
     *
     * <p>在语音合成请求中携带文本、音色、格式及后端支持的其他合成选项。
     *
     * @param model          The model to use for generating the audio. One of the available TTS
     *                       models: tts-1 or tts-1-hd.
     * @param input          The input text to synthesize. Must be at most 4096 tokens long.
     * @param voice          The voice to use for synthesis. One of the available voices for the
     *                       chosen model: 'alloy', 'echo', 'fable', 'onyx', 'nova', and 'shimmer'.
     * @param responseFormat The format to audio in. Supported formats are mp3, opus, aac,
     *                       and flac. Defaults to mp3.
     * @param speed          The speed of the voice synthesis. The acceptable range is from 0.0
     *                       (slowest) to 1.0 (fastest).
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-30
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SpeechRequest(
            // @formatter:off
            @JsonProperty("model") String model,
            @JsonProperty("input") String input,
            @JsonProperty("voice") Voice voice,
            @JsonProperty("response_format") AudioResponseFormat responseFormat,
            @JsonProperty("speed") Float speed) {
        // @formatter:on

        /**
         * 创建用于配置 {@code SpeechRequest} 的构建器。
         *
         * @return 用于逐项配置的新构建器
         */
        public static Builder builder() {
            return new Builder();
        }

        /**
         * The voice to use for synthesis.
         *
         * <p>保存音色的 API 编码，供合成请求选择相应的朗读声音。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-30
         */
        public enum Voice {

            // @formatter:off
            /** 语音合成可选音色 {@code alloy}。 */
            @JsonProperty("alloy") ALLOY("alloy"),
            /** 语音合成可选音色 {@code echo}。 */
            @JsonProperty("echo") ECHO("echo"),
            /** 语音合成可选音色 {@code fable}。 */
            @JsonProperty("fable") FABLE("fable"),
            /** 语音合成可选音色 {@code onyx}。 */
            @JsonProperty("onyx") ONYX("onyx"),
            /** 语音合成可选音色 {@code nova}。 */
            @JsonProperty("nova") NOVA("nova"),
            /** 语音合成可选音色 {@code shimmer}。 */
            @JsonProperty("shimmer") SHIMMER("shimmer");
            // @formatter:on

            /**
             * 提交给语音接口的音色编码。
             */
            public final String value;

            /**
             * 使用传入的参数初始化 {@code Voice}。
             *
             * @param value 提交给语音接口的音色编码
             */
            private Voice(String value) {
                this.value = value;
            }

            /**
             * 取得枚举项传给供应端的名称或编码。
             *
             * @return 提交给语音接口的音色编码
             */
            public String getValue() {
                return this.value;
            }

        }

        /**
         * The format to audio in. Supported formats are mp3, opus, aac, and flac.
         * Defaults to mp3.
         *
         * <p>将选择的音频格式传给合成接口。接收方应使用与格式匹配的文件扩展名或解码器。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-30
         */
        public enum AudioResponseFormat {

            // @formatter:off
            /** 语音合成可选音色 {@code mp3}。 */
            @JsonProperty("mp3") MP3("mp3"),
            /** 语音合成可选音色 {@code opus}。 */
            @JsonProperty("opus") OPUS("opus"),
            /** 语音合成可选音色 {@code aac}。 */
            @JsonProperty("aac") AAC("aac"),
            /** 语音合成可选音色 {@code flac}。 */
            @JsonProperty("flac") FLAC("flac");
            // @formatter:on

            /**
             * 提交给语音接口的音色编码。
             */
            public final String value;

            /**
             * 使用传入的参数初始化 {@code AudioResponseFormat}。
             *
             * @param value 提交给语音接口的音色编码
             */
            AudioResponseFormat(String value) {
                this.value = value;
            }

            /**
             * 取得枚举项传给供应端的名称或编码。
             *
             * @return 提交给语音接口的音色编码
             */
            public String getValue() {
                return this.value;
            }

        }

        /**
         * Builder for the SpeechRequest.
         *
         * <p>逐项填写 {@code SpeechRequest} 的 {@code model}、{@code input}、{@code voice}、{@code responseFormat}、{@code speed} 等参数，调用 {@code build()} 后得到配置完成的实例。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-30
         */
        public static class Builder {

            /**
             * 服务使用的模型名称或模型配置。
             */
            private String model = TtsModel.TTS_1.getValue();

            /**
             * 本次处理的输入。
             */
            private String input;

            /**
             * 语音合成使用的音色。
             */
            private Voice voice;

            /**
             * 服务响应格式。
             */
            private AudioResponseFormat responseFormat = AudioResponseFormat.MP3;

            /**
             * 语音播放或合成速度。
             */
            private Float speed;

            /**
             * 指定服务使用的模型名称或模型配置。
             *
             * @param model 服务使用的模型名称或模型配置
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withModel(String model) {
                this.model = model;
                return this;
            }

            /**
             * 取得服务使用的模型名称或模型配置。
             *
             * @param model 服务使用的模型名称或模型配置
             * @return 服务使用的模型名称或模型配置
             */
            public Builder model(String model) {
                return withModel(model);
            }

            /**
             * 指定本次处理的输入。
             *
             * @param input 本次处理的输入
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withInput(String input) {
                this.input = input;
                return this;
            }

            /**
             * 指定语音合成使用的音色。
             *
             * @param voice 语音合成使用的音色
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withVoice(Voice voice) {
                this.voice = voice;
                return this;
            }

            /**
             * 指定服务响应格式。
             *
             * @param responseFormat 服务响应格式
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withResponseFormat(AudioResponseFormat responseFormat) {
                this.responseFormat = responseFormat;
                return this;
            }

            /**
             * 指定语音播放或合成速度。
             *
             * @param speed 语音播放或合成速度
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withSpeed(Float speed) {
                this.speed = speed;
                return this;
            }

            /**
             * 使用当前构建器中的参数创建 {@code SpeechRequest}。
             *
             * @return 按当前配置创建的实例
             */
            public SpeechRequest build() {
                Assert.hasText(model, "model must not be empty");
                Assert.hasText(input, "input must not be empty");

                return new SpeechRequest(this.model, this.input, this.voice, this.responseFormat, this.speed);
            }

        }
    }

    /**
     * Request to transcribe an audio file to text. Reference: <a href=
     * "https://platform.openai.com/docs/api-reference/audio/createTranscription">Create
     * Transcription</a>
     *
     * <p>描述待识别的音频与转录选项，调用方根据需要选择输出格式和时间粒度。
     *
     * @param file            The audio file to transcribe. Must be a valid audio file type.
     * @param model           ID of the model to use. Only whisper-1 is currently available.
     * @param language        The language of the input audio. Supplying the input language in
     *                        ISO-639-1 format will improve accuracy and latency.
     * @param prompt          An optional text to guide the model's style or continue a previous
     *                        audio segment. The prompt should match the audio language.
     * @param responseFormat  The format of the transcript output, in one of these options:
     *                        json, text, srt, verbose_json, or vtt. Defaults to json.
     * @param temperature     The sampling temperature, between 0 and 1. Higher values like
     *                        0.8 will make the output more random, while lower values like 0.2 will make it more
     *                        focused and deterministic. If set to 0, the model will use log probability to
     *                        automatically increase the temperature until certain thresholds are hit.
     * @param granularityType The timestamp granularities to populate for this
     *                        transcription. response_format must be set verbose_json to use timestamp
     *                        granularities. Either or both of these options are supported: word, or segment.
     *                        Note: There is no additional latency for segment timestamps, but generating word
     *                        timestamps incurs additional latency.
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-30
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record TranscriptionRequest(
            // @formatter:off
            @JsonProperty("file") byte[] file,
            @JsonProperty("model") String model,
            @JsonProperty("language") String language,
            @JsonProperty("prompt") String prompt,
            @JsonProperty("response_format") TranscriptResponseFormat responseFormat,
            @JsonProperty("temperature") Float temperature,
            @JsonProperty("timestamp_granularities") GranularityType granularityType) {
        // @formatter:on

        /**
         * 创建用于配置 {@code TranscriptionRequest} 的构建器。
         *
         * @return 用于逐项配置的新构建器
         */
        public static Builder builder() {
            return new Builder();
        }

        /**
         * 定义语音转录可请求的时间戳粒度。
         *
         * <p>用协议规定的词级或分段级取值请求时间戳。是否返回这些字段还取决于所选响应格式。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-30
         */
        public enum GranularityType {

            // @formatter:off
            /** 按词返回转录时间戳。 */
            @JsonProperty("word") WORD("word"),
            /** 按片段返回转录时间戳。 */
            @JsonProperty("segment") SEGMENT("segment");
            // @formatter:on

            /**
             * 提交给语音接口的音色编码。
             */
            public final String value;

            /**
             * 使用传入的参数初始化 {@code GranularityType}。
             *
             * @param value 提交给语音接口的音色编码
             */
            GranularityType(String value) {
                this.value = value;
            }

            /**
             * 取得枚举项传给供应端的名称或编码。
             *
             * @return 提交给语音接口的音色编码
             */
            public String getValue() {
                return this.value;
            }

        }

        /**
         * 逐项设置 {@code TranscriptionRequest} 的参数并创建实例。
         *
         * <p>逐项填写 {@code TranscriptionRequest} 的 {@code file}、{@code model}、{@code language}、{@code prompt}、{@code responseFormat} 等参数，调用 {@code build()} 后得到配置完成的实例。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-30
         */
        public static class Builder {

            /**
             * 本次请求或处理的文件。
             */
            private byte[] file;

            /**
             * 服务使用的模型名称或模型配置。
             */
            private String model = WhisperModel.WHISPER_1.getValue();

            /**
             * 输入内容或语音识别所用的语言。
             */
            private String language;

            /**
             * 用于指导模型处理本次输入的提示。
             */
            private String prompt;

            /**
             * 服务响应格式。
             */
            private TranscriptResponseFormat responseFormat = TranscriptResponseFormat.JSON;

            /**
             * 控制输出随机性的采样温度。
             */
            private Float temperature;

            /**
             * 转录输出的时间戳粒度。
             */
            private GranularityType granularityType;

            /**
             * 指定本次请求或处理的文件。
             *
             * @param file 本次请求或处理的文件
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withFile(byte[] file) {
                this.file = file;
                return this;
            }

            /**
             * 指定服务使用的模型名称或模型配置。
             *
             * @param model 服务使用的模型名称或模型配置
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withModel(String model) {
                this.model = model;
                return this;
            }

            /**
             * 指定输入内容或语音识别所用的语言。
             *
             * @param language 输入内容或语音识别所用的语言
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withLanguage(String language) {
                this.language = language;
                return this;
            }

            /**
             * 指定用于指导模型处理本次输入的提示。
             *
             * @param prompt 用于指导模型处理本次输入的提示
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withPrompt(String prompt) {
                this.prompt = prompt;
                return this;
            }

            /**
             * 指定服务响应格式。
             *
             * @param response_format 服务响应格式
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withResponseFormat(TranscriptResponseFormat response_format) {
                this.responseFormat = response_format;
                return this;
            }

            /**
             * 指定控制输出随机性的采样温度。
             *
             * @param temperature 控制输出随机性的采样温度
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withTemperature(Float temperature) {
                this.temperature = temperature;
                return this;
            }

            /**
             * 指定转录输出的时间戳粒度。
             *
             * @param granularityType 转录输出的时间戳粒度
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withGranularityType(GranularityType granularityType) {
                this.granularityType = granularityType;
                return this;
            }

            /**
             * 使用当前构建器中的参数创建 {@code TranscriptionRequest}。
             *
             * @return 按当前配置创建的实例
             */
            public TranscriptionRequest build() {
                Assert.notNull(this.file, "file must not be null");
                Assert.hasText(this.model, "model must not be empty");
                Assert.notNull(this.responseFormat, "response_format must not be null");

                return new TranscriptionRequest(this.file, this.model, this.language, this.prompt, this.responseFormat,
                        this.temperature, this.granularityType);
            }

        }
    }

    /**
     * Request to translate an audio file to English.
     *
     * <p>封装翻译接口需要的音频与输出选项，交由上游语音服务生成译文。
     *
     * @param file           The audio file object (not file name) to translate, in one of these
     *                       formats: flac, mp3, mp4, mpeg, mpga, m4a, ogg, wav, or webm.
     * @param model          ID of the model to use. Only whisper-1 is currently available.
     * @param prompt         An optional text to guide the model's style or continue a previous
     *                       audio segment. The prompt should be in English.
     * @param responseFormat The format of the transcript output, in one of these options:
     *                       json, text, srt, verbose_json, or vtt.
     * @param temperature    The sampling temperature, between 0 and 1. Higher values like
     *                       0.8 will make the output more random, while lower values like 0.2 will make it more
     *                       focused and deterministic. If set to 0, the model will use log probability to
     *                       automatically increase the temperature until certain thresholds are hit.
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-30
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record TranslationRequest(
            // @formatter:off
            @JsonProperty("file") byte[] file,
            @JsonProperty("model") String model,
            @JsonProperty("prompt") String prompt,
            @JsonProperty("response_format") TranscriptResponseFormat responseFormat,
            @JsonProperty("temperature") Float temperature) {
        // @formatter:on

        /**
         * 创建用于配置 {@code TranslationRequest} 的构建器。
         *
         * @return 用于逐项配置的新构建器
         */
        public static Builder builder() {
            return new Builder();
        }

        /**
         * 逐项设置 {@code TranslationRequest} 的参数并创建实例。
         *
         * <p>逐项填写 {@code TranslationRequest} 的 {@code file}、{@code model}、{@code prompt}、{@code responseFormat}、{@code temperature} 等参数，调用 {@code build()} 后得到配置完成的实例。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-30
         */
        public static class Builder {

            /**
             * 本次请求或处理的文件。
             */
            private byte[] file;

            /**
             * 服务使用的模型名称或模型配置。
             */
            private String model = WhisperModel.WHISPER_1.getValue();

            /**
             * 用于指导模型处理本次输入的提示。
             */
            private String prompt;

            /**
             * 服务响应格式。
             */
            private TranscriptResponseFormat responseFormat = TranscriptResponseFormat.JSON;

            /**
             * 控制输出随机性的采样温度。
             */
            private Float temperature;

            /**
             * 指定本次请求或处理的文件。
             *
             * @param file 本次请求或处理的文件
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withFile(byte[] file) {
                this.file = file;
                return this;
            }

            /**
             * 指定服务使用的模型名称或模型配置。
             *
             * @param model 服务使用的模型名称或模型配置
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withModel(String model) {
                this.model = model;
                return this;
            }

            /**
             * 指定用于指导模型处理本次输入的提示。
             *
             * @param prompt 用于指导模型处理本次输入的提示
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withPrompt(String prompt) {
                this.prompt = prompt;
                return this;
            }

            /**
             * 指定服务响应格式。
             *
             * @param responseFormat 服务响应格式
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withResponseFormat(TranscriptResponseFormat responseFormat) {
                this.responseFormat = responseFormat;
                return this;
            }

            /**
             * 指定控制输出随机性的采样温度。
             *
             * @param temperature 控制输出随机性的采样温度
             * @return 当前配置对象，便于继续设置其他选项
             */
            public Builder withTemperature(Float temperature) {
                this.temperature = temperature;
                return this;
            }

            /**
             * 使用当前构建器中的参数创建 {@code TranslationRequest}。
             *
             * @return 按当前配置创建的实例
             */
            public TranslationRequest build() {
                Assert.notNull(file, "file must not be null");
                Assert.hasText(model, "model must not be empty");
                Assert.notNull(responseFormat, "response_format must not be null");

                return new TranslationRequest(this.file, this.model, this.prompt, this.responseFormat,
                        this.temperature);
            }

        }
    }

    /**
     * The <a href=
     * "https://platform.openai.com/docs/api-reference/audio/verbose-json-object">Transcription
     * Object </a> represents a verbose json transcription response returned by model,
     * based on the provided input.
     *
     * <p>将转录正文与词或片段级时间信息组织在一起，便于调用方对照音频位置处理结果。
     *
     * @param language The language of the transcribed text.
     * @param duration The duration of the audio in seconds.
     * @param text     The transcribed text.
     * @param words    The extracted words and their timestamps.
     * @param segments The segments of the transcribed text and their corresponding
     *                 details.
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-30
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record StructuredResponse(
            // @formatter:off
            @JsonProperty("language") String language,
            @JsonProperty("duration") Float duration,
            @JsonProperty("text") String text,
            @JsonProperty("words") List<Word> words,
            @JsonProperty("segments") List<Segment> segments) {
        // @formatter:on

        /**
         * Extracted word and it corresponding timestamps.
         *
         * <p>表示文本中一个带时间范围的词，可用于字幕对齐或逐词定位。
         *
         * @param word  The text content of the word.
         * @param start The start time of the word in seconds.
         * @param end   The end time of the word in seconds.
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-30
         */
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public record Word(
                // @formatter:off
                @JsonProperty("word") String word,
                @JsonProperty("start") Float start,
                @JsonProperty("end") Float end) {
            // @formatter:on
        }

        /**
         * Segment of the transcribed text and its corresponding details.
         *
         * <p>表示一段有起止位置的转录结果，可以按时间顺序恢复分段文本。
         *
         * @param id               Unique identifier of the segment.
         * @param seek             Seek offset of the segment.
         * @param start            Start time of the segment in seconds.
         * @param end              End time of the segment in seconds.
         * @param text             The text content of the segment.
         * @param tokens           Array of token IDs for the text content.
         * @param temperature      Temperature parameter used for generating the segment.
         * @param avgLogprob       Average logprob of the segment. If the value is lower than
         *                         -1, consider the logprobs failed.
         * @param compressionRatio Compression ratio of the segment. If the value is
         *                         greater than 2.4, consider the compression failed.
         * @param noSpeechProb     Probability of no speech in the segment. If the value is
         *                         higher than 1.0 and the avg_logprob is below -1, consider this segment silent.
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-30
         */
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public record Segment(
                // @formatter:off
                @JsonProperty("id") Integer id,
                @JsonProperty("seek") Integer seek,
                @JsonProperty("start") Float start,
                @JsonProperty("end") Float end,
                @JsonProperty("text") String text,
                @JsonProperty("tokens") List<Integer> tokens,
                @JsonProperty("temperature") Float temperature,
                @JsonProperty("avg_logprob") Float avgLogprob,
                @JsonProperty("compression_ratio") Float compressionRatio,
                @JsonProperty("no_speech_prob") Float noSpeechProb) {
            // @formatter:on
        }
    }

}