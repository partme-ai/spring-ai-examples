package io.github.partmeai.support;

import org.springframework.ai.util.JsonHelper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;

/**
 * 从版本化的本地手表售后知识库检索当前有效的条款。
 *
 * <p>加载本地政策条目，按业务意图和生效区间选取当前适用版本，供客服回复引用。
 *
 * @author loong10k
 * @since 2026-12-16
 * @see KnowledgeBase.Article
 */
@Component
class KnowledgeBase {
    /**
     * 应用可查询的版本化政策条目。
     */
    private final Article[] articles;

    /**
     * 构造 {@code KnowledgeBase} 实例。
     */
    KnowledgeBase() {
        try {
            String content = new ClassPathResource("watch-policies.json").getContentAsString(StandardCharsets.UTF_8);
            articles = new JsonHelper().fromJson(content, Article[].class);
        } catch (IOException exception) {
            throw new UncheckedIOException("找不到演示知识库", exception);
        }
    }

    /**
     * 只返回在指定日期生效的匹配条款，结束日期不含在有效期内。
     *
     * @param intent 从客户消息和历史推定的业务意图
     * @param date   待计算的日期
     * @return 找到的结果，未找到时为空
     */
    Optional<Article> find(String intent, LocalDate date) {
        return Arrays.stream(articles)
                .filter(a -> a.intent().equals(intent) && !date.isBefore(a.effective()) && date.isBefore(a.until()))
                .max(Comparator.comparing(Article::effective));
    }

    /**
     * 描述向客服提供依据的政策及其生效区间。
     *
     * <p>通过意图和生效区间指明条款何时适用，版本号随客服回复返回以便复查依据。
     *
     * @param intent    从客户消息和历史推定的业务意图
     * @param version   政策或数据版本
     * @param effective 条款开始生效的日期
     * @param until     条款失效的日期
     * @param answer    模型根据本次输入与已知信息生成的答复
     * @author loong10k
     * @since 2026-12-16
     */
    record Article(String intent, String version, LocalDate effective, LocalDate until, String answer) {
    }
}
