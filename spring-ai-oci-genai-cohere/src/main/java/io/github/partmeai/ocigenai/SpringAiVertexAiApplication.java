package io.github.partmeai.ocigenai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringAiVertexAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiVertexAiApplication.class, args);
    }


    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
