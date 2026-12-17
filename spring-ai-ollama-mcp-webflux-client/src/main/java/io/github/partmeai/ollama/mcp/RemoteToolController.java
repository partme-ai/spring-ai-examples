package io.github.partmeai.ollama.mcp;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * 通过 MCP 客户端发现并调用远端工具。
 *
 * <p>从 MCP 工具提供者获取远端回调，提供工具发现和日期工具调用的 HTTP 示例。应用把远端结果交还给调用方。
 *
 * @author loong10k
 * @since 2026-12-16
 */
@RestController
public class RemoteToolController {
    /**
     * 可选的语音合成后端集合。
     */
    private final ObjectProvider<ToolCallbackProvider> providers;
    /**
     * Spring AI 对话客户端。
     */
    private final ChatClient chat;

    /**
     * 使用传入的参数初始化 {@code RemoteToolController}。
     *
     * @param providers 可选的语音合成后端集合
     * @param chat      Spring AI 对话客户端
     */
    public RemoteToolController(ObjectProvider<ToolCallbackProvider> providers, ChatClient chat) {
        this.providers = providers;
        this.chat = chat;
    }

    /**
     * 获取当前可用的工具回调。
     *
     * @return 按工具名登记的 Spring AI 回调
     */
    private List<ToolCallback> callbacks() {
        return providers.orderedStream().flatMap(provider -> Arrays.stream(provider.getToolCallbacks())).toList();
    }

    /**
     * 返回已注册或远端可发现的工具。对应路径片段为 {@code /examples/mcp/tools}。
     *
     * @return 本次允许使用的工具或工具回调
     */
    @GetMapping("/examples/mcp/tools")
    public Mono<List<String>> tools() {
        return Mono.fromCallable(() -> {
            return callbacks().stream().map(tool -> tool.getToolDefinition().name()).toList();
        }).subscribeOn(Schedulers.boundedElastic());
    }

    /**
     * 根据日期获取对应的星期。对应路径片段为 {@code /examples/mcp/weekday}。
     *
     * @param date 待计算的日期
     * @return 本次操作得到的 {@code Mono<String>} 结果
     */
    @GetMapping("/examples/mcp/weekday")
    public Mono<String> weekday(@RequestParam LocalDate date) {
        return Mono.fromCallable(() -> {
            ToolCallback remote = callbacks().stream()
                    .filter(tool -> tool.getToolDefinition().name().endsWith("weekday"))
                    .findFirst().orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.SERVICE_UNAVAILABLE, "请检查 MCP 服务连接和 weekday 工具注册"));
            return remote.call("{\"date\":\"" + date + "\"}");
        }).subscribeOn(Schedulers.boundedElastic());
    }

    /**
     * 接收用户的问题并生成答复。对应路径片段为 {@code /examples/mcp/ask}。
     *
     * @param question 用户希望模型或查询接口处理的问题
     * @return 本次操作得到的 {@code Mono<String>} 结果
     */
    @GetMapping("/examples/mcp/ask")
    public Mono<String> ask(@RequestParam String question) {
        return Mono.fromCallable(() -> {
            List<ToolCallback> tools = callbacks();
            if (tools.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "未发现 MCP 工具");
            }
            return chat.prompt().user(question).toolCallbacks(tools).call().content();
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
