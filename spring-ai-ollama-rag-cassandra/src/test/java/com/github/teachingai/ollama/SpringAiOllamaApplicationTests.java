package com.github.partmeai.ollama;

import com.datastax.oss.driver.api.core.CqlSession;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.ai.vectorstore.type=none")
class SpringAiOllamaApplicationTests {
    @MockitoBean
    private VectorStore vectorStore;

    @MockitoBean
    private CqlSession session;

    @MockitoBean
    private ChatMemoryRepository memoryRepository;


    @Test
    void contextLoads() {
    }

}
