package io.github.partmeai.baidu.qianfan;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * 启动 百度千帆 的 Spring Boot 示例应用。
 *
 * <p>Spring Boot 通过此入口加载百度千帆 模型示例的组件及配置，并为模块提供使用当前对话模型的 ChatClient。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-18
 */
@SpringBootApplication
public class SpringAiBaiduAiQianfanApplication {

    /**
     * 启动当前示例应用并传递命令行参数。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringAiBaiduAiQianfanApplication.class, args);
    }

    /**
     * 供路由与演示使用的 {@link ChatClient}（基于千帆 {@link ChatModel} 实现）。
     *
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     * @return 示例使用的对话客户端
     */
    @Bean
    ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}
