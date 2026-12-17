package io.github.partmeai.ollama.autoconfigure;

import io.github.partmeai.ollama.UnifiedTtsAudioSpeechOptions;
import io.github.partmeai.ollama.api.UnifiedTtsAudioApi;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

/**
 * 集中绑定统一语音合成的默认选项。
 *
 * <p>集中管理 Spring 属性绑定所使用的值，便于为同一语音服务配置连接与合成参数。
 *
 * @author luffy
 * @since 2025-10-19
 */
@ConfigurationProperties(UnifiedTtsAudioSpeechProperties.CONFIG_PREFIX)
public class UnifiedTtsAudioSpeechProperties {

    /**
     * Spring 配置绑定使用的属性前缀，初始值为 {@code "spring.ai.unifiedtts.audio.speech"}。
     */
    public static final String CONFIG_PREFIX = "spring.ai.unifiedtts.audio.speech";

    /**
     * 未指定时使用的语音合成模型。
     */
    public static final UnifiedTtsAudioApi.TtsModel DEFAULT_SPEECH_MODEL = UnifiedTtsAudioApi.TtsModel.EDGE_TTS;

    /**
     * 当前语音示例使用的速率参数，初始值为 {@code 1.0f}。
     */
    private static final Float SPEED = 1.0f;

    /**
     * 当前语音示例使用的音色参数。
     */
    private static final String VOICE = UnifiedTtsAudioApi.DEFAULT_VOICE;

    /**
     * 未单独设置时使用的默认值，表示服务响应格式。
     */
    private static final UnifiedTtsAudioApi.SpeechRequest.AudioResponseFormat DEFAULT_RESPONSE_FORMAT = UnifiedTtsAudioApi.SpeechRequest.AudioResponseFormat.MP3;

    /**
     * 模型调用或客户端构建所用的选项。
     */
    @NestedConfigurationProperty
    private final UnifiedTtsAudioSpeechOptions options = UnifiedTtsAudioSpeechOptions.builder()
            .model(DEFAULT_SPEECH_MODEL)
            .responseFormat(DEFAULT_RESPONSE_FORMAT)
            .voice(VOICE)
            .speed(SPEED)
            .build();

    /**
     * 返回当前模型使用的默认配置。
     *
     * @return 模型调用或客户端构建所用的选项
     */
    public UnifiedTtsAudioSpeechOptions getOptions() {
        return this.options;
    }

}
