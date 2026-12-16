package com.github.partmeai.ollama.controller;

import com.github.partmeai.examples.media.ImageInput;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ChatController {

    private final OllamaChatModel chatModel;

    @Autowired
    public ChatController(OllamaChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/v1/generate")
    public Map<String, Object> generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        try {
            String response = chatModel.call(message);
            return Map.of(
                "success", true,
                "generation", response,
                "message", "Generated successfully"
            );
        } catch (Exception e) {
            return Map.of(
                "success", false,
                "error", e.getMessage(),
                "message", "Generation failed"
            );
        }
    }


    @PostMapping("/v1/vision")
    public Map<String, String> describe(@RequestBody ImageRequest request) {
        String text = StringUtils.hasText(request.prompt()) ? request.prompt() : "请详细描述这张图片";
        UserMessage message;
        try {
            message = UserMessage.builder().text(text).media(ImageInput.decode(request.imageBase64())).build();
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "无效的 JPEG 或 PNG 图片");
        }
        return Map.of("generation", chatModel.call(new Prompt(message)).getResult().getOutput().getText());
    }

    public record ImageRequest(String imageBase64, String prompt) {}
}
