package io.github.partmeai.anthropic.router;

import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

/**
 * 配置基于 Spring 函数式路由的模型调用示例。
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
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     * @return 包含所声明 HTTP 路由的 Spring 路由函数
     */
    @Bean
    public RouterFunction<ServerResponse> routes(AnthropicChatModel chatModel) {
        return RouterFunctions.route()
                .GET("/route/v1/generate", req ->
                        ServerResponse.ok().body(
                                chatModel.call(req.param("question")
                                        .orElse("tell me a joke"))))
                .GET("/route/v1/prompt", req ->
                        ServerResponse.ok().body(
                                chatModel.call(req.param("question")
                                        .orElse("tell me a joke"))))
                .GET("/route/v1/chat/completions", req ->
                        ServerResponse.ok().body(
                                chatModel.call(req.param("question")
                                        .orElse("tell me a joke"))))
                .build();
    }

}
