package io.github.partmeai.ollama.config;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;

import java.util.Map;

/**
 * 在对话请求中加入重新阅读提示的 Advisor。
 *
 * <p>在请求送往模型前用模板扩展用户消息，帮助模型重新阅读输入。响应阶段保留后续 Advisor 生成的结果。
 *
 * @author luffy
 * @since 2025-08-08
 * @see org.springframework.ai.chat.client.advisor.api.BaseAdvisor
 */
public class ReReadingAdvisor implements BaseAdvisor {

    /**
     * 未单独设置时使用的默认值，表示重新阅读时使用的提示模板。
     */
    private static final String DEFAULT_RE2_ADVISE_TEMPLATE = """
            {re2_input_query}
            Read the question again: {re2_input_query}
            """;

    /**
     * 重新阅读时使用的提示模板。
     */
    private final String re2AdviseTemplate;

    /**
     * 当前会话确认查询的订单引用，初始值为 {@code 0}。
     */
    private int order = 0;

    /**
     * 构造 {@code ReReadingAdvisor} 实例。
     */
    public ReReadingAdvisor() {
        this(DEFAULT_RE2_ADVISE_TEMPLATE);
    }

    /**
     * 使用传入的参数初始化 {@code ReReadingAdvisor}。
     *
     * @param re2AdviseTemplate 重新阅读时使用的提示模板
     */
    public ReReadingAdvisor(String re2AdviseTemplate) {
        this.re2AdviseTemplate = re2AdviseTemplate;
    }

    /**
     * 用重新阅读模板扩展用户消息，并返回更新后的对话请求。
     *
     * @param chatClientRequest 当前在 Advisor 链中传递的请求
     * @param advisorChain      后续 Advisor 调用链
     * @return 用户消息已加入重新阅读提示的请求
     */
    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
        String augmentedUserText = PromptTemplate.builder()
                .template(this.re2AdviseTemplate)
                .variables(Map.of("re2_input_query", chatClientRequest.prompt().getUserMessage().getText()))
                .build()
                .render();

        return chatClientRequest.mutate()
                .prompt(chatClientRequest.prompt().augmentUserMessage(augmentedUserText))
                .build();
    }

    /**
     * 原样转发后续 Advisor 返回的模型响应。
     *
     * @param chatClientResponse 当前在 Advisor 链中传递的响应
     * @param advisorChain       后续 Advisor 调用链
     * @return 原始模型响应
     */
    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        return chatClientResponse;
    }

    /**
     * 返回此组件在 Spring 执行链中的顺序值。
     *
     * @return 此 Advisor 在执行链中的排序值
     */
    @Override
    public int getOrder() {
        return this.order;
    }

    /**
     * 指定当前会话确认查询的订单引用。
     *
     * @param order 当前会话确认查询的订单引用
     * @return 当前配置对象，便于继续设置其他选项
     */
    public ReReadingAdvisor withOrder(int order) {
        this.order = order;
        return this;
    }

}