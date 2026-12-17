package io.github.partmeai.ollama.service;

import io.github.partmeai.ollama.response.OcrResponse;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.content.Media;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import io.github.partmeai.examples.media.ImageInput;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 调用 {@code Qianfan} 图像模型，解析输入并整理识别结果。
 *
 * <p>解码并校验输入图片，按本次识别任务构造包含图像的模型消息，再把结果或失败原因封装为统一响应。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2026-04-05
 */
@Service
public class QianfanOcrService {

    /**
     * 执行对话或文本生成的 Spring AI 模型。
     */
    private final OllamaChatModel chatModel;

    /**
     * 用于Markdown 文档整理的提示词，初始值为 {@code "Convert this document to markdown."}。
     */
    private static final String PROMPT_MARKDOWN = "Convert this document to markdown.";
    /**
     * 用于结构化 JSON 输出的提示词，初始值为 {@code "Convert this document to JSON."}。
     */
    private static final String PROMPT_JSON = "Convert this document to JSON.";
    /**
     * 用于表格识别的提示词，初始值为 {@code "Extract all tables from this document."}。
     */
    private static final String PROMPT_TABLE = "Extract all tables from this document.";
    /**
     * 用于图表理解的提示词，初始值为 {@code "Analyze the charts in this document."}。
     */
    private static final String PROMPT_CHART = "Analyze the charts in this document.";
    /**
     * 用于关键字段提取的提示词，初始值为 {@code "Extract the key information from this document."}。
     */
    private static final String PROMPT_KIE = "Extract the key information from this document.";
    /**
     * 用于识别模型思考内容的前缀，初始值为 {@code "<think⟩"}。
     */
    private static final String THINK_PREFIX = "<think⟩";

    /**
     * 使用传入的参数初始化 {@code QianfanOcrService}。
     *
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     */
    @Autowired
    public QianfanOcrService(OllamaChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * 识别图像中的文档正文和结构。
     *
     * @param imageBase64 待识别图像的 Base64 内容或数据 URI
     * @return 识别结果，调用失败时携带错误信息
     */
    public OcrResponse parseDocument(String imageBase64) {
        return processImage(imageBase64, PROMPT_MARKDOWN);
    }

    /**
     * 以思考模式执行文档图像识别。
     *
     * @param imageBase64 待识别图像的 Base64 内容或数据 URI
     * @return 识别结果，调用失败时携带错误信息
     */
    public OcrResponse parseDocumentWithThinking(String imageBase64) {
        return processImage(imageBase64, THINK_PREFIX + PROMPT_MARKDOWN);
    }

    /**
     * 按 JSON 格式整理识别内容。
     *
     * @param imageBase64 待识别图像的 Base64 内容或数据 URI
     * @return 识别结果，调用失败时携带错误信息
     */
    public OcrResponse convertToJson(String imageBase64) {
        return processImage(imageBase64, PROMPT_JSON);
    }

    /**
     * 提取文档图片中的表格内容。
     *
     * @param imageBase64 待识别图像的 Base64 内容或数据 URI
     * @return 识别结果，调用失败时携带错误信息
     */
    public OcrResponse extractTables(String imageBase64) {
        return processImage(imageBase64, PROMPT_TABLE);
    }

    /**
     * 根据图表任务提示识别图片中的图表信息。
     *
     * @param imageBase64 待识别图像的 Base64 内容或数据 URI
     * @return 识别结果，调用失败时携带错误信息
     */
    public OcrResponse analyzeCharts(String imageBase64) {
        return processImage(imageBase64, PROMPT_CHART);
    }

    /**
     * 根据给定提示提取图像中的关键字段。
     *
     * @param imageBase64 待识别图像的 Base64 内容或数据 URI
     * @return 识别结果，调用失败时携带错误信息
     */
    public OcrResponse extractKeyInfo(String imageBase64) {
        return processImage(imageBase64, PROMPT_KIE);
    }

    /**
     * 提取识别图像的版面结构。
     *
     * @param imageBase64 待识别图像的 Base64 内容或数据 URI
     * @return 识别结果，调用失败时携带错误信息
     */
    public OcrResponse analyzeLayout(String imageBase64) {
        return processImage(imageBase64, THINK_PREFIX + "Analyze the layout of this document.");
    }

    /**
     * 把图像和本次识别指令发送给模型，解析结果并记录处理耗时。
     *
     * @param imageBase64 待识别图像的 Base64 内容或数据 URI
     * @param prompt      用于指导模型处理本次输入的提示
     * @return 识别结果，调用失败时携带错误信息
     */
    public OcrResponse processImage(String imageBase64, String prompt) {
        long startTime = System.currentTimeMillis();
        
        Media imageMedia;
        try {
            imageMedia = ImageInput.decode(imageBase64);
        } catch (IllegalArgumentException ex) {
            return OcrResponse.error("请输入有效的 JPEG 或 PNG 图片");
        }
        try {
            UserMessage userMessage = UserMessage.builder().text(prompt).media(imageMedia).build();
            Prompt chatPrompt = new Prompt(List.of(userMessage));
            
            String result = chatModel.call(chatPrompt).getResult().getOutput().getText();
            
            if (!StringUtils.hasText(result)) {
                return OcrResponse.error("模型没有返回识别内容");
            }
            long processingTime = System.currentTimeMillis() - startTime;
            return OcrResponse.success(result, processingTime);
        } catch (Exception ex) {
            return OcrResponse.error("OCR 调用失败，请检查服务和模型配置");
        }
    }

    /**
     * 随图像发送调用方指定的提示词并整理识别结果。
     *
     * @param imageBase64    待识别图像的 Base64 内容或数据 URI
     * @param customPrompt   调用方提供的自定义识别提示
     * @param enableThinking 是否启用模型的思考模式
     * @return 识别结果，调用失败时携带错误信息
     */
    public OcrResponse processImageWithCustomPrompt(String imageBase64, String customPrompt, boolean enableThinking) {
        String prompt = enableThinking ? THINK_PREFIX + customPrompt : customPrompt;
        return processImage(imageBase64, prompt);
    }
}
