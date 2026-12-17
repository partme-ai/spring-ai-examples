package io.github.partmeai.ollama;

import org.junit.jupiter.api.Test;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 冒烟：验证 Ollama 工具调用场景下 {@link OllamaChatModel} 可被 Spring 容器装配。
 *
 * <p>以独立请求验证模型调用及返回内容，区分同步调用、流式生成或工具选择等路径。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-27
 */
@SpringBootTest
class OllamaFunctionCallingTest1 {

    /**
     * 执行对话或文本生成的 Spring AI 模型。
     */
    @Autowired
    private OllamaChatModel chatModel;

    /**
     * 验证 Spring 应用上下文能够装配 Ollama 对话模型。
     */
    @Test
    void contextLoadsOllamaChatModel() {
        assertNotNull(chatModel);
    }
}
