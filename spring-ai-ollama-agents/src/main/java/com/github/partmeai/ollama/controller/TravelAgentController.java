package com.github.partmeai.ollama.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TravelAgentController {
    private final ChatClient chat;

    public TravelAgentController(ChatClient.Builder builder) {
        chat = builder.build();
    }

    /** 固定两轮，保留原始目标和草稿，便于检查第二轮是否改进了计划。 */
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

    private String complete(String instruction, String input) {
        String answer = chat.prompt().system(instruction).messages(new UserMessage(input)).call().content();
        if (!StringUtils.hasText(answer)) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "模型没有返回计划");
        }
        return answer;
    }

    public record Task(String goal) {}
    public record Plan(String draft, String reviewed) {}
}
