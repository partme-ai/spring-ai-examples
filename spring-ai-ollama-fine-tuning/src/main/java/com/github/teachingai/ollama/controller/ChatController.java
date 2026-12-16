package com.github.partmeai.ollama.controller;

import com.github.partmeai.ollama.request.ApiRequest;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class ChatController {

    private final OllamaChatModel chatModel;

    @Autowired
    public ChatController(OllamaChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/v1/generate")
    public Map generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", chatModel.call(message));
    }

    @GetMapping("/v1/prompt")
    public List<Generation> prompt(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        PromptTemplate promptTemplate = new PromptTemplate("{message}");
        Prompt prompt = promptTemplate.create(Map.of("message", message));
        return chatModel.call(prompt).getResults();
    }

    @PostMapping("/v1/chat/completions")
    public Flux<ChatResponse> chatCompletions(@RequestBody ApiRequest.ChatCompletionRequest chatRequest) {

        // 从应用配置复制选项，防止未传 model 时被 Ollama 构建器默认的 mistral 覆盖。
        OllamaChatOptions.Builder optBuilder = chatModel.getOptions().mutate();
        if (StringUtils.hasText(chatRequest.model())) {
            optBuilder.model(chatRequest.model());
        }
        if (Objects.nonNull(chatRequest.temperature())) {
            optBuilder.temperature(chatRequest.temperature().doubleValue());
        }
        if (Objects.nonNull(chatRequest.topP())) {
            optBuilder.topP(chatRequest.topP().doubleValue());
        }
        ChatOptions modelOptions = optBuilder.build();

        List<Message> messages = chatRequest.messages().stream().map(msg -> {
            switch (msg.role()) {
                case ASSISTANT:
                    return new AssistantMessage(msg.content());
                case SYSTEM:
                    return new SystemMessage(msg.content());
                default:
                    return new UserMessage(msg.content());
            }
        }).collect(Collectors.toList());

        Prompt prompt = new Prompt(messages, modelOptions);
        return chatModel.stream(prompt);
    }

}
