package com.github.partmeai.examples.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 仅在选择了向量数据库的示例中启用，沿用该模块的模型和向量存储。 */
@Configuration(proxyBeanMethods = false)
public class RagConfiguration {
    @Bean
    RagController ragController(VectorStore store, ChatClient.Builder builder) {
        return new RagController(store, builder.build());
    }
}
