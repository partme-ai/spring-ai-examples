package io.github.partmeai.ollama;

import io.github.partmeai.examples.rag.RagConfiguration;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * 启动使用 cassandra 向量存储的检索增强问答示例。
 *
 * <p>Spring Boot 通过此入口加载使用 {@code cassandra} 向量存储的检索增强生成示例的组件及配置，并为模块提供使用当前对话模型的 ChatClient。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
@SpringBootApplication
@Import(RagConfiguration.class)
public class SpringAiOllamaApplication {

    /**
     * 启动当前示例应用并传递命令行参数。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringAiOllamaApplication.class, args);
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
