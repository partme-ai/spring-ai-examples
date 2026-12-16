package com.github.partmeai.ollama;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import com.github.partmeai.examples.rag.RagConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Import(RagConfiguration.class)
public class SpringAiOllamaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiOllamaApplication.class, args);
    }


    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
