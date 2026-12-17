package io.github.partmeai.ollama;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

/**
 * 启动 华为 AI Gallery 的 Spring Boot 示例应用。
 *
 * <p>Spring Boot 通过此入口加载本机 Ollama 聊天、嵌入或语音示例的组件及配置，并为模块提供使用当前对话模型的 ChatClient、注册用于演示模型调用的函数式路由。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
@SpringBootApplication
public class SpringAiGemmaApplication {

    /**
     * 启动当前示例应用并传递命令行参数。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringAiGemmaApplication.class, args);
    }

    /**
     * 使用容器提供的对话模型构建客户端。
     *
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     * @return 示例使用的对话客户端
     */
    @Bean
    ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }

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
