package io.github.partmeai.examples.rag;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * 核对检索、写入、拒绝非法参数和问答上下文。
 *
 * <p>覆盖的场景包括 同一存储写入文档、限制召回数量并将正文传给模型、空召回不调用模型，拒绝空内容和越界请求。
 *
 * @author loong10k
 * @since 2026-12-16
 */
class RagControllerTest {
    /**
     * 保存与检索文档向量的存储。
     */
    private final VectorStore store = mock(VectorStore.class);
    /**
     * 执行对话推理的模型。
     */
    private final ChatModel model = mock(ChatModel.class);
    /**
     * 待测试或调用的控制器。
     */
    private final RagController controller = new RagController(store, ChatClient.create(model));

    /**
     * 验证同一存储写入文档、限制召回数量并将正文传给模型。
     */
    @Test
    @DisplayName("同一存储写入文档、限制召回数量并将正文传给模型")
    void retrieveAndAnswer() {
        given(model.getOptions()).willReturn(ChatOptions.builder().build());
        String text = "海棠会议室在七楼";
        String id = controller.add(new RagController.Input(text)).id();
        verify(store).add(argThat(docs -> docs.size() == 1 && id.equals(docs.get(0).getId())
                && text.equals(docs.get(0).getText())));
        given(store.similaritySearch(any(SearchRequest.class))).willReturn(List.of(new Document(text)));
        given(model.call(any(Prompt.class))).willReturn(new ChatResponse(
                List.of(new Generation(new AssistantMessage("七楼")))));
        assertEquals("七楼", controller.ask("海棠在哪里", 2).answer());
        verify(store).similaritySearch(argThat((SearchRequest q) ->
                q.getTopK() == 2 && q.getQuery().equals("海棠在哪里")));
        verify(model).call(argThat((Prompt p) -> p.getContents().contains(text)));
    }

    /**
     * 验证空召回不调用模型，拒绝空内容和越界请求。
     */
    @Test
    @DisplayName("空召回不调用模型，拒绝空内容和越界请求")
    void emptyAndInvalid() {
        given(store.similaritySearch(any(SearchRequest.class))).willReturn(List.of());
        assertEquals(List.of(), controller.ask("未知", 1).sources());
        assertThrows(ResponseStatusException.class, () -> controller.search(" ", 1));
        assertThrows(ResponseStatusException.class, () -> controller.search("楼层", 0));
        assertThrows(ResponseStatusException.class, () -> controller.add(new RagController.Input(" ")));
        verifyNoInteractions(model);
    }
}
