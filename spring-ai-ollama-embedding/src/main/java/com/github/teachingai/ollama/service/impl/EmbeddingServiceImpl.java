package com.github.partmeai.ollama.service.impl;

import com.github.partmeai.ollama.service.IEmbeddingService;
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
 */
@Service
public class EmbeddingServiceImpl implements IEmbeddingService {

    private final OllamaEmbeddingModel embeddingModel;

    @Autowired
    public EmbeddingServiceImpl(OllamaEmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @Override
    public Map<String, Object> embedding(String text) {
        return Map.of("embeddings", embeddingModel.embed(text));
    }

    @Override
    public List<Map<String, Object>> embedding(MultipartFile file) throws IOException {
        return this.embedding(file.getResource());
    }

    @Override
    public List<Map<String, Object>> embedding(Part file) throws IOException {
        return this.embedding(new InputStreamResource(file.getInputStream()));
    }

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

    /** 按页读取无目录 PDF，提取完成后立即释放底层 PDFBox 文档。 */
    private static final class UploadedPdf extends PagePdfDocumentReader implements AutoCloseable {
        UploadedPdf(Resource resource, PdfDocumentReaderConfig config) {
            super(resource, config);
        }

        @Override
        public void close() throws IOException {
            document.close();
        }
    }
}
