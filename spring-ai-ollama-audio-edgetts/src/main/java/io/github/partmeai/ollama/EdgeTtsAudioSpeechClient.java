package io.github.partmeai.ollama;

import io.github.partmeai.ollama.api.ApiUtils;
import io.github.partmeai.ollama.api.EdgeTtsAudioApi;
import io.github.partmeai.ollama.api.EdgeTtsResponseHeaderExtractor;
import io.github.partmeai.ollama.api.common.OllamaApiException;
import io.github.partmeai.ollama.audio.speech.*;
import io.github.partmeai.ollama.metadata.audio.EdgeTtsAudioSpeechResponseMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.metadata.RateLimit;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.util.Assert;
import reactor.core.publisher.Flux;

import java.io.InputStream;
import java.time.Duration;

/**
 * 封装连接上游语音合成服务和提交请求的客户端。
 *
 * <p>组织语音合成请求及连接所需参数，供同步或流式语音调用方获取结果。
 *
 * @author hiwepy@gmail.com
 * @since 2025-10-19
 */
public class EdgeTtsAudioSpeechClient implements SpeechClient, StreamingSpeechClient {

    /**
     * 当前类使用的日志记录器。
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 未由请求覆盖时使用的默认模型选项。
     */
    private final EdgeTtsAudioSpeechOptions defaultOptions;

    /**
     * 执行带重试的上游调用的模板。
     */
    public final RetryTemplate retryTemplate = RetryTemplate.builder()
            .maxAttempts(10)
            .retryOn(OllamaApiException.class)
            .exponentialBackoff(Duration.ofMillis(2000), 5, Duration.ofMillis(3 * 60000))
            .build();

    /**
     * 访问语音服务的底层 API 客户端。
     */
    private final EdgeTtsAudioApi audioApi;

    /**
     * Initializes a new instance of the EdgeTtsAudioSpeechClient class with the provided
     * EdgeTtsAudioApi. It uses the model chatTTS, response format mp3, voice alloy, and the
     * default speed of 1.0.
     *
     * @param audioApi The EdgeTtsAudioApi to use for speech synthesis.
     */
    public EdgeTtsAudioSpeechClient(EdgeTtsAudioApi audioApi) {
        this(audioApi, EdgeTtsAudioSpeechOptions.builder()
                        .withVoice(ApiUtils.DEFAULT_VOICE)
                        .build());
    }

    /**
     * Initializes a new instance of the EdgeTtsAudioSpeechClient class with the provided
     * EdgeTtsAudioApi and options.
     *
     * @param audioApi The EdgeTtsAudioApi to use for speech synthesis.
     * @param options  The EdgeTtsAudioSpeechOptions containing the speech synthesis
     *                 options.
     */
    public EdgeTtsAudioSpeechClient(EdgeTtsAudioApi audioApi, EdgeTtsAudioSpeechOptions options) {
        Assert.notNull(audioApi, "EdgeTtsAudioApi must not be null");
        Assert.notNull(options, "EdgeTtsAudioSpeechOptions must not be null");
        this.audioApi = audioApi;
        this.defaultOptions = options;
    }

    /**
     * 使用本次选项提交语音合成请求并读取输出。
     *
     * @param text 待处理的文本内容
     * @return 本次操作得到的 {@code InputStream} 结果
     */
    @Override
    public InputStream call(String text) {
        SpeechPrompt speechRequest = new SpeechPrompt(text);
        return call(speechRequest).getResult().getOutput();
    }

    /**
     * 使用本次选项提交语音合成请求并读取输出。
     *
     * @param speechPrompt 包含文本与选项的语音合成提示
     * @return 语音服务返回的合成结果
     */
    @Override
    public SpeechResponse call(SpeechPrompt speechPrompt) {

        return this.retryTemplate.execute(ctx -> {

            EdgeTtsAudioApi.SpeechRequest speechRequest = this.createRequestBody(speechPrompt);

            ResponseEntity<EdgeTtsAudioApi.SpeechResponse> speechEntity = this.audioApi.createSpeech(speechRequest);
            if (speechEntity == null) {
                logger.warn("No speech response returned for speechRequest: {}", speechRequest);
                return new SpeechResponse(new Speech());
            }
            if (speechEntity.getStatusCode().isError()) {
                logger.error("Error response returned for speechRequest: {}, StatusCode: {}", speechRequest, speechEntity.getStatusCode());
                throw new OllamaApiException("Error response returned for speechRequest: " + speechRequest);
            }
            var speech = speechEntity.getBody();
            if (speech == null) {
                logger.warn("No speech response returned for speechRequest: {}", speechRequest);
                return new SpeechResponse(new Speech());
            }
            logger.info("Speech response: {}", speech);
            if(speech.code() == 1){
                logger.error("Error response returned, Code: {}, Msg: {}", speech.code(), speech.msg());
                throw new OllamaApiException("Error response returned, Code: " + speech.code() + ", Msg: " + speech.msg());
            }

            RateLimit rateLimits = EdgeTtsResponseHeaderExtractor.extractAiResponseHeaders(speechEntity);

            return new SpeechResponse(new Speech(speech.filename(), speech.url()), new EdgeTtsAudioSpeechResponseMetadata(rateLimits));

        });
    }

    /**
     * Streams the audio response for the given speech prompt.
     *
     * @param prompt The speech prompt containing the text and options for speech
     *               synthesis.
     * @return A Flux of SpeechResponse objects containing the streamed audio and
     * metadata.
     */
    @Override
    public Flux<SpeechResponse> stream(SpeechPrompt prompt) {
        return this.audioApi.stream(this.createRequestBody(prompt))
                .map(entity -> {

                    var speech = entity.getBody();

                    if (speech == null) {
                        logger.warn("No speech response returned for prompt: {}", prompt);
                        return new SpeechResponse(new Speech());
                    }
                    return new SpeechResponse(new Speech(speech.filename(), speech.url()), new EdgeTtsAudioSpeechResponseMetadata());
                });
    }

    /**
     * 把通用语音请求转换成上游语音 API 所需的请求体。
     *
     * @param prompt 用于指导模型处理本次输入的提示
     * @return 本次操作得到的 {@code EdgeTtsAudioApi.SpeechRequest} 结果
     */
    private EdgeTtsAudioApi.SpeechRequest createRequestBody(SpeechPrompt prompt) {

        String input = prompt.getInstructions().getText();
        EdgeTtsAudioSpeechOptions options = this.defaultOptions;

        if (prompt.getOptions() != null) {
            if (prompt.getOptions() instanceof EdgeTtsAudioSpeechOptions runtimeOptions) {
                options = merge(runtimeOptions, options);
            }
            else {
                throw new IllegalArgumentException("Prompt options are not of type SpeechOptions: "
                        + prompt.getOptions().getClass().getSimpleName());
            }
        }


        return new EdgeTtsAudioApi.SpeechRequest(input, null, options.getVoice(), null, null, null, null,
                null, null, null, null, null, null);

    }

    /**
     * 将请求级选项与默认选项合并以供本次调用。
     *
     * @param source 当前答复所采用的处理来源
     * @param target 转换或处理的目标
     * @return 本次操作得到的 {@code EdgeTtsAudioSpeechOptions} 结果
     */
    private EdgeTtsAudioSpeechOptions merge(EdgeTtsAudioSpeechOptions source, EdgeTtsAudioSpeechOptions target) {
        EdgeTtsAudioSpeechOptions.Builder mergedBuilder = EdgeTtsAudioSpeechOptions.builder();

        mergedBuilder.withText(source.getText() != null ? source.getText() : target.getText());
        mergedBuilder.withVoice(source.getVoice() != null ? source.getVoice() : target.getVoice());
        mergedBuilder.withRate(source.getRate() != null ? source.getRate() : target.getRate());
        mergedBuilder.withVolume(source.getVolume() != null ? source.getVolume() : target.getVolume());
        mergedBuilder.withPitch(source.getPitch() != null ? source.getPitch() : target.getPitch());
        mergedBuilder.withWordsInCue(source.getWordsInCue() != null ? source.getWordsInCue() : target.getWordsInCue());
        mergedBuilder.withWriteSubtitles(source.getWriteSubtitles() != null ? source.getWriteSubtitles() : target.getWriteSubtitles());
        mergedBuilder.withProxy(source.getProxy() != null ? source.getProxy() : target.getProxy());
        mergedBuilder.withOutput(source.getOutput() != null ? source.getOutput() : target.getOutput());

        return mergedBuilder.build();
    }
}
