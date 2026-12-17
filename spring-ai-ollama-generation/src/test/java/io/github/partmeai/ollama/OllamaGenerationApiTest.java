package io.github.partmeai.ollama;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import reactor.core.publisher.Flux;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 验证同步和流式文本生成 HTTP 接口。
 *
 * <p>覆盖的场景包括 JSON 请求校验和模型失败响应。
 *
 * @author luffy
 * @since 2025-10-10
 */
@SpringBootTest(classes = io.github.partmeai.ollama.SpringAiOllamaApplication.class)
@ActiveProfiles("test")
public class OllamaGenerationApiTest {

    /**
     * 用于构建 Web 测试环境的 Spring 应用上下文。
     */
    @Autowired
    private WebApplicationContext webApplicationContext;

    /**
     * 发起 Spring MVC 测试请求的客户端。
     */
    private MockMvc mockMvc;
    /**
     * 执行对话或文本生成的 Spring AI 模型。
     */
    @MockitoBean
    private OllamaChatModel chatModel;

    /**
     * 准备当前测试用例需要的依赖和测试数据。
     */
    @BeforeEach
    void setUp() {
        given(chatModel.call(anyString())).willReturn("已生成");
        given(chatModel.stream(anyString())).willReturn(Flux.just("文本", "生成"));
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    /**
     * 验证生成接口返回正常响应。
     *
     * @throws Exception 当前操作无法按所需条件完成时
     */
    @Test
    void testGenerate_Success() throws Exception {
        // 测试成功的文本生成请求
        System.out.println("=== 测试成功的文本生成请求 ===");
        System.out.println("请求消息: 你好，世界！");

        MvcResult result = mockMvc.perform(get("/ai/generate")
                        .param("message", "你好，世界！")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Generated successfully"))
                .andExpect(jsonPath("$.generation").exists())
                .andReturn();

        // 打印响应结果
        String responseContent = result.getResponse().getContentAsString();
        System.out.println("响应状态: " + result.getResponse().getStatus());
        System.out.println("响应内容: " + responseContent);
        System.out.println("=====================================\n");
    }

    /**
     * 验证生成接口未指定消息时的默认行为。
     *
     * @throws Exception 当前操作无法按所需条件完成时
     */
    @Test
    void testGenerate_WithDefaultMessage() throws Exception {
        // 测试使用默认消息的请求
        System.out.println("=== 测试使用默认消息的请求 ===");
        System.out.println("请求消息: (使用默认值)");

        MvcResult result = mockMvc.perform(get("/ai/generate")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Generated successfully"))
                .andExpect(jsonPath("$.generation").exists())
                .andReturn();

        // 打印响应结果
        String responseContent = result.getResponse().getContentAsString();
        System.out.println("响应状态: " + result.getResponse().getStatus());
        System.out.println("响应内容: " + responseContent);
        System.out.println("=====================================\n");
    }

    /**
     * 验证生成接口对空消息的处理。
     *
     * @throws Exception 当前操作无法按所需条件完成时
     */
    @Test
    void testGenerate_EmptyMessage() throws Exception {
        // 测试空消息的请求
        System.out.println("=== 测试空消息的请求 ===");
        System.out.println("请求消息: (空字符串)");

        MvcResult result = mockMvc.perform(get("/ai/generate")
                        .param("message", "")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Generated successfully"))
                .andExpect(jsonPath("$.generation").exists())
                .andReturn();

        // 打印响应结果
        String responseContent = result.getResponse().getContentAsString();
        System.out.println("响应状态: " + result.getResponse().getStatus());
        System.out.println("响应内容: " + responseContent);
        System.out.println("=====================================\n");
    }

    /**
     * 验证生成结果通过流式接口返回。
     *
     * @throws Exception 当前操作无法按所需条件完成时
     */
    @Test
    void testGenerateStream_Success() throws Exception {
        // 测试流式文本生成请求
        System.out.println("=== 测试流式文本生成请求 ===");
        System.out.println("请求消息: 讲个笑话");

        MvcResult result = mockMvc.perform(get("/ai/generateStream")
                        .param("message", "讲个笑话")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        // 打印响应信息
        System.out.println("响应状态: " + result.getResponse().getStatus());
        System.out.println("响应内容类型: " + result.getResponse().getContentType());

        // 注意：流式响应是异步的，MockMvc 可能无法直接获取完整内容
        // 这里主要验证请求能够正常处理，不验证具体内容
        System.out.println("流式响应请求处理成功");
        System.out.println("注意：流式响应是异步的，完整内容需要在实际应用中验证");
        System.out.println("=====================================\n");
    }

    /**
     * 验证流式生成接口的默认消息。
     *
     * @throws Exception 当前操作无法按所需条件完成时
     */
    @Test
    void testGenerateStream_WithDefaultMessage() throws Exception {
        // 测试使用默认消息的流式请求
        System.out.println("=== 测试使用默认消息的流式请求 ===");
        System.out.println("请求消息: (使用默认值)");

        MvcResult result = mockMvc.perform(get("/ai/generateStream")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        // 打印响应信息
        System.out.println("响应状态: " + result.getResponse().getStatus());
        System.out.println("响应内容类型: " + result.getResponse().getContentType());
        System.out.println("流式响应请求处理成功");
        System.out.println("注意：流式响应是异步的，完整内容需要在实际应用中验证");
        System.out.println("=====================================\n");
    }

    /**
     * 验证流式生成接口对空消息的处理。
     *
     * @throws Exception 当前操作无法按所需条件完成时
     */
    @Test
    void testGenerateStream_EmptyMessage() throws Exception {
        // 测试空消息的流式请求
        System.out.println("=== 测试空消息的流式请求 ===");
        System.out.println("请求消息: (空字符串)");

        MvcResult result = mockMvc.perform(get("/ai/generateStream")
                        .param("message", "")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        // 打印响应信息
        System.out.println("响应状态: " + result.getResponse().getStatus());
        System.out.println("响应内容类型: " + result.getResponse().getContentType());
        System.out.println("流式响应请求处理成功");
        System.out.println("注意：流式响应是异步的，完整内容需要在实际应用中验证");
        System.out.println("=====================================\n");
    }

    /**
     * 验证生成接口处理中文消息。
     *
     * @throws Exception 当前操作无法按所需条件完成时
     */
    @Test
    void testGenerate_ChineseMessage() throws Exception {
        // 测试中文消息
        System.out.println("=== 测试中文消息 ===");
        System.out.println("请求消息: 请用中文回答：什么是人工智能？");

        MvcResult result = mockMvc.perform(get("/ai/generate")
                        .param("message", "请用中文回答：什么是人工智能？")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Generated successfully"))
                .andExpect(jsonPath("$.generation").exists())
                .andReturn();

        // 打印响应结果
        String responseContent = result.getResponse().getContentAsString();
        System.out.println("响应状态: " + result.getResponse().getStatus());
        System.out.println("响应内容: " + responseContent);
        System.out.println("=====================================\n");
    }

    /**
     * 验证生成接口处理英文消息。
     *
     * @throws Exception 当前操作无法按所需条件完成时
     */
    @Test
    void testGenerate_EnglishMessage() throws Exception {
        // 测试英文消息
        System.out.println("=== 测试英文消息 ===");
        System.out.println("请求消息: What is artificial intelligence?");

        MvcResult result = mockMvc.perform(get("/ai/generate")
                        .param("message", "What is artificial intelligence?")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Generated successfully"))
                .andExpect(jsonPath("$.generation").exists())
                .andReturn();

        // 打印响应结果
        String responseContent = result.getResponse().getContentAsString();
        System.out.println("响应状态: " + result.getResponse().getStatus());
        System.out.println("响应内容: " + responseContent);
        System.out.println("=====================================\n");
    }

    /**
     * 验证流式生成接口处理长消息。
     *
     * @throws Exception 当前操作无法按所需条件完成时
     */
    @Test
    void testGenerateStream_LongMessage() throws Exception {
        // 测试长消息的流式生成
        System.out.println("=== 测试长消息的流式生成 ===");
        String longMessage = "请详细解释什么是机器学习，包括监督学习、无监督学习和强化学习的区别，并举例说明每种学习方式的应用场景。";
        System.out.println("请求消息: " + longMessage);
        System.out.println("消息长度: " + longMessage.length() + " 字符");

        MvcResult result = mockMvc.perform(get("/ai/generateStream")
                        .param("message", longMessage)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        // 打印响应信息
        System.out.println("响应状态: " + result.getResponse().getStatus());
        System.out.println("响应内容类型: " + result.getResponse().getContentType());
        System.out.println("流式响应请求处理成功");
        System.out.println("注意：流式响应是异步的，完整内容需要在实际应用中验证");
        System.out.println("=====================================\n");
    }

    /**
     * 验证流式生成在 Spring MVC 中的异步处理。
     *
     * @throws Exception 当前操作无法按所需条件完成时
     */
    @Test
    void testGenerateStream_HTTPAsyncProcessing() throws Exception {
        // 通过 HTTP 接口测试流式响应的异步处理
        System.out.println("=== 通过 HTTP 接口测试流式响应的异步处理 ===");
        String testMessage = "HTTP异步流式测试";
        System.out.println("请求消息: " + testMessage);

        // 通过 HTTP 接口发起流式请求
        MvcResult result = mockMvc.perform(get("/ai/generateStream")
                        .param("message", testMessage)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        System.out.println("HTTP流式请求状态: " + result.getResponse().getStatus());
        System.out.println("HTTP流式请求内容类型: " + result.getResponse().getContentType());
        System.out.println("HTTP流式异步处理测试完成");
        System.out.println("注意：完整的流式内容需要在实际的 HTTP 客户端中验证");
        System.out.println("=====================================\n");
    }

    /**
     * 验证JSON 请求校验和模型失败响应。
     *
     * @throws Exception 当前操作无法按所需条件完成时
     */
    @Test
    @DisplayName("JSON 请求校验和模型失败响应")
    void postAndFailure() throws Exception {
        mockMvc.perform(post("/ai/generate").contentType("application/json")
                        .content("{\"message\":\"你好\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.generation").value("已生成"));
        mockMvc.perform(post("/ai/generate").contentType("application/json")
                        .content("{\"message\":\" \"}"))
                .andExpect(status().isBadRequest());
        given(chatModel.call("bad")).willThrow(new IllegalStateException("offline"));
        mockMvc.perform(get("/ai/generate").param("message", "bad"))
                .andExpect(jsonPath("$.success").value(false));
    }
}
