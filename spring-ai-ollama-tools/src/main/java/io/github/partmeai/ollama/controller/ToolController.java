package io.github.partmeai.ollama.controller;

import io.github.partmeai.ollama.tools.DateTimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 演示模型调用应用注册工具的 HTTP 接口。
 *
 * <p>向对话请求提供已注册的工具，并返回业务示例需要的回答或工具调用结果。
 *
 * @author loong10k
 * @since 2026-12-16
 */
@RestController
public class ToolController {
    /**
     * Spring AI 对话客户端。
     */
    private final ChatClient chat;

    /**
     * 使用传入的参数初始化 {@code ToolController}。
     *
     * @param builder 用于装配组件的构建器
     */
    public ToolController(ChatClient.Builder builder) {
        this.chat = builder.build();
    }

    /**
     * 响应对日期或时间信息的查询。对应路径片段为 {@code /ai/tools}。
     *
     * @param question 用户希望模型或查询接口处理的问题
     * @return 本次操作得到的 {@code Result} 结果
     */
    @GetMapping("/ai/tools")
    public Result time(@RequestParam(defaultValue = "Call getCurrentDateTime to get the current time.") String question) {
        DateTimeTools tools = new DateTimeTools();
        String answer = chat.prompt().system("Always use getCurrentDateTime for date and time questions.")
                .messages(new UserMessage(question)).tools(tools).call().content();
        return new Result(tools.wasCalled(), answer);
    }

    /**
     * 承载当前模型或工具的处理结果。
     *
     * <p>在回复中保留工具是否被调用，供调用方核对函数调用是否进入实际执行。
     *
     * @param toolCalled 本次处理是否调用了工具
     * @param answer     模型根据本次输入与已知信息生成的答复
     * @author loong10k
     * @since 2026-12-16
     */
    public record Result(boolean toolCalled, String answer) {
    }
}
