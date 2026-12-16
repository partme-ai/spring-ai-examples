package com.github.partmeai.ollama.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.util.MimeTypeUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DeepSeekOcrServiceTest {
    private static final String PNG = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jR/oAAAAASUVORK5CYII=";
    private final OllamaChatModel model = mock(OllamaChatModel.class);
    private final DeepSeekOcrService service = new DeepSeekOcrService(model);

    @Test
    void sendsImageAndCustomPrompt() {
        when(model.call(any(Prompt.class))).thenReturn(new ChatResponse(List.of(new Generation(new AssistantMessage("42")))));
        assertEquals("42", service.processImage(PNG, "read").getResult());
        ArgumentCaptor<Prompt> prompt = ArgumentCaptor.forClass(Prompt.class);
        verify(model).call(prompt.capture());
        assertEquals("read", prompt.getValue().getUserMessage().getText());
        assertEquals(MimeTypeUtils.IMAGE_PNG, prompt.getValue().getUserMessage().getMedia().get(0).getMimeType());
    }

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
