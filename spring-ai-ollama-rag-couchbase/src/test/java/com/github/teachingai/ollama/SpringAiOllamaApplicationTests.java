package com.github.partmeai.ollama;

import org.junit.jupiter.api.Test;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.ai.vectorstore.type=none")
class SpringAiOllamaApplicationTests {
    @MockitoBean
    private VectorStore vectorStore;


    @Test
    void contextLoads() {
    }

}
