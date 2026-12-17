package io.github.partmeai.ollama;

import com.datastax.oss.driver.api.core.CqlSession;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 验证 Ollama 示例的 Spring Bean 能够正常装配。
 *
 * <p>以该示例的测试配置创建 Spring 容器，覆盖启动时的依赖注入和组件自动装配。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
@SpringBootTest(properties = "spring.ai.vectorstore.type=none")
class SpringAiOllamaApplicationTests {
    /**
     * 读写和检索文档向量的存储。
     */
    @MockitoBean
    private VectorStore vectorStore;

    /**
     * 当前客服会话及其处理状态。
     */
    @MockitoBean
    private CqlSession session;

    /**
     * 对话消息的存储实现。
     */
    @MockitoBean
    private ChatMemoryRepository memoryRepository;


    /**
     * 验证当前示例的 Spring 应用上下文能够加载。
     */
    @Test
    void contextLoads() {
    }

}
