package io.github.partmeai.stabilityai.controller;

import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Stability AI 文生图示例（Spring AI {@link ImageModel}）。
 *
 * <p>对话入口可以接收文本后通过对话模型同步生成。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
@RestController
public class ChatController {

    /**
     * 执行图片生成的模型。
     */
    private final ImageModel imageModel;

    /**
     * 使用传入的参数初始化 {@code ChatController}。
     *
     * @param imageModel 执行图片生成的模型
     */
    @Autowired
    public ChatController(ImageModel imageModel) {
        this.imageModel = imageModel;
    }

    /**
     * 调用对话模型生成文本。对应路径片段为 {@code /v1/generate}。
     *
     * @param message 提交给当前处理流程的消息，未传入时使用 {@code "Tell me a joke"}
     * @return 本次操作得到的 {@code ImageResponse} 结果
     */
    @GetMapping("/v1/generate")
    public ImageResponse generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        ImagePrompt imagePrompt = new ImagePrompt(message);
        return imageModel.call(imagePrompt);
    }
}
