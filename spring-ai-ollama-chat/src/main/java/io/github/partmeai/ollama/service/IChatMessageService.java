package io.github.partmeai.ollama.service;

import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;

/**
 * 定义对话消息的服务接口。
 *
 * <p>集中定义聊天模块读写或处理消息的契约，供控制器与消息存储实现之间调用。
 *
 * @author luffy
 * @since 2025-05-29
 */
public interface IChatMessageService {
    /**
     * 未指定会话时只使用本次请求携带的消息。
     *
     * @param prompt         用于指导模型处理本次输入的提示
     * @param conversationId 用于识别独立对话历史的标识
     * @return 按生成顺序发出的模型响应流
     */
    Flux<ChatResponse> stream(Prompt prompt, String conversationId);
}
