package io.github.partmeai.ollama.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.ZonedDateTime;

/**
 * 每次请求创建一个实例，调用记录不会跨会话共享。
 *
 * <p>按当前上下文时区取得日期时间，并记录工具是否被调用，供调用示例或测试核对。
 *
 * @author luffy
 * @since 2025-08-08
 */
public class DateTimeTools {
    /**
     * 记录桩对象是否被调用的标志。
     */
    private boolean called;

    /**
     * 读取当前 Locale 上下文的时区，取得当地日期时间并记录工具已被调用。
     *
     * @return 使用 ISO-8601 表示的当前日期时间
     */
    @Tool(description = "Return the current date and time as an ISO-8601 timestamp", returnDirect = true)
    public String getCurrentDateTime() {
        called = true;
        return ZonedDateTime.now(LocaleContextHolder.getTimeZone().toZoneId()).toString();
    }

    /**
     * 检查该日期时间工具是否已经被调用。
     *
     * @return 已收到调用时为 {@code true}
     */
    public boolean wasCalled() {
        return called;
    }
}
