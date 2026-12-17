package io.github.partmeai.amazon.bedrock.controller;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 提供 Amazon Bedrock 文本向量生成接口。
 *
 * <p>将请求文本传给 Spring AI 嵌入模型或向量服务，把模型输出作为接口的数值向量返回。
 *
 * @author luffy
 * @since 2025-09-10
 */
@RestController
public class EmbeddingController {

    /**
     * 将输入转换为向量的 Spring AI 模型。
     */
    private final EmbeddingModel embeddingModel;

    /**
     * 使用传入的参数初始化 {@code EmbeddingController}。
     *
     * @param embeddingModel 将输入转换为向量的 Spring AI 模型
     */
    @Autowired
    public EmbeddingController(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    /**
     * 使用当前嵌入模型对输入文本生成向量。对应路径片段为 {@code /ai/embedding}。
     *
     * @param message 提交给当前处理流程的消息，未传入时使用 {@code "Tell me a joke"}
     * @return {@code embedding} 字段中的向量结果
     */
    @GetMapping("/ai/embedding")
    public Map<String, Object> embed(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        EmbeddingResponse embeddingResponse = this.embeddingModel.embedForResponse(List.of(message));
        return Map.of("embedding", embeddingResponse);
    }

}
