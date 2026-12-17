package io.github.partmeai.ollama.service.impl;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 验证或演示文本向量生成和输入处理。
 *
 * <p>从文本或文档构造嵌入请求，供开发者检查向量生成和输入处理过程。
 *
 * @author loong10k
 * @since 2026-12-16
 */
class PdfEmbeddingTest {
    /**
     * 服务使用的模型名称或模型配置。
     */
    private final OllamaEmbeddingModel model = mock(OllamaEmbeddingModel.class);
    /**
     * 提供当前组件所需能力的服务。
     */
    private final EmbeddingServiceImpl service = new EmbeddingServiceImpl(model);

    /**
     * 验证未带书签的 PDF 仍能提取内容并生成向量。
     *
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    @Test
    void acceptsPdfWithoutBookmarks() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PDDocument pdf = new PDDocument()) {
            PDPage page = new PDPage();
            pdf.addPage(page);
            try (PDPageContentStream stream = new PDPageContentStream(pdf, page)) {
                stream.beginText();
                stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 14);
                stream.newLineAtOffset(45, 700);
                stream.showText("Orchid meeting room");
                stream.endText();
            }
            pdf.save(bytes);
        }
        when(model.embed(any(Document.class))).thenReturn(new float[]{1, 2});
        List<Map<String, Object>> pages = service.embedding(
                new MockMultipartFile("file", "rooms.pdf", "application/pdf", bytes.toByteArray()));
        assertEquals(1, pages.size());
        assertEquals("Orchid meeting room", pages.get(0).get("content").toString().strip());
        assertArrayEquals(new float[]{1, 2}, (float[]) pages.get(0).get("embedding"));
    }

    /**
     * 验证非法 PDF 在向量化前被拒绝。
     */
    @Test
    void refusesInvalidPdfBeforeEmbedding() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.embedding(new MockMultipartFile("file", new byte[]{1, 2})));
        assertEquals(400, error.getStatusCode().value());
        verifyNoInteractions(model);
    }
}
