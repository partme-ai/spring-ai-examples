package io.github.partmeai.ollama.mcp;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 提供供模型或 MCP 客户端调用的日期工具。
 *
 * <p>把日期相关操作注册成可由 Spring AI 或 MCP 调用的工具。
 *
 * @author loong10k
 * @since 2026-12-16
 */
@Component
public class CalendarTools {
    /**
     * 根据日期获取对应的星期。
     *
     * @param date 待计算的日期
     * @return 本次操作得到的 {@code String} 结果
     */
    @McpTool(name = "weekday", description = "Return the weekday of an ISO date, for example 2026-12-16")
    public String weekday(@McpToolParam(description = "Date in yyyy-MM-dd", required = true) String date) {
        return LocalDate.parse(date).getDayOfWeek().name();
    }
}
