package io.github.partmeai.ollama;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.partmeai.ollama.api.ChatTtsAudioApi;
import org.springframework.ai.model.ModelOptions;

/**
 * Options for ChatTTS text to audio - speech synthesis.
 *
 * <p>集中保存模型调用所使用的合成参数。调用方可在构建提示时指定选项，再由语音模型适配至上游请求。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024.06.28
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatTtsAudioSpeechOptions implements ModelOptions {

    /**
     * ID of the model to use for generating the audio. One of the available TTS models:
     * tts-1 or tts-1-hd.
     */
    @JsonProperty("model")
    private String model;

    /**
     * The input text to synthesize. Must be at most 4096 tokens long.
     */
    @JsonProperty("input")
    private String input;

    /**
     * The voice to use for synthesis. One of the available voices for the chosen model:
     * 'alloy', 'echo', 'fable', 'onyx', 'nova', and 'shimmer'.
     */
    @JsonProperty("voice")
    private ChatTtsAudioApi.SpeechRequest.Voice voice;

    /**
     * The format of the audio output. Supported formats are mp3, opus, aac, and flac.
     * Defaults to mp3. Defaults to mp3
     */
    @JsonProperty("response_format")
    private ChatTtsAudioApi.SpeechRequest.AudioResponseFormat responseFormat;

    /**
     * The speed of the voice synthesis. The acceptable range is from 0.0 (slowest) to 1.0
     * (fastest). Defaults to 1
     */
    @JsonProperty("speed")
    private Float speed;

    /**
     * 创建用于配置 {@code ChatTtsAudioSpeechOptions} 的构建器。
     *
     * @return 用于逐项配置的新构建器
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 逐项设置 {@code ChatTtsAudioSpeechOptions} 的参数并创建实例。
     *
     * <p>逐项填写 {@code ChatTtsAudioSpeechOptions} 的 {@code options} 等参数，调用 {@code build()} 后得到配置完成的实例。
     *
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-06-28
     */
    public static class Builder {

        /**
         * 模型调用或客户端构建所用的选项。
         */
        private final ChatTtsAudioSpeechOptions options = new ChatTtsAudioSpeechOptions();

        /**
         * 指定服务使用的模型名称或模型配置。
         *
         * @param model 服务使用的模型名称或模型配置
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withModel(String model) {
            options.model = model;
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
            options.input = input;
            return this;
        }

        /**
         * 指定语音合成使用的音色。
         *
         * @param voice 语音合成使用的音色
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withVoice(ChatTtsAudioApi.SpeechRequest.Voice voice) {
            options.voice = voice;
            return this;
        }

        /**
         * 指定服务响应格式。
         *
         * @param responseFormat 服务响应格式
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withResponseFormat(ChatTtsAudioApi.SpeechRequest.AudioResponseFormat responseFormat) {
            options.responseFormat = responseFormat;
            return this;
        }

        /**
         * 指定语音播放或合成速度。
         *
         * @param speed 语音播放或合成速度
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withSpeed(Float speed) {
            options.speed = speed;
            return this;
        }

        /**
         * 使用当前构建器中的参数创建 {@code ChatTtsAudioSpeechOptions}。
         *
         * @return 按当前配置创建的实例
         */
        public ChatTtsAudioSpeechOptions build() {
            return options;
        }

    }

    /**
     * 取得服务使用的模型名称或模型配置。
     *
     * @return 服务使用的模型名称或模型配置
     */
    public String getModel() {
        return model;
    }

    /**
     * 取得本次处理的输入。
     *
     * @return 本次处理的输入
     */
    public String getInput() {
        return input;
    }

    /**
     * 取得语音合成使用的音色。
     *
     * @return 语音合成使用的音色
     */
    public ChatTtsAudioApi.SpeechRequest.Voice getVoice() {
        return voice;
    }

    /**
     * 取得服务响应格式。
     *
     * @return 服务响应格式
     */
    public ChatTtsAudioApi.SpeechRequest.AudioResponseFormat getResponseFormat() {
        return responseFormat;
    }

    /**
     * 取得语音播放或合成速度。
     *
     * @return 语音播放或合成速度
     */
    public Float getSpeed() {
        return speed;
    }

    /**
     * 计算当前对象的哈希值。
     *
     * @return 基于当前对象参与比较的内容计算的哈希值
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((model == null) ? 0 : model.hashCode());
        result = prime * result + ((input == null) ? 0 : input.hashCode());
        result = prime * result + ((voice == null) ? 0 : voice.hashCode());
        result = prime * result + ((responseFormat == null) ? 0 : responseFormat.hashCode());
        result = prime * result + ((speed == null) ? 0 : speed.hashCode());
        return result;
    }

    /**
     * 设置服务使用的模型名称或模型配置。
     *
     * @param model 服务使用的模型名称或模型配置
     */
    public void setModel(String model) {
        this.model = model;
    }

    /**
     * 设置本次处理的输入。
     *
     * @param input 本次处理的输入
     */
    public void setInput(String input) {
        this.input = input;
    }

    /**
     * 设置语音合成使用的音色。
     *
     * @param voice 语音合成使用的音色
     */
    public void setVoice(ChatTtsAudioApi.SpeechRequest.Voice voice) {
        this.voice = voice;
    }

    /**
     * 设置服务响应格式。
     *
     * @param responseFormat 服务响应格式
     */
    public void setResponseFormat(ChatTtsAudioApi.SpeechRequest.AudioResponseFormat responseFormat) {
        this.responseFormat = responseFormat;
    }

    /**
     * 设置语音播放或合成速度。
     *
     * @param speed 语音播放或合成速度
     */
    public void setSpeed(Float speed) {
        this.speed = speed;
    }

    /**
     * 比较给定对象与当前对象是否相等。
     *
     * @param obj 待比较对象
     * @return 对象相等时为 {@code true}
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        ChatTtsAudioSpeechOptions other = (ChatTtsAudioSpeechOptions) obj;
        if (model == null) {
            if (other.model != null) {
                return false;
            }
        }
        else if (!model.equals(other.model)) {
            return false;
        }
        if (input == null) {
            if (other.input != null) {
                return false;
            }
        }
        else if (!input.equals(other.input)) {
            return false;
        }
        if (voice == null) {
            if (other.voice != null) {
                return false;
            }
        }
        else if (!voice.equals(other.voice)) {
            return false;
        }
        if (responseFormat == null) {
            if (other.responseFormat != null) {
                return false;
            }
        }
        else if (!responseFormat.equals(other.responseFormat)) {
            return false;
        }
        if (speed == null) {
            return other.speed == null;
        }
        else {
            return speed.equals(other.speed);
        }
    }

    /**
     * 生成当前对象的可读字符串表示。
     *
     * @return 当前对象的字符串表示
     */
    @Override
    public String toString() {
        return "OpenAiAudioSpeechOptions{" + "model='" + model + '\'' + ", input='" + input + '\'' + ", voice='" + voice
                + '\'' + ", responseFormat='" + responseFormat + '\'' + ", speed=" + speed + '}';
    }

}
