package io.github.partmeai.ollama.api.common;

/**
 * Non HTTP Error related exceptions
 *
 * <p>携带 Ollama 接口失败的信息或原始异常，由上游调用和错误处理代码传播。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-28
 */
public class OllamaApiException extends RuntimeException {

    /**
     * 使用传入的参数初始化 {@code OllamaApiException}。
     *
     * @param message 提交给当前处理流程的消息
     */
    public OllamaApiException(String message) {
        super(message);
    }

    /**
     * 使用传入的参数初始化 {@code OllamaApiException}。
     *
     * @param message 提交给当前处理流程的消息
     * @param cause   导致当前异常的原始原因
     */
    public OllamaApiException(String message, Throwable cause) {
        super(message, cause);
    }

}
