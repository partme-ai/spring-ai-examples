package com.github.partmeai.ollama;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.util.StringUtils;
import java.time.Duration;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import reactor.core.publisher.Flux;

public class OllamaGenerationTest {

   private OllamaChatModel chatModel;

    @BeforeEach
    public void setUp() {
        /*
         * deepseek-r1:8b ：https://ollama.com/library/deepseek-r1
         * qwen3:8b ：https://ollama.com/library/qwen8
         * gemma3:4b ：https://ollama.com/library/gemma3
         */
        OllamaApi ollamaApi = OllamaApi.builder()
                .baseUrl(System.getenv().getOrDefault("OLLAMA_BASE_URL", "http://localhost:11434")).build();
        OllamaChatOptions ollamaOptions = OllamaChatOptions.builder()
                .model(System.getenv().getOrDefault("OLLAMA_CHAT_MODEL", "qwen3:0.6b"))
                .temperature(0.9d).build();
        chatModel = OllamaChatModel.builder()
                .ollamaApi(ollamaApi)
                .options(ollamaOptions).build();
    }

    @Test
    public void testAsync() {
        Prompt prompt = new Prompt("给我讲个关于【龟兔赛跑】的故事！");
        Flux<ChatResponse> flux = chatModel.stream(prompt);
        String answer = flux.map(response -> response.getResult().getOutput().getText())
                .collect(Collectors.joining()).block(Duration.ofSeconds(120));
        assertTrue(StringUtils.hasText(answer));
    }

    @Test
    public void testSync() {
        assertTrue(StringUtils.hasText(chatModel.call("给我推荐一本儿童读物！")));
    }
}
