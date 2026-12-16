package com.github.partmeai.ollama.service;

import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;

public interface IChatMessageService {
    /** 未指定会话时只使用本次请求携带的消息。 */
    Flux<ChatResponse> stream(Prompt prompt, String conversationId);
}
