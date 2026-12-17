package io.github.partmeai.ollama.service.impl;

import io.github.partmeai.ollama.service.IChatMessageService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

/**
 * 通过消息存储读写对话记录。
 *
 * <p>通过消息访问组件读写聊天记录，封装服务接口所需的持久化操作。
 *
 * @author luffy
 * @since 2025-05-29
 */
@Service
public class ChatMessageServiceImpl implements IChatMessageService {
    /**
     * 执行对话推理的模型。
     */
    private final ChatModel model;
    /**
     * 内存中按会话标识保存的对话状态。
     */
    private final ChatClient conversations;

    /**
     * 使用传入的参数初始化 {@code ChatMessageServiceImpl}。
     *
     * @param model  执行对话推理的模型
     * @param memory 保存对话消息的记忆组件
     */
    public ChatMessageServiceImpl(ChatModel model, ChatMemory memory) {
        this.model = model;
        this.conversations = ChatClient.builder(model)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build()).build();
    }

    /**
     * 执行模型请求并逐段返回生成的结果。
     *
     * @param prompt         用于指导模型处理本次输入的提示
     * @param conversationId 用于识别独立对话历史的标识
     * @return 按生成顺序发出的模型响应流
     */
    @Override
    public Flux<ChatResponse> stream(Prompt prompt, String conversationId) {
        if (!StringUtils.hasText(conversationId)) {
            return model.stream(prompt);
        }
        return conversations.prompt(prompt)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream().chatResponse();
    }
}
