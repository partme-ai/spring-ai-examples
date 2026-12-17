package io.github.partmeai.ollama.audio.speech;


import io.github.partmeai.ollama.metadata.audio.EmotiVoiceAudioSpeechResponseMetadata;
import org.springframework.ai.model.ModelResponse;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Creates a new instance of SpeechResponse with the given speech result.
 *
 * <p>供调用方读取已经合成的音频、音频文件信息或服务返回的元数据。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024.06.28
 */
public class SpeechResponse implements ModelResponse<Speech> {

    /**
     * 生成的语音内容。
     */
    private final Speech speech;

    /**
     * 语音响应附带的元数据。
     */
    private final EmotiVoiceAudioSpeechResponseMetadata speechResponseMetadata;

    /**
     * Creates a new instance of SpeechResponse with the given speech result.
     *
     * @param speech the speech result to be set in the SpeechResponse
     * @see Speech
     */
    public SpeechResponse(Speech speech) {
        this(speech, EmotiVoiceAudioSpeechResponseMetadata.NULL);
    }

    /**
     * Creates a new instance of SpeechResponse with the given speech result and speech
     * response metadata.
     *
     * @param speech                 the speech result to be set in the SpeechResponse
     * @param speechResponseMetadata the speech response metadata to be set in the
     *                               SpeechResponse
     * @see Speech
     * @see EmotiVoiceAudioSpeechResponseMetadata
     */
    public SpeechResponse(Speech speech, EmotiVoiceAudioSpeechResponseMetadata speechResponseMetadata) {
        this.speech = speech;
        this.speechResponseMetadata = speechResponseMetadata;
    }

    /**
     * 返回当前响应中的首项生成结果。
     *
     * @return 处理后返回的结果内容
     */
    @Override
    public Speech getResult() {
        return speech;
    }

    /**
     * 返回本次调用产生的所有结果。
     *
     * @return 本次处理得到的结果列表
     */
    @Override
    public List<Speech> getResults() {
        return Collections.singletonList(speech);
    }

    /**
     * 返回当前生成结果或响应附带的元数据。
     *
     * @return 当前结果或响应附带的元数据
     */
    @Override
    public EmotiVoiceAudioSpeechResponseMetadata getMetadata() {
        return speechResponseMetadata;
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
        if (!(o instanceof SpeechResponse that)) {
            return false;
        }
        return Objects.equals(speech, that.speech)
                && Objects.equals(speechResponseMetadata, that.speechResponseMetadata);
    }

    /**
     * 计算当前对象的哈希值。
     *
     * @return 基于当前对象参与比较的内容计算的哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(speech, speechResponseMetadata);
    }

}
