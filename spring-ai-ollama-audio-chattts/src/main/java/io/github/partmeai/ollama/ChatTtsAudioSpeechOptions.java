package io.github.partmeai.ollama;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.ToString;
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
@Data
@ToString
public class ChatTtsAudioSpeechOptions implements ModelOptions {

    /**
     * The input text to synthesize. Must be at most 4096 tokens long.
     */
    @JsonProperty("text")
    private String text;

    /**
     * The voice to use for synthesis.
     */
    @JsonProperty("voice")
    private String voice;

    /**
     * 填写prompt，如 [oral_2][laugh_0][break_6]
     */
    @JsonProperty("prompt")
    private String prompt;

    /**
     * The speed of the voice synthesis. The acceptable range is from 1 (slowest) to 9 (fastest). Defaults to 1.
     */
    @JsonProperty("speed")
    private Integer speed = 1;

    /**
     * 控制输出随机性的采样温度，初始值为 {@code 0.7F}。
     */
    @JsonProperty("temperature")
    private Float temperature = 0.7F;

    /**
     * 核采样所使用的概率阈值，初始值为 {@code 0.7F}。
     */
    @JsonProperty("top_p")
    private Float topP = 0.7F;

    /**
     * 候选数量上限，初始值为 {@code 20}。
     */
    @JsonProperty("top_k")
    private Integer topK = 20;

    /**
     * 文本细化阶段所允许的最大 token 数。
     */
    @JsonProperty("refine_max_new_token")
    private Integer maxRefineTokens;

    /**
     * 推理所允许的最大 token 数，初始值为 {@code 2048}。
     */
    @JsonProperty("infer_max_new_token")
    private Integer maxInferTokens = 2048;

    /**
     * 控制语音特征的随机种子。
     */
    @JsonProperty("audio_seed")
    private Float audioSeed;

    /**
     * 用于控制文本处理结果的随机种子。
     */
    @JsonProperty("text_seed")
    private Float textSeed;

    /**
     * 是否跳过文本细化阶段。
     */
    @JsonProperty("skip_refine")
    private Integer skipRefine;

    /**
     * 是否要求上游以流式响应返回。
     */
    @JsonProperty("is_stream")
    private Integer stream;

    /**
     * 填写后将忽略音色选择，以该填写值获取音色,例如 2000，8000等
     */
    @JsonProperty("custom_voice")
    private Integer customVoice;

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
         * 指定待处理的文本内容。
         *
         * @param text 待处理的文本内容
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withText(String text) {
            options.text = text;
            return this;
        }

        /**
         * 指定语音合成使用的音色。
         *
         * @param voice 语音合成使用的音色
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withVoice(String voice) {
            options.voice = voice;
            return this;
        }

        /**
         * 指定用于指导模型处理本次输入的提示。
         *
         * @param prompt 用于指导模型处理本次输入的提示
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withPrompt(String prompt) {
            options.prompt = prompt;
            return this;
        }

        /**
         * 指定语音播放或合成速度。
         *
         * @param speed 语音播放或合成速度
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withSpeed(Integer speed) {
            options.speed = speed;
            return this;
        }

        /**
         * 指定控制输出随机性的采样温度。
         *
         * @param temperature 控制输出随机性的采样温度
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withTemperature(Float temperature) {
            options.temperature = temperature;
            return this;
        }

        /**
         * 与 {@link #withTemperature(Float)} 相同，供流式 API 使用。
         *
         * @param temperature 控制输出随机性的采样温度
         * @return 控制输出随机性的采样温度
         */
        public Builder temperature(Float temperature) {
            return withTemperature(temperature);
        }

        /**
         * 指定核采样所使用的概率阈值。
         *
         * @param topP 核采样所使用的概率阈值
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withTopP(Float topP) {
            options.topP = topP;
            return this;
        }

        /**
         * 取得核采样所使用的概率阈值。
         *
         * @param topP 核采样所使用的概率阈值
         * @return 核采样所使用的概率阈值
         */
        public Builder topP(Float topP) {
            return withTopP(topP);
        }

        /**
         * 指定候选数量上限。
         *
         * @param topK 候选数量上限
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withTopK(Integer topK) {
            options.topK = topK;
            return this;
        }

        /**
         * 取得候选数量上限。
         *
         * @param topK 候选数量上限
         * @return 候选数量上限
         */
        public Builder topK(Integer topK) {
            return withTopK(topK);
        }

        /**
         * 指定文本细化阶段所允许的最大 token 数。
         *
         * @param maxRefineTokens 文本细化阶段所允许的最大 token 数
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withMaxRefineTokens(Integer maxRefineTokens) {
            options.maxRefineTokens = maxRefineTokens;
            return this;
        }

        /**
         * 指定推理所允许的最大 token 数。
         *
         * @param maxInferTokens 推理所允许的最大 token 数
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withMaxInferTokens(Integer maxInferTokens) {
            options.maxInferTokens = maxInferTokens;
            return this;
        }

        /**
         * 指定用于控制文本处理结果的随机种子。
         *
         * @param textSeed 用于控制文本处理结果的随机种子
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withTextSeed(Float textSeed) {
            options.textSeed = textSeed;
            return this;
        }

        /**
         * 指定是否跳过文本细化阶段。
         *
         * @param skipRefine 是否跳过文本细化阶段
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withSkipRefine(Integer skipRefine) {
            options.skipRefine = skipRefine;
            return this;
        }

        /**
         * 指定是否要求上游以流式响应返回。
         *
         * @param stream 是否要求上游以流式响应返回
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withStream(Integer stream) {
            options.stream = stream;
            return this;
        }

        /**
         * 指定自定义音色参数。
         *
         * @param customVoice 自定义音色参数
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withCustomVoice(Integer customVoice) {
            options.customVoice = customVoice;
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

}
