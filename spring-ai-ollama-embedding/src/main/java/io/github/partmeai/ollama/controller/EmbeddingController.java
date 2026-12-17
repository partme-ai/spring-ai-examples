package io.github.partmeai.ollama.controller;

import io.github.partmeai.ollama.service.IEmbeddingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 提供 Ollama 文本向量生成接口。
 *
 * <p>将请求文本传给 Spring AI 嵌入模型或向量服务，把模型输出作为接口的数值向量返回，PDF 入口会先从文档中取得可供向量化的文本。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-16
 */
@RestController
public class EmbeddingController {

    /**
     * 组织向量生成请求的服务。
     */
    private final IEmbeddingService embeddingService;

    /**
     * 使用传入的参数初始化 {@code EmbeddingController}。
     *
     * @param embeddingService 组织向量生成请求的服务
     */
    @Autowired
    public EmbeddingController(IEmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    /**
     * 使用当前嵌入模型对输入文本生成向量。对应路径片段为 {@code /v1/embedding}。
     *
     * @param text    待处理的文本内容
     * @param message 提交给当前处理流程的消息
     * @return 文本嵌入模型输出的向量数据
     */
    @GetMapping("/v1/embedding")
    public Map<String, Object> embedding(
            @RequestParam(value = "text", required = false) String text,
            @RequestParam(value = "message", required = false) String message) {
        String input = StringUtils.hasText(text) ? text : message;
        if (!StringUtils.hasText(input)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请提供 text 或 message");
        }
        return embeddingService.embedding(input);
    }

    /**
     * 使用当前嵌入模型对输入文本生成向量。对应路径片段为 {@code /v1/embedding}。
     *
     * @param file 本次请求或处理的文件
     * @return 文本嵌入模型输出的向量数据
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    @PostMapping("/v1/embedding")
    public List<Map<String, Object>> embedding(@RequestParam(value = "file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择非空 PDF");
        }
        return embeddingService.embedding(file);
    }

}
