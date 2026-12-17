package io.github.partmeai.ollama.controller;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;


/**
 * 评价助手控制器
 *
 * <p>从类路径加载教师寄语、家长寄语和校内综合评价的提示模板，按请求选择对应模板调用对话模型。
 *
 * @author luffy
 * @since 2025-10-15
 */
@RequestMapping("evaluation")
@RestController
public class EvaluationAssistantController {

    // 系统提示消息
    /**
     * 教师寄语提示词资源。
     */
    private final Resource wordsOfWishByTeacherResource = new ClassPathResource("prompts/evaluation/words_of_wish_by_teacher.st");
    /**
     * 家长寄语提示词资源。
     */
    private final Resource wordsOfWishByFamilyResource = new ClassPathResource("prompts/evaluation/words_of_wish_by_family.st");
    /**
     * 学校综合评价提示词资源。
     */
    private final Resource evaluationSystemBySchoolResource = new ClassPathResource("prompts/evaluation/evaluation_system_by_school.st");
    
    /**
     * 执行对话或文本生成的 Spring AI 模型。
     */
    private final OllamaChatModel chatModel;
    /**
     * 服务使用的模型名称或模型配置。
     */
    private final String model;

    /**
     * 使用传入的参数初始化 {@code EvaluationAssistantController}。
     *
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     * @param model     服务使用的模型名称或模型配置
     */
    @Autowired
    public EvaluationAssistantController(OllamaChatModel chatModel,
            @Value("${OLLAMA_CHAT_MODEL:qwen3:8b}") String model) {
        this.model = model;
        this.chatModel = chatModel;
    }

    /**
     * 教师寄语生成
     *
     * @param message 用户提示词
     * @return 寄语内容
     */
    @GetMapping("getWordsOfWishByTeacher")
    public List<Generation> getWordsOfWishByTeacher(@RequestParam(value = "message") String message) {
        try {

            // 1. 系统提示词
            String systemPrompt = wordsOfWishByTeacherResource.getContentAsString(StandardCharsets.UTF_8);
            SystemMessage systemMessage = new SystemMessage(systemPrompt);

            // 2. 用户提示词
            UserMessage userMessage = new UserMessage(message);

            List<Message> messages  = List.of(systemMessage, userMessage);

            // 3. 提示词对象
            Prompt prompt = new Prompt(messages, OllamaChatOptions.builder()
                    .model(model)
                    .temperature(0d).build());

            ChatResponse resp = chatModel.call(prompt);
            return resp.getResults();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 家长寄语生成
     *
     * @param message 用户提示词
     * @return 寄语内容
     */
    @GetMapping("/getWordsOfWishByFamily")
    public List<Generation> getWordsOfWishByFamily(@RequestParam(value = "message") String message) {
        try {

            // 1. 系统提示词
            String systemPrompt = wordsOfWishByFamilyResource.getContentAsString(StandardCharsets.UTF_8);
            SystemMessage systemMessage = new SystemMessage(systemPrompt);

            // 2. 用户提示词
            UserMessage userMessage = new UserMessage(message);

            List<Message> messages  = List.of(systemMessage, userMessage);

            // 3. 提示词对象
            Prompt prompt = new Prompt(messages, OllamaChatOptions.builder()
                    .model(model)
                    .temperature(0d).build());

            ChatResponse resp = chatModel.call(prompt);
            return resp.getResults();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 评价体系生成
     *
     * @param message 用户提示词
     * @return 评价体系
     */
    @GetMapping("/getEvaluationSystemBySchool")
    public List<Generation> getEvaluationSystemBySchool(@RequestParam(value = "message") String message) {
        try {

            // 1. 系统提示词
            String systemPrompt = evaluationSystemBySchoolResource.getContentAsString(StandardCharsets.UTF_8);
            SystemMessage systemMessage = new SystemMessage(systemPrompt);

            // 2. 用户提示词
            UserMessage userMessage = new UserMessage(message);

            List<Message> messages  = List.of(systemMessage, userMessage);

            // 3. 提示词对象
            Prompt prompt = new Prompt(messages, OllamaChatOptions.builder()
                    .model(model)
                    .temperature(0d).build());

            ChatResponse resp = chatModel.call(prompt);
            return resp.getResults();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
