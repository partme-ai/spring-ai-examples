package io.github.partmeai.ollama.controller;

import io.github.partmeai.ollama.request.OcrRequest;
import io.github.partmeai.ollama.response.OcrResponse;
import io.github.partmeai.ollama.service.QianfanOcrService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 接收图像识别请求并交给 {@code ollama ocr qianfan} 服务处理。
 *
 * <p>将图片请求交给当前模块的 OCR 服务。接口按所选任务返回文字、表格、版面或结构化字段，具体能力由各入口决定。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2026-04-05
 */
@RestController
@RequestMapping("/v1/ocr")
@Tag(name = "OCR API", description = "基于 Qianfan-OCR 的端到端文档智能接口")
public class OcrController {

    /**
     * 执行图像识别及结果整理的服务。
     */
    private final QianfanOcrService ocrService;

    /**
     * 使用传入的参数初始化 {@code OcrController}。
     *
     * @param ocrService 执行图像识别及结果整理的服务
     */
    @Autowired
    public OcrController(QianfanOcrService ocrService) {
        this.ocrService = ocrService;
    }

    /**
     * 识别图像中的文档正文和结构。对应路径片段为 {@code /document}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/document")
    @Operation(summary = "文档解析", description = "将文档转换为 Markdown 格式")
    public ResponseEntity<OcrResponse> parseDocument(@RequestBody OcrRequest request) {
        OcrResponse response;
        if (request.isEnableThinking()) {
            response = ocrService.parseDocumentWithThinking(request.getImageBase64());
        } else {
            response = ocrService.parseDocument(request.getImageBase64());
        }
        return ResponseEntity.ok(response);
    }

    /**
     * 提取识别图像的版面结构。对应路径片段为 {@code /layout}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/layout")
    @Operation(summary = "布局分析", description = "分析文档布局（启用 Layout-as-Thought）")
    public ResponseEntity<OcrResponse> analyzeLayout(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.analyzeLayout(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    /**
     * 提取文档图片中的表格内容。对应路径片段为 {@code /table}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/table")
    @Operation(summary = "表格提取", description = "提取文档中的所有表格")
    public ResponseEntity<OcrResponse> extractTables(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.extractTables(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    /**
     * 根据图表任务提示识别图片中的图表信息。对应路径片段为 {@code /chart}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/chart")
    @Operation(summary = "图表理解", description = "分析文档中的图表")
    public ResponseEntity<OcrResponse> analyzeCharts(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.analyzeCharts(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    /**
     * 根据给定提示提取图像中的关键字段。对应路径片段为 {@code /kie}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/kie")
    @Operation(summary = "关键信息提取", description = "提取文档中的关键信息")
    public ResponseEntity<OcrResponse> extractKeyInfo(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.extractKeyInfo(request.getImageBase64());
        return ResponseEntity.ok(response);
    }

    /**
     * 按 JSON 格式整理识别内容。对应路径片段为 {@code /json}。
     *
     * @param request 包含图像和识别选项的请求
     * @return 识别结果，调用失败时携带错误信息
     */
    @PostMapping("/json")
    @Operation(summary = "JSON 转换", description = "将文档转换为 JSON 格式")
    public ResponseEntity<OcrResponse> convertToJson(@RequestBody OcrRequest request) {
        OcrResponse response = ocrService.convertToJson(request.getImageBase64());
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
        String prompt = request.getPrompt() != null ? request.getPrompt() : "Convert this document to markdown.";
        OcrResponse response = ocrService.processImageWithCustomPrompt(
                request.getImageBase64(),
                prompt,
                request.isEnableThinking()
        );
        return ResponseEntity.ok(response);
    }
}
