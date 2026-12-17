package io.github.partmeai.ollama.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.util.MimeTypeUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.*;

/**
 * 验证 {@code DeepSeekOcrService} 的请求和响应行为。
 *
 * <p>使用模型替身验证图像和提示会一起发送，并检查无效图片或空模型输出的错误响应。
 *
 * @author loong10k
 * @since 2026-12-16
 */
class DeepSeekOcrServiceTest {
    /**
     * 用于识别 PNG 文件的签名或格式标记。
     */
    private static final String PNG = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jR/oAAAAASUVORK5CYII=";
    /**
     * 服务使用的模型名称或模型配置。
     */
    private final OllamaChatModel model = mock(OllamaChatModel.class);
    /**
     * 提供当前组件所需能力的服务。
     */
    private final DeepSeekOcrService service = new DeepSeekOcrService(model);

    /**
     * 验证发往模型的请求同时包含图像和自定义提示。
     */
    @Test
    void sendsImageAndCustomPrompt() {
        when(model.call(any(Prompt.class))).thenReturn(new ChatResponse(List.of(new Generation(new AssistantMessage("42")))));
        assertEquals("42", service.processImage(PNG, "read").getResult());
        ArgumentCaptor<Prompt> prompt = ArgumentCaptor.forClass(Prompt.class);
        verify(model).call(prompt.capture());
        assertEquals("read", prompt.getValue().getUserMessage().getText());
        assertEquals(MimeTypeUtils.IMAGE_PNG, prompt.getValue().getUserMessage().getMedia().get(0).getMimeType());
    }

    /**
     * 验证非法输入和空模型响应的失败路径。
     */
    @Test
    void rejectsBadInputAndEmptyModelResponses() {
        assertFalse(service.processImage("!", "read").isSuccess());
        verifyNoInteractions(model);
        when(model.call(any(Prompt.class))).thenReturn(new ChatResponse(List.of(new Generation(new AssistantMessage(" ")))))
                .thenThrow(new IllegalStateException("internal"));
        assertFalse(service.processImage(PNG, "read").isSuccess());
        assertFalse(service.processImage(PNG, "read").getError().contains("internal"));
    }
}
