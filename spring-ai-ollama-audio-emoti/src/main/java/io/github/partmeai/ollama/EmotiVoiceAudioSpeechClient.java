package io.github.partmeai.ollama;

import io.github.partmeai.ollama.api.EmotiVoiceAudioApi;
import io.github.partmeai.ollama.api.EmotiVoiceAudioApi.SpeechRequest.AudioResponseFormat;
import io.github.partmeai.ollama.api.EmotiVoiceResponseHeaderExtractor;
import io.github.partmeai.ollama.api.common.OllamaApiException;
import io.github.partmeai.ollama.metadata.audio.EmotiVoiceAudioSpeechResponseMetadata;
import io.github.partmeai.ollama.audio.speech.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.metadata.RateLimit;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.util.Assert;
import reactor.core.publisher.Flux;

import java.time.Duration;

/**
 * 封装连接上游语音合成服务和提交请求的客户端。
 *
 * <p>组织语音合成请求及连接所需参数，供同步或流式语音调用方获取结果。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-28
 */
public class EmotiVoiceAudioSpeechClient implements SpeechClient, StreamingSpeechClient {

    /**
     * 当前类使用的日志记录器。
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 未由请求覆盖时使用的默认模型选项。
     */
    private final EmotiVoiceAudioSpeechOptions defaultOptions;

    /**
     * 当前语音示例使用的速率参数，初始值为 {@code 1.0f}。
     */
    private static final Float SPEED = 1.0f;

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
    private final EmotiVoiceAudioApi audioApi;

    /**
     * Initializes a new instance of the EmotiVoiceAudioSpeechClient class with the provided
     * EmotiVoiceAudioApi. It uses the model tts-1, response format mp3, voice alloy, and the
     * default speed of 1.0.
     *
     * @param audioApi The EmotiVoiceAudioApi to use for speech synthesis.
     */
    public EmotiVoiceAudioSpeechClient(EmotiVoiceAudioApi audioApi) {
        this(audioApi,
                EmotiVoiceAudioSpeechOptions.builder()
                        .model(EmotiVoiceAudioApi.TtsModel.TTS_1.getValue())
                        .withResponseFormat(AudioResponseFormat.MP3)
                        .withVoice(EmotiVoiceAudioApi.SpeechRequest.Voice.ALLOY)
                        .withSpeed(SPEED)
                        .build());
    }

    /**
     * Initializes a new instance of the EmotiVoiceAudioSpeechClient class with the provided
     * EmotiVoiceAudioApi and options.
     *
     * @param audioApi The EmotiVoiceAudioApi to use for speech synthesis.
     * @param options  The EmotiVoiceAudioSpeechOptions containing the speech synthesis
     *                 options.
     */
    public EmotiVoiceAudioSpeechClient(EmotiVoiceAudioApi audioApi, EmotiVoiceAudioSpeechOptions options) {
        Assert.notNull(audioApi, "EmotiVoiceAudioApi must not be null");
        Assert.notNull(options, "EmotiVoiceSpeechOptions must not be null");
        this.audioApi = audioApi;
        this.defaultOptions = options;
    }

    /**
     * 使用本次选项提交语音合成请求并读取输出。
     *
     * @param text 待处理的文本内容
     * @return 本次操作得到的 {@code byte[]} 结果
     */
    @Override
    public byte[] call(String text) {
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

            EmotiVoiceAudioApi.SpeechRequest speechRequest = createRequestBody(speechPrompt);

            ResponseEntity<byte[]> speechEntity = this.audioApi.createSpeech(speechRequest);
            var speech = speechEntity.getBody();

            if (speech == null) {
                logger.warn("No speech response returned for speechRequest: {}", speechRequest);
                return new SpeechResponse(new Speech(new byte[0]));
            }

            RateLimit rateLimits = EmotiVoiceResponseHeaderExtractor.extractAiResponseHeaders(speechEntity);

            return new SpeechResponse(new Speech(speech), new EmotiVoiceAudioSpeechResponseMetadata(rateLimits));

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
                .map(entity -> new SpeechResponse(new Speech(entity.getBody()), new EmotiVoiceAudioSpeechResponseMetadata(
                        EmotiVoiceResponseHeaderExtractor.extractAiResponseHeaders(entity))));
    }

    /**
     * 把通用语音请求转换成上游语音 API 所需的请求体。
     *
     * @param request 包含文本与选项的语音合成提示
     * @return 本次操作得到的 {@code EmotiVoiceAudioApi.SpeechRequest} 结果
     */
    private EmotiVoiceAudioApi.SpeechRequest createRequestBody(SpeechPrompt request) {
        EmotiVoiceAudioSpeechOptions options = this.defaultOptions;

        if (request.getOptions() != null) {
            if (request.getOptions() instanceof EmotiVoiceAudioSpeechOptions runtimeOptions) {
                options = this.merge(options, runtimeOptions);
            }
            else {
                throw new IllegalArgumentException("Prompt options are not of type SpeechOptions: "
                        + request.getOptions().getClass().getSimpleName());
            }
        }

        String input = StringUtils.isNotBlank(options.getInput()) ? options.getInput()
                : request.getInstructions().getText();

        EmotiVoiceAudioApi.SpeechRequest.Builder requestBuilder = EmotiVoiceAudioApi.SpeechRequest.builder()
                .model(options.getModel())
                .withInput(input)
                .withVoice(options.getVoice())
                .withResponseFormat(options.getResponseFormat())
                .withSpeed(options.getSpeed());

        return requestBuilder.build();
    }

    /**
     * 将请求级选项与默认选项合并以供本次调用。
     *
     * @param source 当前答复所采用的处理来源
     * @param target 转换或处理的目标
     * @return 本次操作得到的 {@code EmotiVoiceAudioSpeechOptions} 结果
     */
    private EmotiVoiceAudioSpeechOptions merge(EmotiVoiceAudioSpeechOptions source, EmotiVoiceAudioSpeechOptions target) {
        EmotiVoiceAudioSpeechOptions.Builder mergedBuilder = EmotiVoiceAudioSpeechOptions.builder();

        mergedBuilder.model(source.getModel() != null ? source.getModel() : target.getModel());
        mergedBuilder.withInput(source.getInput() != null ? source.getInput() : target.getInput());
        mergedBuilder.withVoice(source.getVoice() != null ? source.getVoice() : target.getVoice());
        mergedBuilder.withResponseFormat(
                source.getResponseFormat() != null ? source.getResponseFormat() : target.getResponseFormat());
        mergedBuilder.withSpeed(source.getSpeed() != null ? source.getSpeed() : target.getSpeed());

        return mergedBuilder.build();
    }

}
