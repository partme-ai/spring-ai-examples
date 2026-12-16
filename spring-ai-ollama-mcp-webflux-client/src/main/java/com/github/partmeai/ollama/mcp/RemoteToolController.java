package com.github.partmeai.ollama.mcp;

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

@RestController
public class RemoteToolController {
    private final ObjectProvider<ToolCallbackProvider> providers;
    private final ChatClient chat;

    public RemoteToolController(ObjectProvider<ToolCallbackProvider> providers, ChatClient chat) {
        this.providers = providers;
        this.chat = chat;
    }

    private List<ToolCallback> callbacks() {
        return providers.orderedStream().flatMap(provider -> Arrays.stream(provider.getToolCallbacks())).toList();
    }

    @GetMapping("/examples/mcp/tools")
    public Mono<List<String>> tools() {
        return Mono.fromCallable(() -> {
            return callbacks().stream().map(tool -> tool.getToolDefinition().name()).toList();
        }).subscribeOn(Schedulers.boundedElastic());
    }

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
