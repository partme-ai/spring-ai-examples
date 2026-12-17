package io.github.partmeai.ollama;

import io.github.partmeai.ollama.api.UnifiedTtsAudioApi;
import io.github.partmeai.ollama.api.UnifiedTtsResponseHeaderExtractor;
import io.github.partmeai.ollama.audio.UnifiedTtsAudioSpeechResponseMetadata;
import io.github.partmeai.ollama.audio.speech.Speech;
import io.github.partmeai.ollama.audio.speech.SpeechModel;
import io.github.partmeai.ollama.audio.speech.SpeechPrompt;
import io.github.partmeai.ollama.audio.speech.SpeechResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.metadata.RateLimit;
import org.springframework.ai.retry.RetryUtils;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.util.Objects;

/**
 * 将 Spring AI 语音请求转换为上游调用并封装合成结果。
 *
 * <p>将 Spring AI 的语音提示和选项转换为上游请求，并把生成的音频包装成调用方可读取的响应。
 *
 * @author luffy
 * @since 2025-10-19
 */
public class UnifiedTtsAudioSpeechModel implements SpeechModel {

    /**
     * The speed of the default voice synthesis.
     *
     * @see UnifiedTtsAudioSpeechOptions
     */
    private static final Float SPEED = 1.0f;

    /**
     * 当前类使用的日志记录器。
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * The default options used for the audio completion requests.
     */
    private final UnifiedTtsAudioSpeechOptions defaultOptions;

    /**
     * The retry template used to retry the UnifiedTts Audio API calls.
     */
    private final RetryTemplate retryTemplate;

    /**
     * Low-level access to the UnifiedTts Audio API.
     */
    private final UnifiedTtsAudioApi audioApi;

    /**
     * Initializes a new instance of the UnifiedTtsAudioSpeechModel class with the provided
     * UnifiedTtsAudioApi. It uses the model tts-1, response format mp3, voice alloy, and the
     * default speed of 1.0.
     *
     * @param audioApi The UnifiedTtsAudioApi to use for speech synthesis.
     */
    public UnifiedTtsAudioSpeechModel(UnifiedTtsAudioApi audioApi) {
        this(audioApi, UnifiedTtsAudioSpeechOptions.builder()
                    .model(UnifiedTtsAudioApi.TtsModel.EDGE_TTS)
                    .voice(UnifiedTtsAudioApi.DEFAULT_VOICE)
                    .speed(SPEED)
                    .pitch(UnifiedTtsAudioApi.DEFAULT_PITCH)
                    .volume(UnifiedTtsAudioApi.DEFAULT_VOLUME)
                    .responseFormat(UnifiedTtsAudioApi.SpeechRequest.AudioResponseFormat.MP3)
                    .build());
    }

    /**
     * Initializes a new instance of the UnifiedTtsAudioSpeechModel class with the provided
     * UnifiedTtsAudioApi and options.
     *
     * @param audioApi The UnifiedTtsAudioApi to use for speech synthesis.
     * @param options  The UnifiedTtsAudioSpeechOptions containing the speech synthesis
     *                 options.
     */
    public UnifiedTtsAudioSpeechModel(UnifiedTtsAudioApi audioApi, UnifiedTtsAudioSpeechOptions options) {
        this(audioApi, options, RetryUtils.DEFAULT_RETRY_TEMPLATE);
    }

    /**
     * Initializes a new instance of the UnifiedTtsAudioSpeechModel class with the provided
     * UnifiedTtsAudioApi and options.
     *
     * @param audioApi      The UnifiedTtsAudioApi to use for speech synthesis.
     * @param options       The UnifiedTtsAudioSpeechOptions containing the speech synthesis
     *                      options.
     * @param retryTemplate The retry template.
     */
    public UnifiedTtsAudioSpeechModel(UnifiedTtsAudioApi audioApi, UnifiedTtsAudioSpeechOptions options,
                                  RetryTemplate retryTemplate) {
        Assert.notNull(audioApi, "UnifiedTtsAudioApi must not be null");
        Assert.notNull(options, "UnifiedTtsAudioSpeechOptions must not be null");
        Assert.notNull(options, "RetryTemplate must not be null");
        this.audioApi = audioApi;
        this.defaultOptions = options;
        this.retryTemplate = retryTemplate;
    }

    /**
     * 使用本次选项提交语音合成请求并读取输出。
     *
     * @param text 待处理的文本内容
     * @return 本次操作得到的 {@code UnifiedTtsAudioApi.SpeechResponse.AudioFile} 结果
     */
    @Override
    public UnifiedTtsAudioApi.SpeechResponse.AudioFile call(String text) {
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

        UnifiedTtsAudioApi.SpeechRequest speechRequest = createRequest(speechPrompt);

        ResponseEntity<UnifiedTtsAudioApi.SpeechResponse> speechEntity = this.retryTemplate
                .invoke(() -> this.audioApi.createSpeech(speechRequest));

        UnifiedTtsAudioApi.SpeechResponse speech = speechEntity.getBody();

        if (Objects.isNull(speech) || !Boolean.TRUE.equals(speech.success()) || Objects.isNull(speech.data())) {
            throw new IllegalStateException("语音服务未返回音频数据");
        }

        RateLimit rateLimits = UnifiedTtsResponseHeaderExtractor.extractAiResponseHeaders(speechEntity);

        return new SpeechResponse(new Speech(speech.getData()), new UnifiedTtsAudioSpeechResponseMetadata(rateLimits));
    }

    /**
     * 使用当前配置构造上游服务的请求。
     *
     * @param request 包含文本与选项的语音合成提示
     * @return 本次操作得到的 {@code UnifiedTtsAudioApi.SpeechRequest} 结果
     */
    private UnifiedTtsAudioApi.SpeechRequest createRequest(SpeechPrompt request) {
        UnifiedTtsAudioSpeechOptions options = this.defaultOptions;

        if (Objects.nonNull(request.getOptions())) {
            if (request.getOptions() instanceof UnifiedTtsAudioSpeechOptions runtimeOptions) {
                options = this.merge(runtimeOptions, options);
            }
            else {
                throw new IllegalArgumentException("Prompt options are not of type SpeechOptions: "
                        + request.getOptions().getClass().getSimpleName());
            }
        }

        String input = StringUtils.hasText(options.getInput()) ? options.getInput()
                : request.getInstructions().getText();

        UnifiedTtsAudioApi.SpeechRequest.Builder requestBuilder = UnifiedTtsAudioApi.SpeechRequest.builder()
                .model(options.getModel())
                .input(input)
                .voice(options.getVoice())
                .responseFormat(options.getResponseFormat())
                .pitch(options.getPitch())
                .volume(options.getVolume())
                .speed(options.getSpeed());

        return requestBuilder.build();
    }

    /**
     * 将请求级选项与默认选项合并以供本次调用。
     *
     * @param source 当前答复所采用的处理来源
     * @param target 转换或处理的目标
     * @return 本次操作得到的 {@code UnifiedTtsAudioSpeechOptions} 结果
     */
    private UnifiedTtsAudioSpeechOptions merge(UnifiedTtsAudioSpeechOptions source, UnifiedTtsAudioSpeechOptions target) {
        UnifiedTtsAudioSpeechOptions.Builder mergedBuilder = UnifiedTtsAudioSpeechOptions.builder();

        mergedBuilder.model(Objects.nonNull(source.getModel()) ? source.getModel() : target.getModel());
        mergedBuilder.input(Objects.nonNull(source.getInput()) ? source.getInput() : target.getInput());
        mergedBuilder.voice(Objects.nonNull(source.getVoice()) ? source.getVoice() : target.getVoice());
        mergedBuilder.responseFormat(
                Objects.nonNull(source.getResponseFormat()) ? source.getResponseFormat() : target.getResponseFormat());
        mergedBuilder.speed(Objects.nonNull(source.getSpeed()) ? source.getSpeed() : target.getSpeed());

        mergedBuilder.pitch(Objects.nonNull(source.getPitch()) ? source.getPitch() : target.getPitch());
        mergedBuilder.volume(Objects.nonNull(source.getVolume()) ? source.getVolume() : target.getVolume());
        return mergedBuilder.build();
    }

}
