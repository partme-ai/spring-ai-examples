package io.github.partmeai.examples.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 仅在选择了向量数据库的示例中启用，沿用该模块的模型和向量存储。
 *
 * <p>由应用注入所选的向量存储及对话客户端构建器，再装配共用 RAG 控制器。后端选型和连接配置由示例模块负责。
 *
 * @author loong10k
 * @since 2026-12-16
 * @see RagController
 */
@Configuration(proxyBeanMethods = false)
public class RagConfiguration {
    /**
     * 装配共用 RAG 接口并注入向量存储与对话客户端。
     *
     * @param store   保存与检索文档向量的存储
     * @param builder 用于装配组件的构建器
     * @return 本次操作得到的 {@code RagController} 结果
     */
    @Bean
    RagController ragController(VectorStore store, ChatClient.Builder builder) {
        return new RagController(store, builder.build());
    }
}
