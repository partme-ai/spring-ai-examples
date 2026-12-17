package io.github.partmeai.vertexai.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 将 SQL 生成异常映射为 HTTP 错误响应。
 *
 * <p>捕获自然语言转 SQL 的业务异常并转换为 HTTP 问题详情，供客户端区分查询失败。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
@RestControllerAdvice
public class SqlGenerationExceptionHandler {

    /**
     * 根据请求状态执行当前处理入口。
     *
     * @param ex 当前捕获的异常
     * @return 本次操作得到的 {@code ProblemDetail} 结果
     */
    @ExceptionHandler(SqlGenerationException.class)
    public ProblemDetail handle(SqlGenerationException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.EXPECTATION_FAILED, ex.getMessage());
    }

}
