package io.github.partmeai.ollama.config;

import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientMessageAggregator;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import reactor.core.publisher.Flux;

/**
 * 记录模型请求及响应的 Advisor。
 *
 * <p>在 Spring AI Advisor 链上观察同步和流式请求，按该组件的日志格式记录调用输入和输出。
 *
 * @author luffy
 * @since 2025-08-08
 */
@Slf4j
public class SimpleLoggerAdvisor implements CallAdvisor, StreamAdvisor {

    /**
     * 取得当前条目或上游模型的名称。
     *
     * @return 当前条目或上游模型的名称
     */
    @NotNull
    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 返回此组件在 Spring 执行链中的顺序值。
     *
     * @return 此 Advisor 在执行链中的排序值
     */
    @Override
    public int getOrder() {
        return 0;
    }


    /**
     * 处理同步对话请求并将请求交给后续 Advisor。
     *
     * @param request          本次操作的输入请求
     * @param callAdvisorChain 继续执行同步请求的 Advisor 链
     * @return 后续 Advisor 返回的同步响应
     */
    @Override
    public @NotNull ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain callAdvisorChain) {
        logRequest(request);

        ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(request);

        logResponse(chatClientResponse);

        return chatClientResponse;
    }

    /**
     * 处理流式对话请求并将请求交给后续 Advisor。
     *
     * @param chatClientRequest  当前在 Advisor 链中传递的请求
     * @param streamAdvisorChain 继续执行流式请求的 Advisor 链
     * @return 后续 Advisor 返回的响应流
     */
    @NotNull
    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest,
                                                 StreamAdvisorChain streamAdvisorChain) {
        logRequest(chatClientRequest);

        Flux<ChatClientResponse> chatClientResponses = streamAdvisorChain.nextStream(chatClientRequest);

        return new ChatClientMessageAggregator().aggregateChatClientResponse(chatClientResponses, this::logResponse);
    }

    /**
     * 记录 Advisor 收到的模型请求。
     *
     * @param request 本次操作的输入请求
     */
    private void logRequest(ChatClientRequest request) {
        log.debug("Prompt message count={}", request.prompt().getInstructions().size());
    }

    /**
     * 记录 Advisor 收到的模型响应。
     *
     * @param chatClientResponse 当前在 Advisor 链中传递的响应
     */
    private void logResponse(ChatClientResponse chatClientResponse) {
        log.debug("Chat response received");
    }

}