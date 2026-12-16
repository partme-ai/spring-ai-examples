package com.github.partmeai.support;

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

/** 从版本化的本地手表售后知识库检索当前有效的条款。 */
@Component
class KnowledgeBase {
    private final Article[] articles;

    record Article(String intent, String version, LocalDate effective, LocalDate until, String answer) {
    }

    KnowledgeBase() {
        try {
            String content = new ClassPathResource("watch-policies.json").getContentAsString(StandardCharsets.UTF_8);
            articles = new JsonHelper().fromJson(content, Article[].class);
        } catch (IOException exception) {
            throw new UncheckedIOException("找不到演示知识库", exception);
        }
    }

    /** 只返回在指定日期生效的匹配条款，结束日期不含在有效期内。 */
    Optional<Article> find(String intent, LocalDate date) {
        return Arrays.stream(articles)
                .filter(a -> a.intent().equals(intent) && !date.isBefore(a.effective()) && date.isBefore(a.until()))
                .max(Comparator.comparing(Article::effective));
    }
}
