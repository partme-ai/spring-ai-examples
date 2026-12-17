package io.github.partmeai.amazon.bedrock;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * 启动 Amazon Bedrock 的 Spring Boot 示例应用。
 *
 * <p>Spring Boot 通过此入口加载Amazon Bedrock 模型示例的组件及配置，并为模块提供使用当前对话模型的 ChatClient。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2026-04-05
 */
@SpringBootApplication
public class SpringAiAmazonBedrockApplication {

    /**
     * 启动当前示例应用并传递命令行参数。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringAiAmazonBedrockApplication.class, args);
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
