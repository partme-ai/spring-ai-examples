package io.github.partmeai.ollama.controller;

import io.github.partmeai.examples.media.ImageInput;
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

/**
 * 提供 Ollama 对话请求接口，包括 {@code /v1/generate}。
 *
 * <p>对话入口可以接收文本后通过对话模型同步生成。
 *
 * @author hiwepy
 * @since 2025-02-27
 */
@RestController
public class ChatController {

    /**
     * 执行对话或文本生成的 Spring AI 模型。
     */
    private final OllamaChatModel chatModel;

    /**
     * 使用传入的参数初始化 {@code ChatController}。
     *
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     */
    @Autowired
    public ChatController(OllamaChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * 调用对话模型生成文本。对应路径片段为 {@code /v1/generate}。
     *
     * @param message 提交给当前处理流程的消息，未传入时使用 {@code "Tell me a joke"}
     * @return 包含 {@code generation} 的生成响应，调用失败时包含错误信息
     */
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


    /**
     * 根据输入图像生成文字描述。对应路径片段为 {@code /v1/vision}。
     *
     * @param request 本次操作的输入请求
     * @return 本次操作得到的 {@code Map<String, String>} 结果
     */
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

    /**
     * 承载请求生成或处理图像所需的数据。
     *
     * <p>把文本描述和当前图像接口所需的输入组合成一次请求。
     *
     * @param imageBase64 待识别图像的 Base64 内容或数据 URI
     * @param prompt      用于指导模型处理本次输入的提示
     * @author loong10k
     * @since 2026-12-16
     */
    public record ImageRequest(String imageBase64, String prompt) {}
}
