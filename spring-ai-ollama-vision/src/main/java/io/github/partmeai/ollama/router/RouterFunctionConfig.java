package io.github.partmeai.ollama.router;

import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.Duration;

/**
 * 配置基于 Spring 函数式路由的模型调用示例。
 *
 * <p>集中注册 {@code GET /generate}、{@code GET /prompt}、{@code GET /chat}、{@code GET /reactive/generate}、{@code GET /reactive/stream} 等函数式路由。路由负责提取 HTTP 参数并调用模型客户端。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-05-05
 */
@Configuration
public class RouterFunctionConfig {

    /**
     * 注册此示例的函数式 HTTP 路由，包括 {@code /generate}、{@code /prompt}、{@code /chat}、{@code /reactive/generate}、{@code /reactive/stream}。
     *
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     * @return 包含所声明 HTTP 路由的 Spring 路由函数
     */
    @Bean
    RouterFunction<ServerResponse> routes(OllamaChatModel chatModel) {
        return RouterFunctions.route()
                .GET("/generate", req ->
                        ServerResponse.ok().body(
                                chatModel.call(req.param("message")
                                        .orElse("tell me a joke"))))
                .GET("/prompt", req -> {
                    PromptTemplate promptTemplate = new PromptTemplate("Tell me a {adjective} joke about {topic}");
                    Prompt prompt = new Prompt(new UserMessage(req.param("prompt").orElse("Tell me a joke")));
                    return ServerResponse.ok().body(chatModel.call(prompt));
                })
                .GET("/chat", req -> {
                    Prompt prompt = new Prompt(new UserMessage(req.param("message").orElse("Tell me a joke")));
                    return ServerResponse.ok().body(chatModel.stream(prompt));
                })
                .GET("/reactive/generate", req -> {
                    String message = req.param("message").orElse("tell me a joke");
                    return ServerResponse.ok().body(
                            Mono.fromCallable(() -> chatModel.call(message))
                    );
                })
                .GET("/reactive/stream", req -> {
                    Prompt prompt = new Prompt(new UserMessage(req.param("message").orElse("Tell me a joke")));
                    return ServerResponse.ok().body(
                            chatModel.stream(prompt)
                                    .delayElements(Duration.ofMillis(100))
                    );
                })
                .build();
    }

}
