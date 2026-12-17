package io.github.partmeai.ollama;

import io.github.partmeai.ollama.api.ApiUtils;
import io.github.partmeai.ollama.api.EdgeTtsNativeAudioApi;
import io.github.partmeai.ollama.api.common.OllamaApiException;
import io.github.partmeai.ollama.audio.speech.Speech;
import io.github.partmeai.ollama.audio.speech.SpeechClient;
import io.github.partmeai.ollama.audio.speech.SpeechPrompt;
import io.github.partmeai.ollama.audio.speech.SpeechResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.util.Assert;

import java.io.InputStream;
import java.time.Duration;

/**
 * 封装连接上游语音合成服务和提交请求的客户端。
 *
 * <p>组织语音合成请求及连接所需参数，供同步或流式语音调用方获取结果。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-07-03
 */
public class EdgeTtsNativeAudioSpeechClient implements SpeechClient {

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
    private final EdgeTtsNativeAudioApi audioApi;

    /**
     * Initializes a new instance of the EdgeTtsAudioSpeechClient class with the provided
     * EdgeTtsAudioApi. It uses the model Edge-TTS, response format mp3, voice alloy, and the
     * default speed of 1.0.
     *
     * @param audioApi The EdgeTtsAudioApi to use for speech synthesis.
     */
    public EdgeTtsNativeAudioSpeechClient(EdgeTtsNativeAudioApi audioApi) {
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
    public EdgeTtsNativeAudioSpeechClient(EdgeTtsNativeAudioApi audioApi, EdgeTtsAudioSpeechOptions options) {
        Assert.notNull(audioApi, "EdgeTtsNativeAudioApi must not be null");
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

            EdgeTtsNativeAudioApi.SpeechRequest speechRequest = this.createRequestBody(speechPrompt);
            EdgeTtsNativeAudioApi.SpeechResponse speechResponse = this.audioApi.createSpeech(speechRequest);

            if (speechResponse == null) {
                logger.warn("No speech response returned for speechRequest: {}", speechRequest);
                return new SpeechResponse(new Speech());
            }
            logger.info("Speech response: {}", speechResponse);
            if(speechResponse.code() == 1){
                logger.error("Error response returned, Code: {}, Msg: {}", speechResponse.code(), speechResponse.msg());
                throw new OllamaApiException("Error response returned, Code: " + speechResponse.code() + ", Msg: " + speechResponse.msg());
            }

            return new SpeechResponse(new Speech(speechResponse.filename(), null));

        });
    }

    /**
     * 把通用语音请求转换成上游语音 API 所需的请求体。
     *
     * @param prompt 用于指导模型处理本次输入的提示
     * @return 本次操作得到的 {@code EdgeTtsNativeAudioApi.SpeechRequest} 结果
     */
    private EdgeTtsNativeAudioApi.SpeechRequest createRequestBody(SpeechPrompt prompt) {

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


        return new EdgeTtsNativeAudioApi.SpeechRequest(input, options.getVoice(), options.getRate(), options.getVolume(),
                options.getPitch(), options.getWordsInCue(), options.getWriteSubtitles(), options.getProxy(),
                options.getOutput());

    }

    /**
     * 将请求级选项与默认选项合并以供本次调用。
     *
     * @param source 当前答复所采用的处理来源
     * @param target 转换或处理的目标
     * @return 本次操作得到的 {@code EdgeTtsAudioSpeechOptions} 结果
     */
    private EdgeTtsAudioSpeechOptions merge(EdgeTtsAudioSpeechOptions source, EdgeTtsAudioSpeechOptions target) {
        return EdgeTtsAudioSpeechOptions.builder()
                .withText(source.getText() != null ? source.getText() : target.getText())
                .withVoice(source.getVoice() != null ? source.getVoice() : target.getVoice())
                .withRate(source.getRate() != null ? source.getRate() : target.getRate())
                .withVolume(source.getVolume() != null ? source.getVolume() : target.getVolume())
                .withPitch(source.getPitch() != null ? source.getPitch() : target.getPitch())
                .withWordsInCue(source.getWordsInCue() != null ? source.getWordsInCue() : target.getWordsInCue())
                .withWriteSubtitles(source.getWriteSubtitles() != null ? source.getWriteSubtitles() : target.getWriteSubtitles())
                .withProxy(source.getProxy() != null ? source.getProxy() : target.getProxy())
                .withOutput(source.getOutput() != null ? source.getOutput() : target.getOutput())
                .build();
    }

}
