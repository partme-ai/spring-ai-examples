package io.github.partmeai.ollama.mapper;

import io.github.partmeai.ollama.request.ApiRequest;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

/**
 * 将 HTTP 接口的角色和消息内容映射为 Spring AI 消息。
 *
 * <p>读取协议 DTO 的消息角色和正文，并生成 Spring AI 对话调用接受的消息对象。
 *
 * @author luffy
 * @since 2025-05-29
 */
public final class ChatMessageMapper {
    /**
     * 构造 {@code ChatMessageMapper} 实例，供当前类内部使用。
     */
    private ChatMessageMapper() {
    }

    /**
     * 将当前消息数据转换为模型调用使用的 Spring AI 消息。
     *
     * @param message 提交给当前处理流程的消息
     * @return 供 Spring AI 调用使用的消息
     */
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
