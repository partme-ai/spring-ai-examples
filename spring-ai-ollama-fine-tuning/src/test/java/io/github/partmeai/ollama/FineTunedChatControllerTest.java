package io.github.partmeai.ollama;

import io.github.partmeai.ollama.controller.ChatController;
import io.github.partmeai.ollama.request.ApiRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.util.JsonHelper;
import reactor.core.publisher.Flux;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * 验证流式对话保留应用模型并支持请求级选项。
 *
 * <p>覆盖的场景包括 省略模型时继承应用配置，保留零温度和三轮角色顺序、显式模型只对当前请求生效。
 *
 * @author loong10k
 * @since 2026-12-16
 * @see io.github.partmeai.ollama.controller.ChatController
 */
@DisplayName("微调模型的多轮流式对话")
class FineTunedChatControllerTest {

    /**
     * 服务使用的模型名称或模型配置。
     */
    private final OllamaChatModel model = mock(OllamaChatModel.class);
    /**
     * 应用配置指定的默认值。
     */
    private final OllamaChatOptions configured = OllamaChatOptions.builder()
            .model("spring-ai-orchid:demo").temperature(0.7).build();

    /**
     * 验证省略模型时继承应用配置，保留零温度和三轮角色顺序。
     */
    @Test
    @DisplayName("省略模型时继承应用配置，保留零温度和三轮角色顺序")
    void configuredModel() {
        Prompt prompt = capture("{\"temperature\":0,\"messages\":["
                + "{\"role\":\"user\",\"content\":\"I need the Orchid meeting room.\"},"
                + "{\"role\":\"assistant\",\"content\":\"What would you like to know?\"},"
                + "{\"role\":\"user\",\"content\":\"Which floor is it on?\"}]}");
        assertThat(prompt.getOptions().getModel()).isEqualTo(configured.getModel());
        assertThat(prompt.getOptions().getTemperature()).isZero();
        assertThat(prompt.getInstructions()).extracting(Message::getMessageType)
                .containsExactly(MessageType.USER, MessageType.ASSISTANT, MessageType.USER);
        assertThat(configured.getTemperature()).isEqualTo(0.7);
    }

    /**
     * 验证显式模型只对当前请求生效。
     */
    @Test
    @DisplayName("显式模型只对当前请求生效")
    void overrideModel() {
        Prompt prompt = capture("{\"model\":\"local:other\",\"messages\":[{\"role\":\"user\",\"content\":\"hello\"}]}");
        assertThat(prompt.getOptions().getModel()).isEqualTo("local:other");
        assertThat(configured.getModel()).isEqualTo("spring-ai-orchid:demo");
    }

    /**
     * 记录本次调用的数据以便后续检查。
     *
     * @param body 要发送或读取的请求体
     * @return 本次操作得到的 {@code Prompt} 结果
     */
    private Prompt capture(String body) {
        given(model.getOptions()).willReturn(configured);
        given(model.stream(any(Prompt.class))).willReturn(Flux.empty());
        ApiRequest.ChatCompletionRequest request = new JsonHelper().fromJson(body, ApiRequest.ChatCompletionRequest.class);
        new ChatController(model).chatCompletions(request);
        ArgumentCaptor<Prompt> prompt = ArgumentCaptor.forClass(Prompt.class);
        verify(model).stream(prompt.capture());
        return prompt.getValue();
    }
}
