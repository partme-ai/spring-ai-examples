# 1、Spring AI 项目实践：自然语言转 SQL 与酒店推荐

> **对外标题**：Spring AI 应用实战（自然语言转 SQL、酒店推荐等综合案例）

## 一、项目概述

> 项目实践第 1 篇（文稿文件：`1、Spring AI 项目实践：自然语言转 SQL 与酒店推荐.md`）。结合 **`spring-ai-sql`**（自然语言 →
> SQL → 查询结果）与 **`spring-ai-project-hotel-recommend`**（筛选酒店、生成推荐理由），展示 Spring AI 在 **数据访问** 与
> **业务编排** 中的落地方式。可选扩展：仓库内另有 **`spring-ai-postgresml`**，可在掌握 JDBC 与 SQL 示例后自行探索向量与 ML 在
> PostgreSQL 侧的集成。

### 1.1 代码地址

**GitHub**：[自然语言转 SQL](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-sql)、[酒店推荐](https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-project-hotel-recommend)

**本地路径**：[`spring-ai-sql/`](../../spring-ai-sql/)、[
`spring-ai-project-hotel-recommend/`](../../spring-ai-project-hotel-recommend/)

### 1.2 核心功能

- **自然语言转 SQL**：根据问题和表结构生成 SQL，校验后查询图书、作者或出版社
- **酒店推荐**：按关键词、预算和评分筛选酒店，根据需要生成推荐理由

**目录**

- [spring-ai-sql：NL2SQL](#31-spring-ai-sqlnl2sql)
- [spring-ai-project-hotel-recommend](#32-spring-ai-project-hotel-recommend)
- [运行与验证](#41-运行与验证)
- [安全与合规](#51-安全与合规)
- [官方文档](#61-官方文档)
- [扩展阅读](#62-扩展阅读)

## 二、技术栈

| 技术栈          | 版本  | 说明                            |
|-----------------|-------|---------------------------------|
| Java            | 17+   | 编程语言                        |
| Spring Boot     | 4.2.0 | 应用框架                        |
| Spring AI       | 2.1.0 | AI 集成框架                     |
| Spring JDBC、H2 | -     | 执行书目查询                    |
| JSqlParser      | -     | 解析和校验模型生成的 SQL        |
| 智谱 AI         | -     | 默认使用 `glm-4-flash` 生成 SQL |
| Ollama          | -     | 根据候选酒店生成推荐理由        |

## 三、实现步骤

### 3.1 spring-ai-sql：NL2SQL

核心类：`io.github.partmeai.aisql.controller.SqlController`

- 注入 **`ChatClient`**，从 **`classpath:/sql-prompt-template.st`** 构造 **`PromptTemplate`**。
- 将 **用户问题** 与 **`schema.sql` DDL** 一并传入模型，得到 **SQL 字符串**。
- 使用 [`BookQuery`](../../spring-ai-common/src/main/java/io/github/partmeai/examples/sql/BookQuery.java) 解析
  SQL。只接受单条书目查询，表名限于 `Authors`、`Publishers` 和 `Books`。校验通过后调用 **`JdbcTemplate.queryForList`**，否则抛出
  **`SqlGenerationException`**。

```java
String query = aiClient.prompt(prompt).call().content();

try {
    query = BookQuery.check(query);
} catch (IllegalArgumentException ex) {
    throw new SqlGenerationException(ex.getMessage());
}
return new Answer(query, jdbcTemplate.queryForList(query));
```

**POST `/sql`**，请求体：`{"question":"..."}`。返回的 `sqlQuery` 是生成的 SQL，`results` 是查询结果。

### 3.2 spring-ai-project-hotel-recommend

项目入口为 **`io.github.partmeai.Main`**。[
`HotelCatalog`](../../spring-ai-project-hotel-recommend/src/main/java/io/github/partmeai/hotel/HotelCatalog.java) 从
`hotel.json` 读取酒店数据，按关键词、预算和最低评分筛选，再按评分从高到低、价格从低到高排序。

[`HotelController`](../../spring-ai-project-hotel-recommend/src/main/java/io/github/partmeai/hotel/HotelController.java)
提供 **`GET /hotels`** 接口。默认只返回筛选结果。设置 `explain=true` 且有符合条件的酒店时，才通过 `ChatClient` 调用 Ollama
生成推荐理由。

## 四、测试方法

### 4.1 运行与验证

两个示例默认都使用 8080 端口，分别启动。以下命令在仓库根目录执行。

`spring-ai-sql` 默认使用智谱的兼容接口，启动前设置 `ZHIPUAI_API_KEY`。数据库使用内置的 H2。

```bash
# 在仓库根目录执行
mvn -pl spring-ai-sql -am package
java -jar spring-ai-sql/target/spring-ai-sql-1.0.0-SNAPSHOT.jar
```

```bash
curl -X POST "http://localhost:8080/sql" \
  -H "Content-Type: application/json" \
  -d '{"question":"统计 Books 表中的图书总数，只返回 SQL"}'
```

示例数据中有 9 本书。验证后停止 SQL 应用，再启动酒店推荐模块。

```bash
mvn -pl spring-ai-project-hotel-recommend -am package
java -jar spring-ai-project-hotel-recommend/target/spring-ai-project-hotel-recommend-1.0.0-SNAPSHOT.jar
```

查询北京酒店，预算不超过 800 元，评分不低于 4 分，最多返回 3 家。

```bash
curl -G "http://localhost:8080/hotels" \
  --data-urlencode "keyword=北京" \
  -d "budget=800" -d "minRating=4" -d "limit=3" -d "explain=true"
```

`hotels` 是酒店列表，`explanation` 是推荐理由。生成推荐理由前需启动 Ollama 并准备好 `OLLAMA_CHAT_MODEL` 指定的模型，默认使用
`qwen3:0.6b`。

## 五、最佳实践

### 5.1 安全与合规

NL2SQL 在生产中必须： **权限收敛**、 **SQL 审计**、 **只读数据源** 或 **受限 Schema**，本示例仅作学习演示。

## 六、相关资源

### 6.1 官方文档

- [ChatClient](https://docs.spring.io/spring-ai/reference/api/chatclient.html)
- [Prompt](https://docs.spring.io/spring-ai/reference/api/prompt.html)

### 6.2 扩展阅读

-
上一篇：[模型微调：参数高效微调、蒸馏、偏好优化与强化学习](../3-Spring%20AI%20增强扩展/07-模型微调与训练/44、Spring%20AI%20增强扩展：模型微调：参数高效微调、蒸馏、偏好优化与强化学习.md)
- [docs/README.md](../README.md) 总目录
