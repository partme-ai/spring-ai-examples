package io.github.partmeai.ollama.api;

import org.springframework.ai.chat.metadata.EmptyRateLimit;
import org.springframework.ai.chat.metadata.RateLimit;
import org.springframework.http.ResponseEntity;

/**
 * 将语音服务的响应头映射为 Spring AI 元数据。
 *
 * <p>从 HTTP 响应头读取上游限额字段，并将值转换成 Spring AI 可携带的元数据。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-28
 */
public class EmotiVoiceResponseHeaderExtractor {

    /**
     * 从响应头中读取上游提供的限额信息。
     *
     * @param response 上游服务返回的响应
     * @return 本次操作得到的 {@code RateLimit} 结果
     */
    public static RateLimit extractAiResponseHeaders(ResponseEntity<?> response) {
/*
        Long requestsLimit = getHeaderAsLong(response, REQUESTS_LIMIT_HEADER.getName());
        Long requestsRemaining = getHeaderAsLong(response, REQUESTS_REMAINING_HEADER.getName());
        Long tokensLimit = getHeaderAsLong(response, TOKENS_LIMIT_HEADER.getName());
        Long tokensRemaining = getHeaderAsLong(response, TOKENS_REMAINING_HEADER.getName());

        Duration requestsReset = getHeaderAsDuration(response, REQUESTS_RESET_HEADER.getName());
        Duration tokensReset = getHeaderAsDuration(response, TOKENS_RESET_HEADER.getName());*/

        return new EmptyRateLimit();
    }


}
