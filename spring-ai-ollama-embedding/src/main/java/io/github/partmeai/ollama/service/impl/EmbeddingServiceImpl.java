package io.github.partmeai.ollama.service.impl;

import io.github.partmeai.ollama.service.IEmbeddingService;
import jakarta.servlet.http.Part;
import org.springframework.ai.document.Document;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Embedding Service Implementation
 *
 * <p>将文本或 PDF 按对应入口转换为嵌入请求，再将向量与输入信息配对返回。PDF 处理时逐页读取并释放底层文档资源。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-25
 */
@Service
public class EmbeddingServiceImpl implements IEmbeddingService {

    /**
     * 将输入转换为向量的 Spring AI 模型。
     */
    private final OllamaEmbeddingModel embeddingModel;

    /**
     * 使用传入的参数初始化 {@code EmbeddingServiceImpl}。
     *
     * @param embeddingModel 将输入转换为向量的 Spring AI 模型
     */
    @Autowired
    public EmbeddingServiceImpl(OllamaEmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    /**
     * 使用当前嵌入模型对输入文本生成向量。
     *
     * @param text 待处理的文本内容
     * @return {@code embeddings} 字段中的向量结果
     */
    @Override
    public Map<String, Object> embedding(String text) {
        return Map.of("embeddings", embeddingModel.embed(text));
    }

    /**
     * 使用当前嵌入模型对输入文本生成向量。
     *
     * @param file 本次请求或处理的文件
     * @return 文本嵌入模型输出的向量数据
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    @Override
    public List<Map<String, Object>> embedding(MultipartFile file) throws IOException {
        return this.embedding(file.getResource());
    }

    /**
     * 使用当前嵌入模型对输入文本生成向量。
     *
     * @param file 本次请求或处理的文件
     * @return 文本嵌入模型输出的向量数据
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    @Override
    public List<Map<String, Object>> embedding(Part file) throws IOException {
        return this.embedding(new InputStreamResource(file.getInputStream()));
    }

    /**
     * 使用当前嵌入模型对输入文本生成向量。
     *
     * @param resource 本次读取的资源
     * @return {@code embedding} 字段中的向量结果
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    protected List<Map<String, Object>> embedding(Resource resource) throws IOException {
        PdfDocumentReaderConfig config = PdfDocumentReaderConfig.builder()
                .withPageExtractedTextFormatter(ExtractedTextFormatter.builder().withNumberOfTopTextLinesToDelete(0).build())
                .withPagesPerDocument(1).build();
        List<Document> documents;
        try (UploadedPdf reader = new UploadedPdf(resource, config)) {
            // 去掉排版产生的连续横向空白，保留原始换行和页码。
            documents = reader.get().stream()
                    .filter(doc -> StringUtils.hasText(doc.getText()))
                    .map(doc -> doc.mutate().text(doc.getText().replaceAll("[ \t]+", " ").strip()).build())
                    .toList();
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "无法解析 PDF 文件", ex);
        }
        if (documents.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PDF 没有可提取的文本，请先进行 OCR");
        }
        List<Map<String, Object>> mapList = new ArrayList<>();
        for (Document document : documents) {
            mapList.add(Map.of(
                    "id", document.getId(),
                    "embedding", embeddingModel.embed(document),
                    "content", document.getText(),
                    "metadata", document.getMetadata()));
        }
        return mapList;
    }

    /**
     * 按页读取无目录 PDF，提取完成后立即释放底层 PDFBox 文档。
     *
     * <p>扩展逐页 PDF 读取器，并在资源关闭时释放底层 PDFBox 文档。
     *
     * @author loong10k
     * @since 2026-12-16
     */
    private static final class UploadedPdf extends PagePdfDocumentReader implements AutoCloseable {
        /**
         * 使用传入的参数初始化 {@code UploadedPdf}。
         *
         * @param resource 本次读取的资源
         * @param config   本次使用的配置
         */
        UploadedPdf(Resource resource, PdfDocumentReaderConfig config) {
            super(resource, config);
        }

        /**
         * 关闭当前对象持有的资源。
         *
         * @throws IOException 读取或写入 I/O 数据失败时
         */
        @Override
        public void close() throws IOException {
            document.close();
        }
    }
}
