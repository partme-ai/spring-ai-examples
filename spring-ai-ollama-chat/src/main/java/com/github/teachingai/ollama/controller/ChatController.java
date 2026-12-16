package com.github.partmeai.ollama.controller;

import com.github.partmeai.ollama.mapper.ChatMessageMapper;
import com.github.partmeai.ollama.request.ApiRequest;
import com.github.partmeai.ollama.service.IChatMessageService;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Objects;

@RestController
public class ChatController {
    private final IChatMessageService service;

    public ChatController(IChatMessageService service) {
        this.service = service;
    }

    @PostMapping("/v1/chat/completions")
    public Flux<ChatResponse> chatCompletions(@RequestBody ApiRequest.ChatCompletionRequest request,
            @RequestHeader(value = "X-Conversation-Id", required = false) String conversationId) {
        if (CollectionUtils.isEmpty(request.messages())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "messages 不能为空");
        }
        List<Message> messages = request.messages().stream().map(ChatMessageMapper::toMessage).toList();
        OllamaChatOptions.Builder options = OllamaChatOptions.builder();
        if (StringUtils.hasText(request.model())) {
            options.model(request.model());
        }
        if (Objects.nonNull(request.temperature())) {
            options.temperature(request.temperature());
        }
        if (Objects.nonNull(request.topP())) {
            options.topP(request.topP());
        }
        return service.stream(new Prompt(messages, options.build()), conversationId);
    }
}
