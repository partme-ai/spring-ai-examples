package io.github.partmeai.ollama.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 承载识别内容、失败原因和处理耗时。
 *
 * <p>将识别成功与失败统一为响应对象，按实际处理结果提供文本、版面、错误信息或耗时。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2026-04-05
 */
public class OcrResponse {

    /**
     * 本次处理是否成功。
     */
    @Schema(description = "是否成功")
    private boolean success;

    /**
     * 处理后返回的结果内容。
     */
    @Schema(description = "识别结果")
    private String result;

    /**
     * 识别或申请返回的文档版面信息。
     */
    @Schema(description = "布局信息（启用思考时返回）")
    private String layout;

    /**
     * 失败时提供的错误信息。
     */
    @Schema(description = "错误信息")
    private String error;

    /**
     * 请求处理耗时。
     */
    @Schema(description = "处理时间（毫秒）")
    private long processingTime;

    /**
     * 构造 {@code OcrResponse} 实例。
     */
    public OcrResponse() {
    }

    /**
     * 使用传入的参数初始化 {@code OcrResponse}。
     *
     * @param success 本次处理是否成功
     * @param result  处理后返回的结果内容
     */
    public OcrResponse(boolean success, String result) {
        this.success = success;
        this.result = result;
    }

    /**
     * 构造表示本次处理成功的响应。
     *
     * @param result         处理后返回的结果内容
     * @param processingTime 请求处理耗时
     * @return 识别结果，调用失败时携带错误信息
     */
    public static OcrResponse success(String result, long processingTime) {
        OcrResponse response = new OcrResponse(true, result);
        response.setProcessingTime(processingTime);
        return response;
    }

    /**
     * 构造带版面分析结果的成功响应。
     *
     * @param result         处理后返回的结果内容
     * @param layout         识别或申请返回的文档版面信息
     * @param processingTime 请求处理耗时
     * @return 识别结果，调用失败时携带错误信息
     */
    public static OcrResponse successWithLayout(String result, String layout, long processingTime) {
        OcrResponse response = new OcrResponse(true, result);
        response.setLayout(layout);
        response.setProcessingTime(processingTime);
        return response;
    }

    /**
     * 构造或返回含错误原因的响应。
     *
     * @param error 失败时提供的错误信息
     * @return 识别结果，调用失败时携带错误信息
     */
    public static OcrResponse error(String error) {
        OcrResponse response = new OcrResponse(false, null);
        response.setError(error);
        return response;
    }

    /**
     * 判断本次处理是否成功。
     *
     * @return 符合检查条件时为 {@code true}
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * 设置本次处理是否成功。
     *
     * @param success 本次处理是否成功
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * 返回当前响应中的首项生成结果。
     *
     * @return 处理后返回的结果内容
     */
    public String getResult() {
        return result;
    }

    /**
     * 设置处理后返回的结果内容。
     *
     * @param result 处理后返回的结果内容
     */
    public void setResult(String result) {
        this.result = result;
    }

    /**
     * 取得识别或申请返回的文档版面信息。
     *
     * @return 识别或申请返回的文档版面信息
     */
    public String getLayout() {
        return layout;
    }

    /**
     * 设置识别或申请返回的文档版面信息。
     *
     * @param layout 识别或申请返回的文档版面信息
     */
    public void setLayout(String layout) {
        this.layout = layout;
    }

    /**
     * 取得失败时提供的错误信息。
     *
     * @return 失败时提供的错误信息
     */
    public String getError() {
        return error;
    }

    /**
     * 设置失败时提供的错误信息。
     *
     * @param error 失败时提供的错误信息
     */
    public void setError(String error) {
        this.error = error;
    }

    /**
     * 取得请求处理耗时。
     *
     * @return 请求处理耗时
     */
    public long getProcessingTime() {
        return processingTime;
    }

    /**
     * 设置请求处理耗时。
     *
     * @param processingTime 请求处理耗时
     */
    public void setProcessingTime(long processingTime) {
        this.processingTime = processingTime;
    }
}
