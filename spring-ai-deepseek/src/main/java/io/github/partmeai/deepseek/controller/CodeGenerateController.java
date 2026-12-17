package io.github.partmeai.deepseek.controller;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 演示 DeepSeek 的代码生成和推理请求。
 *
 * <p>使用同一 DeepSeek 对话模型演示 Python 代码生成、单轮推理和带历史消息的第二轮推理。
 *
 * @author luffy
 * @since 2025-08-08
 */
@RestController
public class CodeGenerateController {

    /**
     * 执行对话或文本生成的 Spring AI 模型。
     */
    private final DeepSeekChatModel chatModel;
    /**
     * 推理请求使用的模型名称。
     */
    private final String reasoner;

    /**
     * 使用传入的参数初始化 {@code CodeGenerateController}。
     *
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     * @param reasoner  推理请求使用的模型名称
     */
    public CodeGenerateController(DeepSeekChatModel chatModel,
                                  @Value("${DEEPSEEK_REASONER_MODEL:deepseek-v4-pro}") String reasoner) {
        this.reasoner = reasoner;
        this.chatModel = chatModel;
    }

    /**
     * 根据请求生成 Python 代码。对应路径片段为 {@code /ai/generatePythonCode}。
     *
     * @param message 提交给当前处理流程的消息，未传入时使用 {@code "Please write quick sort code"}
     * @return 本次操作得到的 {@code String} 结果
     */
    @GetMapping("/ai/generatePythonCode")
    public String generate(@RequestParam(value = "message", defaultValue = "Please write quick sort code") String message) {
        UserMessage userMessage = new UserMessage("仅输出 Python 源码，不要 Markdown 围栏。\n" + message);
        Prompt prompt = new Prompt(List.of(userMessage), ChatOptions.builder()
                .stopSequences(List.of("```")).build());
        ChatResponse response = chatModel.call(prompt);
        return response.getResult().getOutput().getText();
    }

    /**
     * 演示一次 DeepSeek 推理模型调用并整理返回内容。对应路径片段为 {@code /ai/reasoner}。
     *
     * @return 本次操作得到的 {@code Map<String, Object>} 结果
     */
    @GetMapping("/ai/reasoner")
    public Map<String, Object> deepSeekReasonerExample() {
        DeepSeekChatOptions promptOptions = DeepSeekChatOptions.builder()
                .model(reasoner)
                .build();
        Prompt prompt = new Prompt("9.11 and 9.8, which is greater?", promptOptions);
        ChatResponse response = chatModel.call(prompt);

        AssistantMessage deepSeekAssistantMessage = response.getResult().getOutput();
        String reasoningContent = deepSeekAssistantMessage.getReasoning().stream()
                .map(part -> part.text()).collect(Collectors.joining());
        String text = deepSeekAssistantMessage.getText();
        return Map.of(
                "success", true,
                "reasoning", Objects.toString(reasoningContent, ""),
                "generation", text,
                "message", "Generated successfully"
        );
    }

    /**
     * 将首轮问答带入第二轮 DeepSeek 推理请求。对应路径片段为 {@code /ai/reasoner/multi-round}。
     *
     * @return 本次操作得到的 {@code String} 结果
     */
    @GetMapping("/ai/reasoner/multi-round")
    public String deepSeekReasonerMultiRoundExample() {
        List<Message> messages = new ArrayList<>();
        messages.add(new UserMessage("9.11 and 9.8, which is greater?"));
        DeepSeekChatOptions promptOptions = DeepSeekChatOptions.builder()
                .model(reasoner)
                .build();

        Prompt prompt = new Prompt(messages, promptOptions);
        ChatResponse response = chatModel.call(prompt);

        String text = response.getResult().getOutput().getText();

        messages.add(new AssistantMessage(Objects.requireNonNull(text)));
        messages.add(new UserMessage("How many Rs are there in the word 'strawberry'?"));
        Prompt prompt2 = new Prompt(messages, promptOptions);
        ChatResponse response2 = chatModel.call(prompt2);

        return response2.getResult().getOutput().getText();
    }

}