package io.github.partmeai.aisql.controller;

import io.github.partmeai.aisql.exception.SqlGenerationException;
import io.github.partmeai.examples.sql.BookQuery;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 提供自然语言转 SQL 的查询接口。
 *
 * <p>将用户问题和书目表结构发送给模型，检查返回语句后再交给本地查询组件。响应携带生成的 SQL 与查询结果。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
@RestController
public class SqlController {
    /**
     * 生成只读 SQL 所使用的提示模板。
     */
    private final PromptTemplate sqlPromptTemplate;
    /**
     * 用于调用模型的客户端。
     */
    private final ChatClient aiClient;
    /**
     * 执行 JDBC 查询的 Spring 模板。
     */
    private final JdbcTemplate jdbcTemplate;
    /**
     * 向模型描述数据库结构的 DDL 资源。
     */
    @Value("classpath:/schema.sql")
    private Resource ddlResource;

    /**
     * 使用传入的参数初始化 {@code SqlController}。
     *
     * @param sqlPromptTemplateResource 自然语言转 SQL 的提示词资源
     * @param aiClient                  用于调用模型的客户端
     * @param jdbcTemplate              执行 JDBC 查询的 Spring 模板
     */
    public SqlController(
            @Value("classpath:/sql-prompt-template.st") Resource sqlPromptTemplateResource,
            ChatClient aiClient,
            JdbcTemplate jdbcTemplate) {
        this.aiClient = aiClient;
        this.jdbcTemplate = jdbcTemplate;
        this.sqlPromptTemplate = new PromptTemplate(sqlPromptTemplateResource);
    }

    /**
     * 根据自然语言问题生成并执行受约束的书目查询。对应路径片段为 {@code /sql}。
     *
     * @param sqlRequest 包含自然语言问题的查询请求
     * @return 本次操作得到的 {@code Answer} 结果
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    @PostMapping(path = "/sql")
    public Answer sql(@RequestBody SqlRequest sqlRequest) throws IOException {
        String schema = ddlResource.getContentAsString(StandardCharsets.UTF_8);
        Prompt prompt = sqlPromptTemplate.create(Map.of("question", sqlRequest.question(), "ddl", schema));
        String query = aiClient.prompt(prompt).call().content();

        try {
            query = BookQuery.check(query);
        } catch (IllegalArgumentException ex) {
            throw new SqlGenerationException(ex.getMessage());
        }
        return new Answer(query, jdbcTemplate.queryForList(query));
    }

    /**
     * 承载实际生成的 SQL 与执行结果。
     *
     * <p>同时保留模型生成的查询语句和实际查询结果，便于调用方核对返回数据。
     *
     * @param sqlQuery 用于检索的 SQL 文本
     * @param results  本次处理得到的结果列表
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-04-16
     */
    public record Answer(String sqlQuery, List<Map<String, Object>> results) {
    }

    /**
     * 承载待转换成查询语句的自然语言问题。
     *
     * <p>仅承载用户的自然语言问题，所生成的 SQL 由服务校验后再交给查询组件。
     *
     * @param question 用户希望模型或查询接口处理的问题
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-04-06
     */
    public record SqlRequest(String question) {
    }

}
