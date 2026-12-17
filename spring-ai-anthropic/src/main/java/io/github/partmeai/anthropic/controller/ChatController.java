package io.github.partmeai.anthropic.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * 提供 Anthropic 对话请求接口，包括 {@code /ai/generate}。
 *
 * <p>对话入口可以接收文本后通过对话模型同步生成，也可以把模型响应作为流返回。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
@RestController
public class ChatController {

    /**
     * 执行对话或文本生成的 Spring AI 模型。
     */
    private final AnthropicChatModel chatModel;

    /**
     * 使用传入的参数初始化 {@code ChatController}。
     *
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     */
    @Autowired
    public ChatController(AnthropicChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * 调用对话模型生成文本。对应路径片段为 {@code /ai/generate}。
     *
     * @param message 提交给当前处理流程的消息，未传入时使用 {@code "你好！"}
     * @return 包含 {@code generation} 的生成响应，调用失败时包含错误信息
     */
    @GetMapping("/ai/generate")
    @Operation(summary = "文本生成")
    public Map<String, Object> generate(@RequestParam(value = "message", defaultValue = "你好！") String message) {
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
     * 调用对话模型并流式返回生成内容。对应路径片段为 {@code /ai/generateStream}。
     *
     * @param message 提交给当前处理流程的消息，未传入时使用 {@code "Tell me a joke"}
     * @return 按生成顺序发出的模型响应流
     */
    @GetMapping("/ai/generateStream")
    public Flux<ChatResponse> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        Prompt prompt = new Prompt(new UserMessage(message));
        return this.chatModel.stream(prompt);
    }

}
