package io.github.partmeai.moonshotai.router;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

/**
 * 函数式路由示例：直接使用 {@link ChatModel}，避免单独引入 ChatClient 模块。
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
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     * @return 包含所声明 HTTP 路由的 Spring 路由函数
     */
    @Bean
    RouterFunction<ServerResponse> routes(ChatModel chatModel) {
        return RouterFunctions.route()
                .GET("/ask", req -> ServerResponse.ok()
                        .body(chatModel.call(req.param("question").orElse("tell me a joke"))))
                .build();
    }
}
