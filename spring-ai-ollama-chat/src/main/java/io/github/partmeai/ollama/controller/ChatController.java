package io.github.partmeai.ollama.controller;

import io.github.partmeai.ollama.mapper.ChatMessageMapper;
import io.github.partmeai.ollama.request.ApiRequest;
import io.github.partmeai.ollama.service.IChatMessageService;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Objects;

/**
 * 提供 Ollama 对话请求接口，包括 {@code /v1/chat/completions}。
 *
 * <p>对话入口可以把模型响应作为流返回。
 *
 * @author hiwepy
 * @since 2025-02-27
 */
@RestController
public class ChatController {
    /**
     * 提供当前组件所需能力的服务。
     */
    private final IChatMessageService service;

    /**
     * 使用传入的参数初始化 {@code ChatController}。
     *
     * @param service 提供当前组件所需能力的服务
     */
    public ChatController(IChatMessageService service) {
        this.service = service;
    }

    /**
     * 根据本轮请求构造对话提示与选项，逐段返回模型响应。对应路径片段为 {@code /v1/chat/completions}。
     *
     * @param request        本次操作的输入请求
     * @param conversationId 用于识别独立对话历史的标识
     * @return 按生成顺序发出的模型响应流
     */
    @PostMapping("/v1/chat/completions")
    public Flux<ChatResponse> chatCompletions(@RequestBody ApiRequest.ChatCompletionRequest request,
                                              @RequestHeader(value = "X-Conversation-Id", required = false) String conversationId) {
        if (CollectionUtils.isEmpty(request.messages())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "messages 不能为空");
        }
        List<Message> messages = request.messages().stream().map(ChatMessageMapper::toMessage).toList();
        OllamaChatOptions.Builder options = OllamaChatOptions.builder();
        if (StringUtils.hasText(request.model())) {
            options.model(request.model());
        }
        if (Objects.nonNull(request.temperature())) {
            options.temperature(request.temperature());
        }
        if (Objects.nonNull(request.topP())) {
            options.topP(request.topP());
        }
        return service.stream(new Prompt(messages, options.build()), conversationId);
    }
}
