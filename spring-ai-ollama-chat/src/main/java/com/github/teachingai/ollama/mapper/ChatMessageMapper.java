package com.github.partmeai.ollama.mapper;

import com.github.partmeai.ollama.request.ApiRequest;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

/** 将 HTTP 接口的角色和消息内容映射为 Spring AI 消息。 */
public final class ChatMessageMapper {
    private ChatMessageMapper() {
    }

    public static Message toMessage(ApiRequest.ChatCompletionMessage message) {
        if (Objects.isNull(message) || Objects.isNull(message.role()) || !StringUtils.hasText(message.content())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请提供消息角色与内容");
        }
        return switch (message.role()) {
            case ASSISTANT -> new AssistantMessage(message.content());
            case SYSTEM -> new SystemMessage(message.content());
            case USER -> new UserMessage(message.content());
        };
    }
}
