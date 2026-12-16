package com.github.partmeai.ollama.mcp;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class CalendarTools {
    @McpTool(name = "weekday", description = "Return the weekday of an ISO date, for example 2026-12-16")
    public String weekday(@McpToolParam(description = "Date in yyyy-MM-dd", required = true) String date) {
        return LocalDate.parse(date).getDayOfWeek().name();
    }
}
