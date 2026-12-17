package io.github.partmeai.ollama.controller;

import io.github.partmeai.ollama.request.OcrRequest;
import io.github.partmeai.ollama.response.OcrResponse;
import io.github.partmeai.ollama.service.PaddleOcrService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 接收图像识别请求并交给 {@code ollama ocr paddleocr} 服务处理。
 *
 * <p>将图片请求交给当前模块的 OCR 服务。接口按所选任务返回文字、表格、版面或结构化字段，具体能力由各入口决定。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2026-04-05
 */
@RestController
@RequestMapping("/v1/ocr")
@Tag(name = "OCR API", description = "基于 PaddleOCR-VL 的 OCR 识别接口")
public class OcrController {

    /**
     * 执行图像识别及结果整理的服务。
     */
    private final PaddleOcrService ocrService;

    /**
     * 使用传入的参数初始化 {@code OcrController}。
     *
     * @param ocrService 执行图像识别及结果整理的服务
     */
    @Autowired
    public OcrController(PaddleOcrService ocrService) {
        this.ocrService = ocrService;
    }

    /**
     * 识别图像中的文字。对应路径片段为 {@code /text}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/text")
    @Operation(summary = "文本识别", description = "识别图片中的文本内容")
    public ResponseEntity<OcrResponse> recognizeText(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.recognizeText(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    /**
     * 识别图像中的表格。对应路径片段为 {@code /table}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/table")
    @Operation(summary = "表格识别", description = "识别表格并转换为 Markdown 格式")
    public ResponseEntity<OcrResponse> recognizeTable(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.recognizeTable(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    /**
     * 识别图像中的数学公式。对应路径片段为 {@code /formula}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/formula")
    @Operation(summary = "公式识别", description = "识别数学公式")
    public ResponseEntity<OcrResponse> recognizeFormula(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.recognizeFormula(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    /**
     * 识别图像中的图表内容。对应路径片段为 {@code /chart}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/chart")
    @Operation(summary = "图表识别", description = "识别图表数据")
    public ResponseEntity<OcrResponse> recognizeChart(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.recognizeChart(request.getImageBase64());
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
     * 用请求指定的提示词执行图像识别。对应路径片段为 {@code /custom}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/custom")
    @Operation(summary = "自定义 Prompt", description = "使用自定义 Prompt 进行 OCR")
    public ResponseEntity<OcrResponse> customOcr(@RequestBody OcrRequest request) {
        String prompt = request.getPrompt() != null ? request.getPrompt() : "OCR:";
        OcrResponse response = ocrService.processImageWithCustomPrompt(request.getImageBase64(), prompt);
        return ResponseEntity.ok(response);
    }
}
