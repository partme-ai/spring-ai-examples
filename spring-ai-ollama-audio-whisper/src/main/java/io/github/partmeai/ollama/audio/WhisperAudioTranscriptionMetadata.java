package io.github.partmeai.ollama.audio;

import org.springframework.ai.model.ResultMetadata;

/**
 * 定义语音结果随附的元数据。
 *
 * <p>定义合成或转录结果可随正文提供的信息，供语音响应对象与调用方使用。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-28
 */
public interface WhisperAudioTranscriptionMetadata extends ResultMetadata {

    /**
     * 缺省元数据或空值的共享实例。
     */
    WhisperAudioTranscriptionMetadata NULL = WhisperAudioTranscriptionMetadata.create();

    /**
     * Factory method used to construct a new {@link WhisperAudioTranscriptionMetadata}
     *
     * @return a new {@link WhisperAudioTranscriptionMetadata}
     */
    static WhisperAudioTranscriptionMetadata create() {
        return new WhisperAudioTranscriptionMetadata() {
        };
    }

}
