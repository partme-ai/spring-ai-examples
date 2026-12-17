package io.github.partmeai.huaweiai.pangu.controller;

import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * 聊天补全与流式输出示例（通过 {@link ChatModel}，与 Spring AI 1.1.x 对齐）。
 *
 * <p>对话入口可以接收文本后通过对话模型同步生成，也可以用模板组织提示，也可以把模型响应作为流返回。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
@RestController
public class ChatController {

    /**
     * 执行对话或文本生成的 Spring AI 模型。
     */
    private final ChatModel chatModel;

    /**
     * 使用传入的参数初始化 {@code ChatController}。
     *
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     */
    @Autowired
    public ChatController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * 调用对话模型生成文本。对应路径片段为 {@code /v1/generate}。
     *
     * @param message 提交给当前处理流程的消息，未传入时使用 {@code "Tell me a joke"}
     * @return 包含 {@code generation} 的生成响应
     */
    @GetMapping("/v1/generate")
    public Map<String, Object> generate(
            @RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", chatModel.call(message));
    }

    /**
     * 将用户消息填入提示模板后调用模型。对应路径片段为 {@code /v1/prompt}。
     *
     * @param message 提交给当前处理流程的消息，未传入时使用 {@code "Tell me a joke"}
     * @return 模型生成结果的列表
     */
    @GetMapping("/v1/prompt")
    public List<Generation> prompt(
            @RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        PromptTemplate promptTemplate = new PromptTemplate("{message}");
        Prompt prompt = promptTemplate.create(Map.of("message", message));
        return chatModel.call(prompt).getResults();
    }

    /**
     * 用请求中的输入调用对话模型并流式返回结果。对应路径片段为 {@code /v1/chat/completions}。
     *
     * @param message 提交给当前处理流程的消息，未传入时使用 {@code "Tell me a joke"}
     * @return 按生成顺序发出的模型响应流
     */
    @PostMapping("/v1/chat/completions")
    public Flux<ChatResponse> chatCompletions(
            @RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        Prompt prompt = new Prompt(new UserMessage(message));
        return chatModel.stream(prompt);
    }
}
