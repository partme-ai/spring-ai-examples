package io.github.partmeai.ollama.audio.transcription;


import org.springframework.ai.model.ModelResult;
import org.springframework.lang.Nullable;

import java.util.Objects;

/**
 * Represents a response returned by the AI.
 *
 * <p>承载一次语音识别的文本输出和可用元数据，供调用方从完整响应中取出转录内容。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-28
 */
public class AudioTranscription implements ModelResult<String> {

    /**
     * 待处理的文本内容。
     */
    private String text;

    /**
     * 语音识别结果附带的元数据。
     */
    private AudioTranscriptionMetadata transcriptionMetadata;

    /**
     * 使用传入的参数初始化 {@code AudioTranscription}。
     *
     * @param text 待处理的文本内容
     */
    public AudioTranscription(String text) {
        this.text = text;
    }

    /**
     * 取得生成或转换后的输出。
     *
     * @return 生成或转换后的输出
     */
    @Override
    public String getOutput() {
        return this.text;
    }

    /**
     * 返回当前生成结果或响应附带的元数据。
     *
     * @return 当前结果或响应附带的元数据
     */
    @Override
    public AudioTranscriptionMetadata getMetadata() {
        return transcriptionMetadata != null ? transcriptionMetadata : AudioTranscriptionMetadata.NULL;
    }

    /**
     * 指定语音识别结果附带的元数据。
     *
     * @param transcriptionMetadata 语音识别结果附带的元数据
     * @return 当前配置对象，便于继续设置其他选项
     */
    public AudioTranscription withTranscriptionMetadata(
            @Nullable AudioTranscriptionMetadata transcriptionMetadata) {
        this.transcriptionMetadata = transcriptionMetadata;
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
        if (!(o instanceof AudioTranscription that)) {
            return false;
        }
        return Objects.equals(text, that.text) && Objects.equals(transcriptionMetadata, that.transcriptionMetadata);
    }

    /**
     * 计算当前对象的哈希值。
     *
     * @return 基于当前对象参与比较的内容计算的哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(text, transcriptionMetadata);
    }

    /**
     * 生成当前对象的可读字符串表示。
     *
     * @return 当前对象的字符串表示
     */
    @Override
    public String toString() {
        return "Transcript{" + "text=" + text + ", transcriptionMetadata=" + transcriptionMetadata + '}';
    }

}
