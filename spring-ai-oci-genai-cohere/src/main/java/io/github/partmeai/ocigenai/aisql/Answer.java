package io.github.partmeai.ocigenai.aisql;

import java.util.List;
import java.util.Map;

/**
 * 承载实际生成的 SQL 与执行结果。
 *
 * <p>同时保留模型生成的查询语句和实际查询结果，便于调用方核对返回数据。
 *
 * @param sqlQuery 用于检索的 SQL 文本
 * @param results  本次处理得到的结果列表
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
public record Answer(String sqlQuery, List<Map<String, Object>> results) {
}
