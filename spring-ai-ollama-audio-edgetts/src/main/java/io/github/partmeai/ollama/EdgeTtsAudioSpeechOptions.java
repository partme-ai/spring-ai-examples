package io.github.partmeai.ollama;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.ToString;
import org.springframework.ai.model.ModelOptions;


/**
 * Options for Edge-TTS text to audio - speech synthesis.
 *
 * <p>集中保存模型调用所使用的合成参数。调用方可在构建提示时指定选项，再由语音模型适配至上游请求。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024.07.03
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@ToString
public class EdgeTtsAudioSpeechOptions implements ModelOptions {

    /**
     * The input text to synthesize.
     */
    @JsonProperty("text")
    private String text;

    /**
     * The voice to use for synthesis. Default: en-US-AriaNeural
     *
     * @see <a href="https://docs.microsoft.com/en-us/azure/cognitive-services/speech-service/language-support#text-to-speech">Text-to-Speech voice support</a>
     */
    @JsonProperty("voice")
    private String voice;

    /**
     * set TTS rate. Default +0%.
     */
    @JsonProperty("rate")
    private String rate;

    /**
     * set TTS volume. Default +0%.
     */
    @JsonProperty("volume")
    private String volume;

    /**
     * set TTS pitch. Default +0Hz.
     */
    @JsonProperty("pitch")
    private String pitch;

    /**
     * number of words in a subtitle cue. Default: 10.
     */
    @JsonProperty("words_in_cue")
    private Integer wordsInCue;

    /**
     * send subtitle output to provided file instead of stderr
     */
    @JsonProperty("write_subtitles")
    private String writeSubtitles;

    /**
     * use a proxy for TTS and voice list.
     */
    @JsonProperty("proxy")
    private String proxy;

    /**
     * The output dir to write the synthesized audio to.
     */
    @JsonProperty("output")
    private String output;

    /**
     * 创建用于配置 {@code EdgeTtsAudioSpeechOptions} 的构建器。
     *
     * @return 用于逐项配置的新构建器
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 逐项设置 {@code EdgeTtsAudioSpeechOptions} 的参数并创建实例。
     *
     * <p>逐项填写 {@code EdgeTtsAudioSpeechOptions} 的 {@code options} 等参数，调用 {@code build()} 后得到配置完成的实例。
     *
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-07-03
     */
    public static class Builder {

        /**
         * 模型调用或客户端构建所用的选项。
         */
        private final EdgeTtsAudioSpeechOptions options = new EdgeTtsAudioSpeechOptions();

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
         * 指定语音速率设置。
         *
         * @param rate 语音速率设置
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withRate(String rate) {
            options.rate = rate;
            return this;
        }

        /**
         * 指定播放或合成的音量设置。
         *
         * @param volume 播放或合成的音量设置
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withVolume(String volume) {
            options.volume = volume;
            return this;
        }

        /**
         * 指定语音音高设置。
         *
         * @param pitch 语音音高设置
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withPitch(String pitch) {
            options.pitch = pitch;
            return this;
        }

        /**
         * 指定每个字幕片段允许包含的词数。
         *
         * @param wordsInCue 每个字幕片段允许包含的词数
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withWordsInCue(Integer wordsInCue) {
            options.wordsInCue = wordsInCue;
            return this;
        }

        /**
         * 指定是否输出字幕。
         *
         * @param writeSubtitles 是否输出字幕
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withWriteSubtitles(String writeSubtitles) {
            options.writeSubtitles = writeSubtitles;
            return this;
        }

        /**
         * 指定访问上游服务所用的代理配置。
         *
         * @param proxy 访问上游服务所用的代理配置
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withProxy(String proxy) {
            options.proxy = proxy;
            return this;
        }

        /**
         * 指定生成或转换后的输出。
         *
         * @param output 生成或转换后的输出
         * @return 当前配置对象，便于继续设置其他选项
         */
        public Builder withOutput(String output) {
            options.output = output;
            return this;
        }

        /**
         * 使用当前构建器中的参数创建 {@code EdgeTtsAudioSpeechOptions}。
         *
         * @return 按当前配置创建的实例
         */
        public EdgeTtsAudioSpeechOptions build() {
            return options;
        }

    }

}
