package io.github.partmeai.ollama.controller;

import io.github.partmeai.ollama.request.OcrRequest;
import io.github.partmeai.ollama.response.OcrResponse;
import io.github.partmeai.ollama.service.DeepSeekOcrService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * 接收图像识别请求并交给 {@code ollama ocr deepseek} 服务处理。
 *
 * <p>将图片请求交给当前模块的 OCR 服务。接口按所选任务返回文字、表格、版面或结构化字段，具体能力由各入口决定。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2026-04-05
 */
@RestController
@RequestMapping("/v1/ocr")
@Tag(name = "OCR API", description = "基于 DeepSeek-OCR 的 OCR 识别接口")
public class OcrController {

    /**
     * 执行图像识别及结果整理的服务。
     */
    private final DeepSeekOcrService ocrService;

    /**
     * 使用传入的参数初始化 {@code OcrController}。
     *
     * @param ocrService 执行图像识别及结果整理的服务
     */
    @Autowired
    public OcrController(DeepSeekOcrService ocrService) {
        this.ocrService = ocrService;
    }

    /**
     * 识别图像中的文档正文和结构。对应路径片段为 {@code /document}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/document")
    @Operation(summary = "文档解析", description = "解析复杂文档并转换为 Markdown")
    public ResponseEntity<OcrResponse> parseDocument(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.parseDocument(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    /**
     * 按 Markdown 格式识别并整理文档内容。对应路径片段为 {@code /markdown}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/markdown")
    @Operation(summary = "Markdown 转换", description = "将文档转换为 Markdown 格式")
    public ResponseEntity<OcrResponse> convertToMarkdown(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.convertToMarkdown(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    /**
     * 对图像执行自由文本识别。对应路径片段为 {@code /free}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/free")
    @Operation(summary = "纯 OCR", description = "无布局的纯文本识别")
    public ResponseEntity<OcrResponse> freeOcr(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.freeOcr(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    /**
     * 提取图片中的表格内容。对应路径片段为 {@code /table}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/table")
    @Operation(summary = "表格提取", description = "提取表格内容")
    public ResponseEntity<OcrResponse> extractTable(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.extractTable(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    /**
     * 提取图片中的数学公式内容。对应路径片段为 {@code /formula}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/formula")
    @Operation(summary = "公式提取", description = "提取数学公式")
    public ResponseEntity<OcrResponse> extractFormula(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.extractFormula(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    /**
     * 用请求指定的提示词执行图像识别。对应路径片段为 {@code /custom}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/custom")
    @Operation(summary = "自定义 Prompt", description = "使用自定义 Prompt 进行 OCR")
    public ResponseEntity<OcrResponse> customOcr(@RequestBody OcrRequest request) {
        String prompt = request.getPrompt() != null ? request.getPrompt() : "<image>\n<|grounding|>Convert the document to markdown.";
        OcrResponse response = ocrService.processImageWithCustomPrompt(request.getImageBase64(), prompt);
        return ResponseEntity.ok(response);
    }
}
