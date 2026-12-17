package io.github.partmeai.ollama.controller;

import io.github.partmeai.ollama.request.ApiRequest;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 提供 Ollama 对话请求接口，包括 {@code /v1/generate}、{@code /v1/prompt}、{@code /v1/chat/completions}。
 *
 * <p>对话入口可以接收文本后通过对话模型同步生成，也可以用模板组织提示，也可以把模型响应作为流返回。请求提供模型和采样值时覆盖应用默认选项。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
@RestController
public class ChatController {

    /**
     * 执行对话或文本生成的 Spring AI 模型。
     */
    private final OllamaChatModel chatModel;

    /**
     * 使用传入的参数初始化 {@code ChatController}。
     *
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     */
    @Autowired
    public ChatController(OllamaChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * 调用对话模型生成文本。对应路径片段为 {@code /v1/generate}。
     *
     * @param message 提交给当前处理流程的消息，未传入时使用 {@code "Tell me a joke"}
     * @return 包含 {@code generation} 的生成响应
     */
    @GetMapping("/v1/generate")
    public Map generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", chatModel.call(message));
    }

    /**
     * 将用户消息填入提示模板后调用模型。对应路径片段为 {@code /v1/prompt}。
     *
     * @param message 提交给当前处理流程的消息，未传入时使用 {@code "Tell me a joke"}
     * @return 模型生成结果的列表
     */
    @GetMapping("/v1/prompt")
    public List<Generation> prompt(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        PromptTemplate promptTemplate = new PromptTemplate("{message}");
        Prompt prompt = promptTemplate.create(Map.of("message", message));
        return chatModel.call(prompt).getResults();
    }

    /**
     * 根据本轮请求构造对话提示与选项，逐段返回模型响应。对应路径片段为 {@code /v1/chat/completions}。
     *
     * <p>保留应用配置中的模型和采样参数，使用请求显式提供的值覆盖。
     * 多轮历史由调用方随本次请求完整传入。
     *
     * @param chatRequest 本次聊天完成请求，包含输入消息及可选推理参数
     * @return 按生成顺序发出的模型响应流
     */
    @PostMapping("/v1/chat/completions")
    public Flux<ChatResponse> chatCompletions(@RequestBody ApiRequest.ChatCompletionRequest chatRequest) {

        // 从应用配置复制选项，防止未传 model 时被 Ollama 构建器默认的 mistral 覆盖。
        OllamaChatOptions.Builder optBuilder = chatModel.getOptions().mutate();
        if (StringUtils.hasText(chatRequest.model())) {
            optBuilder.model(chatRequest.model());
        }
        if (Objects.nonNull(chatRequest.temperature())) {
            optBuilder.temperature(chatRequest.temperature().doubleValue());
        }
        if (Objects.nonNull(chatRequest.topP())) {
            optBuilder.topP(chatRequest.topP().doubleValue());
        }
        ChatOptions modelOptions = optBuilder.build();

        List<Message> messages = chatRequest.messages().stream().map(msg -> {
            switch (msg.role()) {
                case ASSISTANT:
                    return new AssistantMessage(msg.content());
                case SYSTEM:
                    return new SystemMessage(msg.content());
                default:
                    return new UserMessage(msg.content());
            }
        }).collect(Collectors.toList());

        Prompt prompt = new Prompt(messages, modelOptions);
        return chatModel.stream(prompt);
    }

}
