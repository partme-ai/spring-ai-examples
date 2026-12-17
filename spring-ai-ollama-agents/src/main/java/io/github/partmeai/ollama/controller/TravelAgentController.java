package io.github.partmeai.ollama.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * 通过模型生成行程草案并安排第二轮审阅。
 *
 * <p>先按用户目标生成草案，再将目标和草案交给模型作第二轮审阅。响应同时返回两次处理的结果。
 *
 * @author loong10k
 * @since 2026-12-16
 * @see TravelAgentController.Plan
 */
@RestController
public class TravelAgentController {
    /**
     * Spring AI 对话客户端。
     */
    private final ChatClient chat;

    /**
     * 使用传入的参数初始化 {@code TravelAgentController}。
     *
     * @param builder 用于装配组件的构建器
     */
    public TravelAgentController(ChatClient.Builder builder) {
        chat = builder.build();
    }

    /**
     * 固定两轮，保留原始目标和草稿，便于检查第二轮是否改进了计划。
     *
     * @param task 待执行的任务
     * @return 包含草案和审阅结果的行程计划
     */
    @PostMapping("/ai/agents/plan")
    public Plan plan(@RequestBody Task task) {
        if (!StringUtils.hasText(task.goal()) || task.goal().length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请输入 1 至 2000 个字符的旅行目标");
        }
        String draft = complete("Draft a concise itinerary. Do not claim bookings or live prices.", task.goal());
        String reviewed = complete("Check the itinerary against the goal. Fix timing conflicts and return the revised itinerary.",
                "Goal:\n" + task.goal() + "\nDraft:\n" + draft);
        return new Plan(draft, reviewed);
    }

    /**
     * 用系统指令和输入发起一次同步模型调用。
     *
     * @param instruction 传给模型的任务指令
     * @param input       本次处理的输入
     * @return 模型返回的计划文本
     * @throws ResponseStatusException 模型没有返回可用计划时
     */
    private String complete(String instruction, String input) {
        String answer = chat.prompt().system(instruction).messages(new UserMessage(input)).call().content();
        if (!StringUtils.hasText(answer)) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "模型没有返回计划");
        }
        return answer;
    }

    /**
     * 承载用户交给规划示例的目标。
     *
     * <p>把本轮规划的目标交给行程生成入口，具体的草案与复核结果放在响应中。
     *
     * @param goal 用户希望完成的任务目标
     * @author loong10k
     * @since 2026-12-16
     */
    public record Task(String goal) {
    }

    /**
     * 承载行程规划的草案与审阅结果。
     *
     * <p>保留初稿与第二轮审阅文本，便于观察复核是否修正或补充了初稿。
     *
     * @param draft    模型生成的初版计划
     * @param reviewed 经第二次模型审阅后得到的计划
     * @author loong10k
     * @since 2026-12-16
     */
    public record Plan(String draft, String reviewed) {
    }
}
