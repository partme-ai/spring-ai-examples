package io.github.partmeai.ollama.metadata.audio;


import io.github.partmeai.ollama.api.EmotiVoiceAudioApi;
import org.springframework.ai.chat.metadata.EmptyRateLimit;
import org.springframework.ai.chat.metadata.RateLimit;
import org.springframework.ai.model.AbstractResponseMetadata;
import org.springframework.ai.model.ResponseMetadata;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;

/**
 * Audio speech metadata implementation for {@literal OpenAI}.
 *
 * <p>将上游可用的调用信息保存在响应级别，供读取生成结果时一同访问。
 *
 * @author Ahmed Yousri
 * @since 2024-06-30
 * @see RateLimit
 */
public class EmotiVoiceAudioSpeechResponseMetadata extends AbstractResponseMetadata implements ResponseMetadata {

    /**
     * 用于格式化模型元数据的模板，初始值为 {@code "{ @type: %1$s, requestsLimit: %2$s }"}。
     */
    protected static final String AI_METADATA_STRING = "{ @type: %1$s, requestsLimit: %2$s }";

    /**
     * 缺省元数据或空值的共享实例。
     */
    public static final EmotiVoiceAudioSpeechResponseMetadata NULL = new EmotiVoiceAudioSpeechResponseMetadata() {
    };

    /**
     * 使用参数提供的数据创建 {@code EmotiVoiceAudioSpeechResponseMetadata}。
     *
     * @param result 处理后返回的结果内容
     * @return 查找或转换后的 {@code EmotiVoiceAudioSpeechResponseMetadata} 结果
     */
    public static EmotiVoiceAudioSpeechResponseMetadata from(EmotiVoiceAudioApi.StructuredResponse result) {
        Assert.notNull(result, "ChatTTS speech must not be null");
        EmotiVoiceAudioSpeechResponseMetadata speechResponseMetadata = new EmotiVoiceAudioSpeechResponseMetadata();
        return speechResponseMetadata;
    }

    /**
     * 使用参数提供的数据创建 {@code EmotiVoiceAudioSpeechResponseMetadata}。
     *
     * @param result 处理后返回的结果内容
     * @return 查找或转换后的 {@code EmotiVoiceAudioSpeechResponseMetadata} 结果
     */
    public static EmotiVoiceAudioSpeechResponseMetadata from(String result) {
        Assert.notNull(result, "ChatTTS speech must not be null");
        EmotiVoiceAudioSpeechResponseMetadata speechResponseMetadata = new EmotiVoiceAudioSpeechResponseMetadata();
        return speechResponseMetadata;
    }

    /**
     * 上游服务返回的限额和重置信息。
     */
    @Nullable
    private RateLimit rateLimit;

    /**
     * 构造 {@code EmotiVoiceAudioSpeechResponseMetadata} 实例。
     */
    public EmotiVoiceAudioSpeechResponseMetadata() {
        this(null);
    }

    /**
     * 使用传入的参数初始化 {@code EmotiVoiceAudioSpeechResponseMetadata}。
     *
     * @param rateLimit 上游服务返回的限额和重置信息
     */
    public EmotiVoiceAudioSpeechResponseMetadata(@Nullable RateLimit rateLimit) {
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
    public EmotiVoiceAudioSpeechResponseMetadata withRateLimit(RateLimit rateLimit) {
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
