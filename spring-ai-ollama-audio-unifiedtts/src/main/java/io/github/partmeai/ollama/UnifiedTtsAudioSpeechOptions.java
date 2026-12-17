package io.github.partmeai.ollama;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.partmeai.ollama.api.UnifiedTtsAudioApi;
import lombok.Data;
import lombok.ToString;
import org.springframework.ai.model.ModelOptions;

/**
 * Options for ChatTTS text to audio - speech synthesis.
 *
 * <p>集中保存模型调用所使用的合成参数。调用方可在构建提示时指定选项，再由语音模型适配至上游请求。
 *
 * @author hiwepy@gmail.com
 * @since 2024.06.28
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@ToString
public class UnifiedTtsAudioSpeechOptions implements ModelOptions {

    /**
     * TTS模型名称，可通过模型列表接口获取
     */
    @JsonProperty("model")
    private UnifiedTtsAudioApi.TtsModel model;

    /**
     * 要转换为语音的文本内容（最大支持10,000字符）
     */
    @JsonProperty("input")
    private String input;

    /**
     * 音色ID，每个模型下的音色唯一标识
     */
    @JsonProperty("voice")
    private String voice;

    /**
     * 语速倍率，范围0.5-2.0，默认1.0
     */
    @JsonProperty("speed")
    private Float speed = 1.0F;

    /**
     * 音调倍率，范围0.5-2.0，默认1.0
     */
    @JsonProperty("pitch")
    private Float pitch = 1.0F;

    /**
     * 音量倍率，范围0.5-2.0，默认1.0
     */
    @JsonProperty("volume")
    private Float volume = 1.0F;

    /**
     * 输出音频格式，支持mp3、wav等，默认mp3
     */
    @JsonProperty("response_format")
    private UnifiedTtsAudioApi.SpeechRequest.AudioResponseFormat responseFormat;

    /**
     * 创建用于配置 {@code UnifiedTtsAudioSpeechOptions} 的构建器。
     *
     * @return 用于逐项配置的新构建器
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 逐项设置 {@code UnifiedTtsAudioSpeechOptions} 的参数并创建实例。
     *
     * <p>逐项填写 {@code UnifiedTtsAudioSpeechOptions} 的 {@code options} 等参数，调用 {@code build()} 后得到配置完成的实例。
     *
     * @author hiwepy@gmail.com
     * @since 2025-10-19
     */
    public static class Builder {

        /**
         * 模型调用或客户端构建所用的选项。
         */
        private final UnifiedTtsAudioSpeechOptions options = new UnifiedTtsAudioSpeechOptions();

        /**
         * 设置服务使用的模型名称或模型配置。
         *
         * @param model 服务使用的模型名称或模型配置
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder model(UnifiedTtsAudioApi.TtsModel model) {
            options.model = model;
            return this;
        }

        /**
         * 设置本次处理的输入。
         *
         * @param input 本次处理的输入
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder input(String input) {
            options.input = input;
            return this;
        }

        /**
         * 设置语音合成使用的音色。
         *
         * @param voice 语音合成使用的音色
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder voice(String voice) {
            options.voice = voice;
            return this;
        }

        /**
         * 设置语音播放或合成速度。
         *
         * @param speed 语音播放或合成速度
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder speed(Float speed) {
            options.speed = speed;
            return this;
        }

        /**
         * 设置语音合成的音高。
         *
         * @param pitch 语音音高设置
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder pitch(Float pitch) {
            options.pitch = pitch;
            return this;
        }

        /**
         * 设置语音的音量。
         *
         * @param volume 播放或合成的音量设置
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder volume(Float volume) {
            options.volume = volume;
            return this;
        }

        /**
         * 设置或读取本次调用的响应格式。
         *
         * @param format 服务使用的音频或文本格式
         * @return 服务响应格式
         */
        public Builder responseFormat(UnifiedTtsAudioApi.SpeechRequest.AudioResponseFormat format) {
            options.responseFormat = format;
            return this;
        }

        /**
         * 使用当前构建器中的参数创建 {@code UnifiedTtsAudioSpeechOptions}。
         *
         * @return 按当前配置创建的实例
         */
        public UnifiedTtsAudioSpeechOptions build() {
            return options;
        }

    }

}
