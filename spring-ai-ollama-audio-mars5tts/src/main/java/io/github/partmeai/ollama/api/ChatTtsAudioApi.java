package io.github.partmeai.ollama.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.ai.retry.RetryUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.util.Assert;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 封装语音接口的 HTTP 调用及其请求响应对象。
 *
 * <p>在 HTTP 边界定义语音接口的路径和协议对象，供上层客户端或模型处理输入参数和服务响应。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-28
 */
public class ChatTtsAudioApi {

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
     */
    public ChatTtsAudioApi() {
        this(ApiUtils.DEFAULT_BASE_URL, RestClient.builder(), WebClient.builder(),
                RetryUtils.DEFAULT_RESPONSE_ERROR_HANDLER);
    }

    /**
     * Create an new chat completion api.
     *
     * @param baseUrl              api base URL.
     * @param restClientBuilder    RestClient builder.
     * @param responseErrorHandler Response error handler.
     */
    public ChatTtsAudioApi(String baseUrl,
                           RestClient.Builder restClientBuilder,
                           ResponseErrorHandler responseErrorHandler) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).messageConverters((x) -> {
            x.add(new FormHttpMessageConverter());
        }).defaultStatusHandler(responseErrorHandler).build();
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
    }

    /**
     * Create an new chat completion api.
     *
     * @param baseUrl              api base URL.
     * @param restClientBuilder    RestClient builder.
     * @param webClientBuilder     WebClient builder.
     * @param responseErrorHandler Response error handler.
     */
    public ChatTtsAudioApi(String baseUrl,
                           RestClient.Builder restClientBuilder,
                           WebClient.Builder webClientBuilder,
                           ResponseErrorHandler responseErrorHandler) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).messageConverters((x) -> {
            x.add(new FormHttpMessageConverter());
        }).defaultStatusHandler(responseErrorHandler).build();
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }

    /**
     * Request to generates audio from the input text.
     *
     * <p>在语音合成请求中携带文本、音色、格式及后端支持的其他合成选项。
     *
     * @param text            The input text to convert to speech.
     * @param prompt          用于指导模型处理本次输入的提示
     * @param voice           语音合成使用的音色
     * @param speed           语音播放或合成速度
     * @param temperature     控制输出随机性的采样温度
     * @param topP            核采样所使用的概率阈值
     * @param topK            候选数量上限
     * @param maxRefineTokens 文本细化阶段所允许的最大 token 数
     * @param maxInferTokens  推理所允许的最大 token 数
     * @param textSeed        用于控制文本处理结果的随机种子
     * @param skipRefine      是否跳过文本细化阶段
     * @param stream          是否要求上游以流式响应返回
     * @param customVoice     自定义音色参数
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-28
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SpeechRequest(
            @JsonProperty("text") String text,
            @JsonProperty("prompt") String prompt,
            @JsonProperty("voice") String voice,
            @JsonProperty("speed") Integer speed,
            @JsonProperty("temperature") Float temperature,
            @JsonProperty("top_p") Float topP,
            @JsonProperty("top_k") Integer topK,
            @JsonProperty("refine_max_new_token") Integer maxRefineTokens,
            @JsonProperty("infer_max_new_token") Integer maxInferTokens,
            @JsonProperty("text_seed") Float textSeed,
            @JsonProperty("skip_refine") Integer skipRefine,
            @JsonProperty("is_stream") Integer stream,
            @JsonProperty("custom_voice") Integer customVoice) {

        /**
         * 使用传入的参数初始化 {@code SpeechRequest}。
         *
         * @param text 待处理的文本内容
         */
        public SpeechRequest(String text) {
            this(text, null, null, null, null, null, null, null, null, null, null, null, null);
        }

        /**
         * The voice to use for synthesis.
         *
         * <p>保存音色的 API 编码，供合成请求选择相应的朗读声音。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-28
         */
        public enum Voice {

            /**
             * 语音合成可选音色 {@code 11.csv}。
             */
            VOICE_11("11.csv"),
            /**
             * 语音合成可选音色 {@code 1111.csv}。
             */
            VOICE_1111("1111.csv"),
            /**
             * 语音合成可选音色 {@code 12.csv}。
             */
            VOICE_12("12.csv"),
            /**
             * 语音合成可选音色 {@code 1234.csv}。
             */
            VOICE_1234("1234.csv"),
            /**
             * 语音合成可选音色 {@code 13.csv}。
             */
            VOICE_13("13.csv"),
            /**
             * 语音合成可选音色 {@code 14.csv}。
             */
            VOICE_14("14.csv"),
            /**
             * 语音合成可选音色 {@code 16.csv}。
             */
            VOICE_16("16.csv"),
            /**
             * 语音合成可选音色 {@code 2222.csv}。
             */
            VOICE_2222("2222.csv"),
            /**
             * 语音合成可选音色 {@code 2279.csv}。
             */
            VOICE_2279("2279.csv"),
            /**
             * 语音合成可选音色 {@code 3333.csv}。
             */
            VOICE_3333("3333.csv"),
            /**
             * 语音合成可选音色 {@code 4099.csv}。
             */
            VOICE_4099("4099.csv"),
            /**
             * 语音合成可选音色 {@code 5.csv}。
             */
            VOICE_5("5.csv"),
            /**
             * 语音合成可选音色 {@code 5099.csv}。
             */
            VOICE_5099("5099.csv"),
            /**
             * 语音合成可选音色 {@code 5555.csv}。
             */
            VOICE_5555("5555.csv"),
            /**
             * 语音合成可选音色 {@code 6653.csv}。
             */
            VOICE_6653("6653.csv"),
            /**
             * 语音合成可选音色 {@code 6666.csv}。
             */
            VOICE_6666("6666.csv"),
            /**
             * 语音合成可选音色 {@code 7777.csv}。
             */
            VOICE_7777("7777.csv"),
            /**
             * 语音合成可选音色 {@code 7869.csv}。
             */
            VOICE_7869("7869.csv"),
            /**
             * 语音合成可选音色 {@code 8888.csv}。
             */
            VOICE_8888("8888.csv"),
            /**
             * 语音合成可选音色 {@code 9999.csv}。
             */
            VOICE_9999("9999.csv"),
            /**
             * 语音合成可选音色 {@code seed_1518_restored_emb.pt}。
             */
            VOICE_SEED_1518_RESTORED_EMB("seed_1518_restored_emb.pt"),
            /**
             * 语音合成可选音色 {@code seed_1983_restored_emb.pt}。
             */
            VOICE_SEED_1983_RESTORED_EMB("seed_1983_restored_emb.pt"),
            ;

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

    }

    /**
     * 承载合成音频及服务返回的元数据。
     *
     * <p>供调用方读取已经合成的音频、音频文件信息或服务返回的元数据。
     *
     * @param code       响应或业务错误码
     * @param msg        本次传入的文本或消息
     * @param filename   文件名称
     * @param url        请求或资源的访问地址
     * @param audioFiles 服务返回的音频文件信息列表
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-28
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SpeechResponse(
            @JsonProperty("code") Integer code,
            @JsonProperty("msg") String msg,
            @JsonProperty("filename") String filename,
            @JsonProperty("url") String url,
            @JsonProperty("audio_files") List<AudioFile> audioFiles) {

        /**
         * 描述语音合成服务生成的音频文件。
         *
         * <p>描述服务返回的音频产物位置及相关信息，调用方可据其标识或地址定位输出。
         *
         * @param audioDuration 音频时长
         * @param filename      文件名称
         * @param inferenceTime 语音服务报告的推理耗时
         * @param url           请求或资源的访问地址
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-06-28
         */
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public record AudioFile(
                @JsonProperty("audio_duration") Float audioDuration,
                @JsonProperty("filename") String filename,
                @JsonProperty("inference_time") Float inferenceTime,
                @JsonProperty("url") String url) {
        }

    }

    /**
     * Request to generates audio from the input text.
     *
     * @param speechRequest The request body.
     * @return Response entity containing the audio SpeechResponse.
     */
    public ResponseEntity<SpeechResponse> createSpeech(SpeechRequest speechRequest) {

        Assert.notNull(speechRequest, "The request body can not be null.");
        Assert.isTrue(speechRequest.stream() == 0, "Request must set the steam property to 0.");
        MultiValueMap body = ApiUtils.toMultiValueMap(speechRequest);
        return this.restClient.post()
                .uri("/tts")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(body)
                .retrieve()
                .toEntity(SpeechResponse.class);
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
    public Flux<ResponseEntity<SpeechResponse>> stream(SpeechRequest requestBody) {

        return webClient.post()
                .uri("/tts")
                .body(Mono.just(requestBody), SpeechRequest.class)
                .accept(MediaType.APPLICATION_OCTET_STREAM)
                .exchangeToFlux(clientResponse -> {
                    HttpHeaders headers = clientResponse.headers().asHttpHeaders();
                    return clientResponse.bodyToFlux(SpeechResponse.class)
                            .map(bytes -> ResponseEntity.ok().headers(headers).body(bytes));
                });
    }

}
