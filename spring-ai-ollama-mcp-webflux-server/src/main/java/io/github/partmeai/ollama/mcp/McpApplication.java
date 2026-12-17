package io.github.partmeai.ollama.mcp;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * 启动 {@code webflux-server} 方式运行的 Spring AI MCP 示例。
 *
 * <p>Spring Boot 通过此入口加载使用 {@code webflux-server} 传输配置的 MCP 示例的组件及配置，并为模块提供使用当前对话模型的 ChatClient。
 *
 * @author loong10k
 * @since 2026-12-17
 */
@SpringBootApplication
public class McpApplication {

    /**
     * 启动当前示例应用并传递命令行参数。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(McpApplication.class, args);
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
}

