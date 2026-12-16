package com.github.partmeai.ollama.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.ZonedDateTime;

/** 每次请求创建一个实例，调用记录不会跨会话共享。 */
public class DateTimeTools {
    private boolean called;

    @Tool(description = "Return the current date and time as an ISO-8601 timestamp", returnDirect = true)
    public String getCurrentDateTime() {
        called = true;
        return ZonedDateTime.now(LocaleContextHolder.getTimeZone().toZoneId()).toString();
    }

    public boolean wasCalled() {
        return called;
    }
}
