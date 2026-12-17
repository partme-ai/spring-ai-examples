package io.github.partmeai.ollama.audio;


import io.github.partmeai.ollama.api.ChatTtsAudioApi;
import org.springframework.ai.chat.metadata.RateLimit;
import org.springframework.ai.model.AbstractResponseMetadata;
import org.springframework.ai.model.ResponseMetadata;
import org.springframework.util.Assert;

/**
 * Audio transcription metadata implementation for {@literal OpenAI}.
 *
 * <p>将上游可用的调用信息保存在响应级别，供读取生成结果时一同访问。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @see RateLimit
 * @since 0.8.1
 */
public class WhisperAudioTranscriptionResponseMetadata extends AbstractResponseMetadata implements ResponseMetadata {

    /**
     * 用于格式化模型元数据的模板，初始值为 {@code "{ @type: %1$s, rateLimit: %4$s }"}。
     */
    protected static final String AI_METADATA_STRING = "{ @type: %1$s, rateLimit: %4$s }";

    /**
     * 缺省元数据或空值的共享实例。
     */
    public static final WhisperAudioTranscriptionResponseMetadata NULL = new WhisperAudioTranscriptionResponseMetadata() {
    };

    /**
     * 使用参数提供的数据创建 {@code WhisperAudioTranscriptionResponseMetadata}。
     *
     * @param result 处理后返回的结果内容
     * @return 查找或转换后的 {@code WhisperAudioTranscriptionResponseMetadata} 结果
     */
    public static WhisperAudioTranscriptionResponseMetadata from(ChatTtsAudioApi.StructuredResponse result) {
        Assert.notNull(result, "ChatTTS Transcription must not be null");
        WhisperAudioTranscriptionResponseMetadata transcriptionResponseMetadata = new WhisperAudioTranscriptionResponseMetadata();
        return transcriptionResponseMetadata;
    }

    /**
     * 使用参数提供的数据创建 {@code WhisperAudioTranscriptionResponseMetadata}。
     *
     * @param result 处理后返回的结果内容
     * @return 查找或转换后的 {@code WhisperAudioTranscriptionResponseMetadata} 结果
     */
    public static WhisperAudioTranscriptionResponseMetadata from(String result) {
        Assert.notNull(result, "ChatTTS Transcription must not be null");
        WhisperAudioTranscriptionResponseMetadata transcriptionResponseMetadata = new WhisperAudioTranscriptionResponseMetadata();
        return transcriptionResponseMetadata;
    }

    /**
     * 构造 {@code WhisperAudioTranscriptionResponseMetadata} 实例。
     */
    protected WhisperAudioTranscriptionResponseMetadata() {

    }

}
