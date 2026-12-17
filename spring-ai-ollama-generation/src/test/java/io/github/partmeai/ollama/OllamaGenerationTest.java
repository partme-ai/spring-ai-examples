package io.github.partmeai.ollama;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 演示或验证本地模型的对话生成调用。
 *
 * <p>以独立请求验证模型调用及返回内容，区分同步调用、流式生成或工具选择等路径。
 *
 * @author luffy
 * @since 2025-09-21
 */
public class OllamaGenerationTest {

    /**
     * 执行对话或文本生成的 Spring AI 模型。
     */
    private OllamaChatModel chatModel;

    /**
     * 准备当前测试用例需要的依赖和测试数据。
     */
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

    /**
     * 验证或演示模型的异步响应。
     */
    @Test
    public void testAsync() {
        Prompt prompt = new Prompt("给我讲个关于【龟兔赛跑】的故事！");
        Flux<ChatResponse> flux = chatModel.stream(prompt);
        String answer = flux.map(response -> response.getResult().getOutput().getText())
                .collect(Collectors.joining()).block(Duration.ofSeconds(120));
        assertTrue(StringUtils.hasText(answer));
    }

    /**
     * 验证或演示模型的同步响应。
     */
    @Test
    public void testSync() {
        assertTrue(StringUtils.hasText(chatModel.call("给我推荐一本儿童读物！")));
    }
}
