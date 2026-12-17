package io.github.partmeai.ollama.audio.speech;


import io.github.partmeai.ollama.api.UnifiedTtsAudioApi;
import io.github.partmeai.ollama.audio.UnifiedTtsAudioSpeechMetadata;
import org.springframework.ai.model.ModelResult;
import org.springframework.lang.Nullable;

import java.util.Objects;

/**
 * The Speech class represents the result of speech synthesis from an AI model. It
 * implements the ModelResult interface with the output type of byte array.
 *
 * <p>承载一次语音生成输出及对应的生成元数据，供语音模型从上游响应构造结果。
 *
 * @author luffy
 * @since 2025-10-19
 */
public class Speech implements ModelResult<UnifiedTtsAudioApi.SpeechResponse.AudioFile> {

    /**
     * 音频内容。
     */
    private final UnifiedTtsAudioApi.SpeechResponse.AudioFile audio;

    /**
     * 用于描述本段语音的元数据。
     */
    private UnifiedTtsAudioSpeechMetadata speechMetadata;

    /**
     * 使用传入的参数初始化 {@code Speech}。
     *
     * @param audio 音频内容
     */
    public Speech(UnifiedTtsAudioApi.SpeechResponse.AudioFile audio) {
        this.audio = audio;
    }

    /**
     * 取得生成或转换后的输出。
     *
     * @return 生成或转换后的输出
     */
    @Override
    public UnifiedTtsAudioApi.SpeechResponse.AudioFile getOutput() {
        return this.audio;
    }

    /**
     * 返回当前生成结果或响应附带的元数据。
     *
     * @return 当前结果或响应附带的元数据
     */
    @Override
    public UnifiedTtsAudioSpeechMetadata getMetadata() {
        return this.speechMetadata != null ? this.speechMetadata : UnifiedTtsAudioSpeechMetadata.NULL;
    }

    /**
     * 指定用于描述本段语音的元数据。
     *
     * @param speechMetadata 用于描述本段语音的元数据
     * @return 当前配置对象，便于继续设置其他选项
     */
    public Speech withSpeechMetadata(@Nullable UnifiedTtsAudioSpeechMetadata speechMetadata) {
        this.speechMetadata = speechMetadata;
        return this;
    }

    /**
     * 比较给定对象与当前对象是否相等。
     *
     * @param o 待比较对象
     * @return 对象相等时为 {@code true}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Speech that)) {
            return false;
        }

        return Objects.equals(this.audio.requestId(), that.audio.requestId()) && Objects.equals(this.speechMetadata, that.speechMetadata);
    }

    /**
     * 计算当前对象的哈希值。
     *
     * @return 基于当前对象参与比较的内容计算的哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(this.audio, this.speechMetadata);
    }

    /**
     * 生成当前对象的可读字符串表示。
     *
     * @return 当前对象的字符串表示
     */
    @Override
    public String toString() {
        return "Speech{" + "text=" + this.audio + ", speechMetadata=" + this.speechMetadata + '}';
    }

}