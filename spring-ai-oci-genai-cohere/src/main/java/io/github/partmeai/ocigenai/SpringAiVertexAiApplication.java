package io.github.partmeai.ocigenai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 启动 Cohere 的 Spring Boot 示例应用。
 *
 * <p>Spring Boot 通过此入口加载Cohere 模型示例的组件及配置，并为模块提供使用当前对话模型的 ChatClient。
 *
 * @author luffy
 * @since 2025-09-10
 */
@SpringBootApplication
public class SpringAiVertexAiApplication {

    /**
     * 启动当前示例应用并传递命令行参数。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringAiVertexAiApplication.class, args);
    }


    /**
     * 使用容器提供的对话模型构建客户端。
     *
     * @param builder 用于装配组件的构建器
     * @return 示例使用的对话客户端
     */
    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
