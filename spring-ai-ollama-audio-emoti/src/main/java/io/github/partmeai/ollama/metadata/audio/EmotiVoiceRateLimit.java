package io.github.partmeai.ollama.metadata.audio;

import org.springframework.ai.chat.metadata.RateLimit;

import java.time.Duration;

/**
 * 保存语音服务的请求与 token 限额和重置时间。
 *
 * <p>集中保存请求数与 token 数的额度、剩余额度和重置间隔，供语音调用方读取服务端限制。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-30
 */
public class EmotiVoiceRateLimit implements RateLimit {

    /**
     * 元数据中表达限流信息的格式字符串。
     */
    private static final String RATE_LIMIT_STRING = "{ @type: %1$s, requestsLimit: %2$s, requestsRemaining: %3$s, requestsReset: %4$s, tokensLimit: %5$s; tokensRemaining: %6$s; tokensReset: %7$s }";

    /**
     * 当前限流窗口允许的请求数。
     */
    private final Long requestsLimit;

    /**
     * 当前限流窗口剩余的请求数。
     */
    private final Long requestsRemaining;

    /**
     * 当前限流窗口允许的 token 数。
     */
    private final Long tokensLimit;

    /**
     * 当前限流窗口剩余的 token 数。
     */
    private final Long tokensRemaining;

    /**
     * 请求配额重置时间。
     */
    private final Duration requestsReset;

    /**
     * token 配额重置时间。
     */
    private final Duration tokensReset;

    /**
     * 使用传入的参数初始化 {@code EmotiVoiceRateLimit}。
     *
     * @param requestsLimit     当前限流窗口允许的请求数
     * @param requestsRemaining 当前限流窗口剩余的请求数
     * @param requestsReset     请求配额重置时间
     * @param tokensLimit       当前限流窗口允许的 token 数
     * @param tokensRemaining   当前限流窗口剩余的 token 数
     * @param tokensReset       token 配额重置时间
     */
    public EmotiVoiceRateLimit(Long requestsLimit, Long requestsRemaining, Duration requestsReset, Long tokensLimit,
                               Long tokensRemaining, Duration tokensReset) {

        this.requestsLimit = requestsLimit;
        this.requestsRemaining = requestsRemaining;
        this.requestsReset = requestsReset;
        this.tokensLimit = tokensLimit;
        this.tokensRemaining = tokensRemaining;
        this.tokensReset = tokensReset;
    }

    /**
     * 取得当前限流窗口允许的请求数。
     *
     * @return 当前限流窗口允许的请求数
     */
    @Override
    public Long getRequestsLimit() {
        return this.requestsLimit;
    }

    /**
     * 取得当前限流窗口允许的 token 数。
     *
     * @return 当前限流窗口允许的 token 数
     */
    @Override
    public Long getTokensLimit() {
        return this.tokensLimit;
    }

    /**
     * 取得当前限流窗口剩余的请求数。
     *
     * @return 当前限流窗口剩余的请求数
     */
    @Override
    public Long getRequestsRemaining() {
        return this.requestsRemaining;
    }

    /**
     * 取得当前限流窗口剩余的 token 数。
     *
     * @return 当前限流窗口剩余的 token 数
     */
    @Override
    public Long getTokensRemaining() {
        return this.tokensRemaining;
    }

    /**
     * 取得请求配额重置时间。
     *
     * @return 请求配额重置时间
     */
    @Override
    public Duration getRequestsReset() {
        return this.requestsReset;
    }

    /**
     * 取得token 配额重置时间。
     *
     * @return token 配额重置时间
     */
    @Override
    public Duration getTokensReset() {
        return this.tokensReset;
    }

    /**
     * 生成当前对象的可读字符串表示。
     *
     * @return 当前对象的字符串表示
     */
    @Override
    public String toString() {
        return RATE_LIMIT_STRING.formatted(getClass().getName(), getRequestsLimit(), getRequestsRemaining(),
                getRequestsReset(), getTokensLimit(), getTokensRemaining(), getTokensReset());
    }
}
