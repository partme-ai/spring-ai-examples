package io.github.partmeai.ollama.request;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 承载图像识别请求中的图片和结构化选项。
 *
 * <p>调用方在请求中提供图像内容，支持的附加选项由当前 OCR 入口读取并传给识别服务。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2026-04-05
 */
public class OcrRequest {

    /**
     * 待识别图像的 Base64 内容或数据 URI。
     */
    @Schema(description = "Base64 编码的图片数据", required = true)
    private String imageBase64;

    /**
     * 用于指导模型处理本次输入的提示。
     */
    @Schema(description = "自定义 Prompt（可选）")
    private String prompt;

    /**
     * 是否启用模型的思考模式。
     */
    @Schema(description = "是否启用思考模式（Layout-as-Thought）")
    private boolean enableThinking;

    /**
     * 取得待识别图像的 Base64 内容或数据 URI。
     *
     * @return 待识别图像的 Base64 内容或数据 URI
     */
    public String getImageBase64() {
        return imageBase64;
    }

    /**
     * 设置待识别图像的 Base64 内容或数据 URI。
     *
     * @param imageBase64 待识别图像的 Base64 内容或数据 URI
     */
    public void setImageBase64(String imageBase64) {
        this.imageBase64 = imageBase64;
    }

    /**
     * 取得用于指导模型处理本次输入的提示。
     *
     * @return 用于指导模型处理本次输入的提示
     */
    public String getPrompt() {
        return prompt;
    }

    /**
     * 设置用于指导模型处理本次输入的提示。
     *
     * @param prompt 用于指导模型处理本次输入的提示
     */
    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    /**
     * 判断是否启用模型的思考模式。
     *
     * @return 符合检查条件时为 {@code true}
     */
    public boolean isEnableThinking() {
        return enableThinking;
    }

    /**
     * 设置是否启用模型的思考模式。
     *
     * @param enableThinking 是否启用模型的思考模式
     */
    public void setEnableThinking(boolean enableThinking) {
        this.enableThinking = enableThinking;
    }
}
