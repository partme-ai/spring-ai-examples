package io.github.partmeai.ollama.service;

import jakarta.servlet.http.Part;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Embedding Service
 *
 * <p>集中定义文本和文档的向量生成入口，便于上层控制器使用一致的输入输出契约。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-25
 */
public interface IEmbeddingService {

    /**
     * Embed text
     *
     * @param text text to embed
     * @return embeddings
     */
    Map<String, Object> embedding(String text);

    /**
     * Embed Document File
     *
     * @param file file to embed
     * @return embeddings
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    List<Map<String, Object>> embedding(MultipartFile file) throws IOException;

    /**
     * Embed Document File
     *
     * @param file file to embed
     * @return embeddings
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    List<Map<String, Object>> embedding(Part file) throws IOException;

}
