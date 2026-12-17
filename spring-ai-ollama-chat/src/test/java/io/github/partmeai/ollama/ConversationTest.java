package io.github.partmeai.ollama;

import io.github.partmeai.ollama.service.impl.ChatMessageServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * 验证对话历史对模型回答的影响。
 *
 * <p>覆盖的场景包括 按会话隔离历史，没有会话 ID 的请求不写入历史。
 *
 * @author loong10k
 * @since 2026-12-16
 */
class ConversationTest {
    /**
     * 验证按会话隔离历史，没有会话 ID 的请求不写入历史。
     */
    @Test
    @DisplayName("按会话隔离历史，没有会话 ID 的请求不写入历史")
    void sessions() {
        ChatMemory memory = MessageWindowChatMemory.builder().build();
        ChatModel model = mock(ChatModel.class);
        given(model.getOptions()).willReturn(ChatOptions.builder().build());
        given(model.stream(any(Prompt.class))).willReturn(Flux.just(new ChatResponse(
                List.of(new Generation(new AssistantMessage("好"))))));
        ChatMessageServiceImpl service = new ChatMessageServiceImpl(model, memory);
        Prompt prompt = new Prompt(new UserMessage("你好"));
        service.stream(prompt, "a").blockLast();
        service.stream(prompt, null).blockLast();
        assertEquals(2, memory.get("a").size());
        assertTrue(memory.get("b").isEmpty());
        assertTrue(memory.get("default").isEmpty());
    }
}
