package io.github.partmeai.ollama.controller;

import io.github.partmeai.ollama.config.ReReadingAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * 文本生成：同步（GET/POST）与流式（GET）。基于 OllamaChatModel。
 *
 * <p>将 HTTP 文本输入转换成对话模型请求，分别处理普通生成和流式生成。
 *
 * @author luffy
 * @since 2025-09-11
 */
@RestController
public class GenerationController {

    /**
     * 执行对话或文本生成的 Spring AI 模型。
     */
    private final OllamaChatModel chatModel;

    /**
     * 使用传入的参数初始化 {@code GenerationController}。
     *
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     */
    public GenerationController(OllamaChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * JSON 请求体，便于与文档及前端 POST 调用对齐。
     *
     * @param body 用户输入文本
     * @return 本次操作得到的 {@code Map<String, Object>} 结果
     */
    @PostMapping(value = "/ai/generate", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "文本生成（JSON）")
    public Map<String, Object> generatePost(@Valid @RequestBody GenerationBody body) {
        return doGenerate(body.message());
    }

    /**
     * 调用对话模型生成文本。对应路径片段为 {@code /ai/generate}。
     *
     * @param message 提交给当前处理流程的消息，未传入时使用 {@code "你好！"}
     * @return 本次操作得到的 {@code Map<String, Object>} 结果
     */
    @GetMapping("/ai/generate")
    @Operation(summary = "文本生成（Query）")
    public Map<String, Object> generate(@RequestParam(value = "message", defaultValue = "你好！") String message) {
        return doGenerate(message);
    }

    /**
     * 基于原输入构造重新阅读的提示。对应路径片段为 {@code /ai/reread}。
     *
     * @param message 提交给当前处理流程的消息
     * @return 本次操作得到的 {@code String} 结果
     */
    @GetMapping("/ai/reread")
    public String reread(@RequestParam String message) {
        return ChatClient.create(chatModel).prompt().messages(new UserMessage(message))
                .advisors(new ReReadingAdvisor()).call().content();
    }

    /**
     * 组装上游语音请求并处理返回的合成结果。
     *
     * @param message 提交给当前处理流程的消息
     * @return 本次操作得到的 {@code Map<String, Object>} 结果
     */
    private Map<String, Object> doGenerate(String message) {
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

    /**
     * POST /ai/generate 的请求体。
     *
     * <p>为文本生成 POST 入口携带消息内容，由控制器读取并传入对话模型。
     *
     * @param message 提示内容
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2026-04-05
     */
    public record GenerationBody(@NotBlank String message) {
    }

    /**
     * 调用对话模型并流式返回生成内容。对应路径片段为 {@code /ai/generateStream}。
     *
     * @param message 提交给当前处理流程的消息，未传入时使用 {@code "Tell me a joke"}
     * @return 按生成顺序发出的模型响应流
     */
    @GetMapping(value = "/ai/generateStream", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return this.chatModel.stream(message);
    }

}
