package com.github.partmeai.deepseek.controller;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
public class CodeGenerateController {

    private final DeepSeekChatModel chatModel;
    private final String reasoner;

    public CodeGenerateController(DeepSeekChatModel chatModel,
            @Value("${DEEPSEEK_REASONER_MODEL:deepseek-v4-pro}") String reasoner) {
        this.reasoner = reasoner;
        this.chatModel = chatModel;
    }

    @GetMapping("/ai/generatePythonCode")
    public String generate(@RequestParam(value = "message", defaultValue = "Please write quick sort code") String message) {
        UserMessage userMessage = new UserMessage("仅输出 Python 源码，不要 Markdown 围栏。\n" + message);
        Prompt prompt = new Prompt(List.of(userMessage), ChatOptions.builder()
                .stopSequences(List.of("```")).build());
        ChatResponse response = chatModel.call(prompt);
        return response.getResult().getOutput().getText();
    }

    @GetMapping("/ai/reasoner")
    public Map<String, Object> deepSeekReasonerExample() {
        DeepSeekChatOptions promptOptions = DeepSeekChatOptions.builder()
                .model(reasoner)
                .build();
        Prompt prompt = new Prompt("9.11 and 9.8, which is greater?", promptOptions);
        ChatResponse response = chatModel.call(prompt);

        AssistantMessage deepSeekAssistantMessage = response.getResult().getOutput();
        String reasoningContent = deepSeekAssistantMessage.getReasoning().stream()
                .map(part -> part.text()).collect(Collectors.joining());
        String text = deepSeekAssistantMessage.getText();
        return Map.of(
                "success", true,
                "reasoning", Objects.toString(reasoningContent, ""),
                "generation", text,
                "message", "Generated successfully"
        );
    }

    @GetMapping("/ai/reasoner/multi-round")
    public String deepSeekReasonerMultiRoundExample() {
        List<Message> messages = new ArrayList<>();
        messages.add(new UserMessage("9.11 and 9.8, which is greater?"));
        DeepSeekChatOptions promptOptions = DeepSeekChatOptions.builder()
                .model(reasoner)
                .build();

        Prompt prompt = new Prompt(messages, promptOptions);
        ChatResponse response = chatModel.call(prompt);

        String text = response.getResult().getOutput().getText();

        messages.add(new AssistantMessage(Objects.requireNonNull(text)));
        messages.add(new UserMessage("How many Rs are there in the word 'strawberry'?"));
        Prompt prompt2 = new Prompt(messages, promptOptions);
        ChatResponse response2 = chatModel.call(prompt2);

        return response2.getResult().getOutput().getText();
    }

}