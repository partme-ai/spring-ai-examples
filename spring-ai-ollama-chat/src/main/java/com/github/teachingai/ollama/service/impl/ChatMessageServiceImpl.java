package com.github.partmeai.ollama.service.impl;

import com.github.partmeai.ollama.service.IChatMessageService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

@Service
public class ChatMessageServiceImpl implements IChatMessageService {
    private final ChatModel model;
    private final ChatClient conversations;

    public ChatMessageServiceImpl(ChatModel model, ChatMemory memory) {
        this.model = model;
        this.conversations = ChatClient.builder(model)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build()).build();
    }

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
