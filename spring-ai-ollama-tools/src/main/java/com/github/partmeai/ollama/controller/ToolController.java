package com.github.partmeai.ollama.controller;

import com.github.partmeai.ollama.tools.DateTimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ToolController {
    private final ChatClient chat;

    public ToolController(ChatClient.Builder builder) {
        this.chat = builder.build();
    }

    @GetMapping("/ai/tools")
    public Result time(@RequestParam(defaultValue = "Call getCurrentDateTime to get the current time.") String question) {
        DateTimeTools tools = new DateTimeTools();
        String answer = chat.prompt().system("Always use getCurrentDateTime for date and time questions.")
                .messages(new UserMessage(question)).tools(tools).call().content();
        return new Result(tools.wasCalled(), answer);
    }

    public record Result(boolean toolCalled, String answer) {}
}
