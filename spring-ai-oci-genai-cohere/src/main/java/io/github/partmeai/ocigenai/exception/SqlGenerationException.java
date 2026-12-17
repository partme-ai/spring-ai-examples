package io.github.partmeai.ocigenai.exception;

/**
 * 表示从自然语言生成或校验 SQL 时出现的失败。
 *
 * <p>调用方可用此异常区分 SQL 生成或校验失败，并由异常处理器生成对外错误响应。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
public class SqlGenerationException extends RuntimeException {
    /**
     * 使用传入的参数初始化 {@code SqlGenerationException}。
     *
     * @param response 上游服务返回的响应
     */
    public SqlGenerationException(String response) {
        super(response);
    }
}
