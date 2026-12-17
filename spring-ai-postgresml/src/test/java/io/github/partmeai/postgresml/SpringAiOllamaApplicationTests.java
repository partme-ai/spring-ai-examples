package io.github.partmeai.postgresml;

import io.github.partmeai.postgresml.controller.JdbcController;
import io.github.partmeai.postgresml.service.JdbcExampleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * 验证 {@code postgresml} 示例的 Spring Bean 能够正常装配。
 *
 * <p>以该示例的测试配置创建 Spring 容器，覆盖启动时的依赖注入和组件自动装配。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
@SpringBootTest
class SpringAiOllamaApplicationTests {

    /**
     * 待测试或调用的控制器。
     */
    @Autowired
    private JdbcController controller;

    /**
     * 访问示例数据库的 JDBC 操作对象。
     */
    @MockitoBean
    private JdbcExampleService jdbc;

    /**
     * 验证默认设置禁用自定义 SQL。
     */
    @Test
    void customSqlIsOffByDefault() {
        assertEquals(403, controller.executeQuery(Map.of("sql", "SELECT 1")).getStatusCode().value());
        assertEquals(403, controller.executeUpdate(Map.of()).getStatusCode().value());
        verifyNoInteractions(jdbc);
    }

    /**
     * 验证当前示例的 Spring 应用上下文能够加载。
     */
    @Test
    void contextLoads() {
    }

}
