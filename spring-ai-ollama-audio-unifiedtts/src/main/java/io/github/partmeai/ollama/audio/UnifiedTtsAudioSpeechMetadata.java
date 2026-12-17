package io.github.partmeai.ollama.audio;


import org.springframework.ai.model.ResultMetadata;

/**
 * 定义语音结果随附的元数据。
 *
 * <p>定义合成或转录结果可随正文提供的信息，供语音响应对象与调用方使用。
 *
 * @author hiwepy@gmail.com
 * @since 2025-10-19
 */
public interface UnifiedTtsAudioSpeechMetadata extends ResultMetadata {

    /**
     * 缺省元数据或空值的共享实例。
     */
    UnifiedTtsAudioSpeechMetadata NULL = UnifiedTtsAudioSpeechMetadata.create();

    /**
     * Factory method used to construct a new {@link UnifiedTtsAudioSpeechMetadata}
     *
     * @return a new {@link UnifiedTtsAudioSpeechMetadata}
     */
    static UnifiedTtsAudioSpeechMetadata create() {
        return new UnifiedTtsAudioSpeechMetadata() {
        };
    }

}
