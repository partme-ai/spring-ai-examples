package io.github.partmeai.ollama.mcp.router;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

/**
 * WebFlux 函数式路由（与 servlet 版路径保持一致）。
 *
 * <p>集中注册 {@code GET /route/v1/generate}、{@code GET /route/v1/prompt}、{@code GET /route/v1/chat/completions} 等函数式路由。路由负责提取 HTTP 参数并调用模型客户端。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-16
 */
@Configuration
public class RouterFunctionConfig {

    /**
     * 注册此示例的函数式 HTTP 路由，包括 {@code /route/v1/generate}、{@code /route/v1/prompt}、{@code /route/v1/chat/completions}。
     *
     * @param chatClient 用于组织和执行对话请求的 Spring AI 客户端
     * @return 包含所声明 HTTP 路由的 Spring 路由函数
     */
    @Bean
    public RouterFunction<ServerResponse> routes(ChatClient chatClient) {
        return RouterFunctions.route()
                .GET("/route/v1/generate", req -> {
                    String q = req.queryParam("question").orElse("tell me a joke");
                    return Mono.fromCallable(() -> chatClient.prompt(q).call().content())
                            .subscribeOn(Schedulers.boundedElastic())
                            .flatMap(value -> ServerResponse.ok().bodyValue(value));
                })
                .GET("/route/v1/prompt", req -> {
                    String q = req.queryParam("question").orElse("tell me a joke");
                    return Mono.fromCallable(() -> chatClient.prompt(q).call().content())
                            .subscribeOn(Schedulers.boundedElastic())
                            .flatMap(value -> ServerResponse.ok().bodyValue(value));
                })
                .GET("/route/v1/chat/completions", req -> {
                    String q = req.queryParam("question").orElse("tell me a joke");
                    return Mono.fromCallable(() -> chatClient.prompt(q).call().content())
                            .subscribeOn(Schedulers.boundedElastic())
                            .flatMap(value -> ServerResponse.ok().bodyValue(value));
                })
                .build();
    }
}
