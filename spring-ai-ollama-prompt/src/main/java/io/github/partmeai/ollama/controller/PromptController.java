package io.github.partmeai.ollama.controller;

import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 演示如何将用户输入与提示模板结合。
 *
 * <p>演示用模板接收与组织输入，再生成文本。不同模板对应的任务和返回形态由各入口方法定义。
 *
 * @author luffy
 * @since 2025-10-15
 */
@RestController
public class PromptController {

    /**
     * 执行对话或文本生成的 Spring AI 模型。
     */
    private final OllamaChatModel chatModel;

    /**
     * 使用传入的参数初始化 {@code PromptController}。
     *
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     */
    @Autowired
    public PromptController(OllamaChatModel chatModel) {
        this.chatModel = chatModel;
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



}
