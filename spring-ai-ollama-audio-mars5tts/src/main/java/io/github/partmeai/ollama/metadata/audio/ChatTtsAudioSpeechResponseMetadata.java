package io.github.partmeai.ollama.metadata.audio;

import io.github.partmeai.ollama.api.ChatTtsAudioApi;
import org.springframework.ai.chat.metadata.EmptyRateLimit;
import org.springframework.ai.chat.metadata.RateLimit;
import org.springframework.ai.model.AbstractResponseMetadata;
import org.springframework.ai.model.ResponseMetadata;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;

/**
 * ChatTTS 语音合成响应元数据（基于 Spring AI 1.1.x {@link AbstractResponseMetadata}）。
 *
 * <p>将上游可用的调用信息保存在响应级别，供读取生成结果时一同访问。
 *
 * @author Ahmed Yousri
 * @since 2024-06-28
 */
public class ChatTtsAudioSpeechResponseMetadata extends AbstractResponseMetadata implements ResponseMetadata {

    /**
     * 用于格式化模型元数据的模板，初始值为 {@code "{ @type: %1$s, requestsLimit: %2$s }"}。
     */
    protected static final String AI_METADATA_STRING = "{ @type: %1$s, requestsLimit: %2$s }";

    /**
     * 缺省元数据或空值的共享实例。
     */
    public static final ChatTtsAudioSpeechResponseMetadata NULL = new ChatTtsAudioSpeechResponseMetadata() {
    };

    /**
     * 使用参数提供的数据创建 {@code ChatTtsAudioSpeechResponseMetadata}。
     *
     * @param result 处理后返回的结果内容
     * @return 查找或转换后的 {@code ChatTtsAudioSpeechResponseMetadata} 结果
     */
    public static ChatTtsAudioSpeechResponseMetadata from(ChatTtsAudioApi.SpeechResponse result) {
        Assert.notNull(result, "ChatTTS speech must not be null");
        return new ChatTtsAudioSpeechResponseMetadata();
    }

    /**
     * 使用参数提供的数据创建 {@code ChatTtsAudioSpeechResponseMetadata}。
     *
     * @param result 处理后返回的结果内容
     * @return 查找或转换后的 {@code ChatTtsAudioSpeechResponseMetadata} 结果
     */
    public static ChatTtsAudioSpeechResponseMetadata from(String result) {
        Assert.notNull(result, "ChatTTS speech must not be null");
        return new ChatTtsAudioSpeechResponseMetadata();
    }

    /**
     * 上游服务返回的限额和重置信息。
     */
    @Nullable
    private RateLimit rateLimit;

    /**
     * 构造 {@code ChatTtsAudioSpeechResponseMetadata} 实例。
     */
    public ChatTtsAudioSpeechResponseMetadata() {
        this(null);
    }

    /**
     * 使用传入的参数初始化 {@code ChatTtsAudioSpeechResponseMetadata}。
     *
     * @param rateLimit 上游服务返回的限额和重置信息
     */
    public ChatTtsAudioSpeechResponseMetadata(@Nullable RateLimit rateLimit) {
        this.rateLimit = rateLimit;
    }

    /**
     * 取得上游服务返回的限额和重置信息。
     *
     * @return 上游服务返回的限额和重置信息
     */
    @Nullable
    public RateLimit getRateLimit() {
        RateLimit rateLimit = this.rateLimit;
        return rateLimit != null ? rateLimit : new EmptyRateLimit();
    }

    /**
     * 指定上游服务返回的限额和重置信息。
     *
     * @param rateLimit 上游服务返回的限额和重置信息
     * @return 当前配置对象，便于继续设置其他选项
     */
    public ChatTtsAudioSpeechResponseMetadata withRateLimit(RateLimit rateLimit) {
        this.rateLimit = rateLimit;
        return this;
    }

    /**
     * 生成当前对象的可读字符串表示。
     *
     * @return 当前对象的字符串表示
     */
    @Override
    public String toString() {
        return AI_METADATA_STRING.formatted(getClass().getName(), getRateLimit());
    }
}
