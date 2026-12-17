package io.github.partmeai.amazon.bedrock;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 验证 Amazon Bedrock 示例的 Spring Bean 能够正常装配。
 *
 * <p>以该示例的测试配置创建 Spring 容器，覆盖启动时的依赖注入和组件自动装配。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-18
 */
@SpringBootTest
class SpringAiAzureOpenaiApplicationTests {

    /**
     * 验证当前示例的 Spring 应用上下文能够加载。
     */
    @Test
    void contextLoads() {
    }

}
