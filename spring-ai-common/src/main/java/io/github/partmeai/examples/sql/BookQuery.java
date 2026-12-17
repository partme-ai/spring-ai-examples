package io.github.partmeai.examples.sql;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.util.TablesNamesFinder;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * 限制书目示例的查询范围，实际数据库仍应使用独立的只读账号。
 *
 * <p>将候选 SQL 解析为单条查询，检查语句形态和示例书目表范围。调用方使用校验后的 SQL 执行只读检索。
 *
 * @author loong10k
 * @since 2026-12-16
 * @see net.sf.jsqlparser.parser.CCJSqlParserUtil
 */
public final class BookQuery {
    /**
     * 查询允许访问的表集合。
     */
    private static final Set<String> TABLES = Set.of("authors", "publishers", "books");

    /**
     * 构造 {@code BookQuery} 实例，供当前类内部使用。
     */
    private BookQuery() {
    }

    /**
     * 校验 SQL 是否为允许在书目库上执行的单条只读查询。
     *
     * @param text 待处理的文本内容
     * @return 本次操作得到的 {@code String} 结果
     * @throws IllegalArgumentException 输入不符合书目库只读查询约束时
     */
    public static String check(String text) {
        if (!StringUtils.hasText(text) || text.length() > 4096) {
            throw new IllegalArgumentException("未得到有效的查询");
        }
        String query = text.strip().replaceFirst("(?i)^```(?:sql)?\\s*", "")
                .replaceFirst("```$", "").strip();
        try {
            List<Statement> statements = CCJSqlParserUtil.parseStatements(query);
            if (statements.size() != 1) {
                throw new IllegalArgumentException("不支持多条语句");
            }
            Statement statement = statements.get(0);
            if (!(statement instanceof PlainSelect select)
                    || !(select.getFromItem() instanceof Table)
                    || !CollectionUtils.isEmpty(select.getWithItemsList())
                    || !CollectionUtils.isEmpty(select.getIntoTables())
                    || Objects.nonNull(select.getIntoTempTable())
                    || Objects.nonNull(select.getForUpdate()) || Objects.nonNull(select.getForMode())) {
                throw new IllegalArgumentException("仅接受单条书目查询");
            }
            Set<String> tables = new TablesNamesFinder<>().getTables(statement);
            if (tables.isEmpty() || tables.stream().anyMatch(t -> !TABLES.contains(t.toLowerCase(Locale.ROOT)))) {
                throw new IllegalArgumentException("只能查询示例图书、出版社或作者");
            }
            return query;
        } catch (JSQLParserException ex) {
            throw new IllegalArgumentException("无法解析模型返回的查询", ex);
        }
    }
}
