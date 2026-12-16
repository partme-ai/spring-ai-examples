package com.github.partmeai.aisql.controller;

import com.github.partmeai.aisql.exception.SqlGenerationException;
import com.github.partmeai.examples.sql.BookQuery;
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

@RestController
public class SqlController {
    @Value("classpath:/schema.sql")
    private Resource ddlResource;

    private final PromptTemplate sqlPromptTemplate;

    private final ChatClient aiClient;
    private final JdbcTemplate jdbcTemplate;

    public SqlController(
            @Value("classpath:/sql-prompt-template.st") Resource sqlPromptTemplateResource,
            ChatClient aiClient,
            JdbcTemplate jdbcTemplate) {
        this.aiClient = aiClient;
        this.jdbcTemplate = jdbcTemplate;
        this.sqlPromptTemplate = new PromptTemplate(sqlPromptTemplateResource);
    }

    @PostMapping(path="/sql")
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

    public record Answer(String sqlQuery, List<Map<String, Object>> results) { }

    public record SqlRequest(String question) {}

}
