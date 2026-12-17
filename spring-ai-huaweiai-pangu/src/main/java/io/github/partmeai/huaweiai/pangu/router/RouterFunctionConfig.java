package io.github.partmeai.huaweiai.pangu.router;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

/**
 *  配置基于 Spring 函数式路由的模型调用示例。
 *
 * <p>集中注册 {@code GET /ask} 等函数式路由。路由负责提取 HTTP 参数并调用模型客户端。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-16
 */
@Configuration
public class RouterFunctionConfig {

    /**
     * 注册此示例的函数式 HTTP 路由，包括 {@code /ask}。
     *
     * @param chatClient 用于组织和执行对话请求的 Spring AI 客户端
     * @return 包含所声明 HTTP 路由的 Spring 路由函数
     */
    @Bean
    RouterFunction<ServerResponse> routes(ChatClient chatClient) {
        return RouterFunctions.route()
                .GET("/ask", req -> ServerResponse.ok()
                        .body(chatClient
                                .prompt(req.param("question").orElse("tell me a joke"))
                                .call()
                                .content()))
                .build();
    }
}
