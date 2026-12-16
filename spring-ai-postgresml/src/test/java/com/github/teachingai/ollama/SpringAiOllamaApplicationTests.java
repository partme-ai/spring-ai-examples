package com.github.partmeai.postgresml;

import com.github.partmeai.postgresml.controller.JdbcController;
import com.github.partmeai.postgresml.service.JdbcExampleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verifyNoInteractions;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SpringAiOllamaApplicationTests {

    @Autowired
    private JdbcController controller;

    @MockitoBean
    private JdbcExampleService jdbc;

    @Test
    void customSqlIsOffByDefault() {
        assertEquals(403, controller.executeQuery(Map.of("sql", "SELECT 1")).getStatusCode().value());
        assertEquals(403, controller.executeUpdate(Map.of()).getStatusCode().value());
        verifyNoInteractions(jdbc);
    }

    @Test
    void contextLoads() {
    }

}
