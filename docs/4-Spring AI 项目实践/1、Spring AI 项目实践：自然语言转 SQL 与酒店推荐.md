# 1、Spring AI 项目实践：自然语言转 SQL 与酒店推荐

> **对外标题**：Spring AI 应用实战（自然语言转 SQL、酒店推荐等综合案例）

## 一、项目概述

> 项目实践第 1 篇（文稿文件：`1、Spring AI 项目实践：自然语言转 SQL 与酒店推荐.md`）。结合 **`spring-ai-sql`**（自然语言 → SQL → 查询结果）与 **`spring-ai-project-hotel-recommend`**（综合入口占位），展示 Spring AI 在 **数据访问** 与 **业务编排** 中的落地方式。可选扩展：仓库内另有 **`spring-ai-postgresml`**，可在掌握 JDBC 与 SQL 示例后自行探索向量与 ML 在 PostgreSQL 侧的集成。

### 1.1 目录

- [spring-ai-sql：NL2SQL](#21-spring-ai-sqlnl2sql)
- [spring-ai-project-hotel-recommend](#22-spring-ai-project-hotel-recommend)
- [运行与验证](#31-运行与验证)
- [安全与合规](#41-安全与合规)
- [官方文档](#51-官方文档)
- [扩展阅读](#52-扩展阅读)

## 二、实现步骤

### 2.1 spring-ai-sql：NL2SQL

核心类：`com.github.partmeai.aisql.controller.SqlController`

- 注入 **`ChatClient`**，从 **`classpath:/sql-prompt-template.st`** 构造 **`PromptTemplate`**。  
- 将 **用户问题** 与 **`schema.sql` DDL** 一并传入模型，得到 **SQL 字符串**。  
- **仅当** 生成语句以 `select`（忽略大小写）开头时，使用 **`JdbcTemplate.queryForList`** 执行；否则抛出 **`SqlGenerationException`**，防止随意写操作。

```java
String query = aiClient.prompt(prompt).call().content();
if (query.toLowerCase().startsWith("select")) {
    return new Answer(query, jdbcTemplate.queryForList(query));
}
throw new SqlGenerationException(query);
```

**POST `/sql`**，请求体：`{"question":"..."}`。

### 2.2 spring-ai-project-hotel-recommend

当前入口为 **`com.github.partmeai.Main`**，为 **占位演示**（打印循环），尚未接入 Spring AI；可作为后续 **酒店推荐等业务** 的聚合模块骨架。扩展时建议：引入 Spring Boot 启动类、领域服务与 `ChatClient`/`VectorStore` 等 Bean，并复用父工程 **Spring AI** 版本。

## 三、测试方法

### 3.1 运行与验证

```bash
cd spring-ai-sql
mvn spring-boot:run
```

```bash
curl -X POST "http://localhost:8080/sql" \
  -H "Content-Type: application/json" \
  -d '{"question":"列出所有用户"}'
```

（端口与数据库以模块 `application` 配置为准。）

```bash
cd spring-ai-project-hotel-recommend
mvn -q compile exec:java -Dexec.mainClass="com.github.partmeai.Main"
```

（当前仅验证占位 `main` 输出；与 Spring AI 联调需在模块内新增 Boot 应用与业务代码。）

## 四、最佳实践

### 4.1 安全与合规

NL2SQL 在生产中必须：**权限收敛**、**SQL 审计**、**只读数据源** 或 **受限 Schema**，本示例仅作学习演示。

## 五、相关资源

### 5.1 官方文档

- [ChatClient](https://docs.spring.io/spring-ai/reference/api/chatclient.html)  
- [Prompt](https://docs.spring.io/spring-ai/reference/api/prompt.html)

### 5.2 扩展阅读

- 上一篇：[模型微调：参数高效微调、蒸馏、偏好优化与强化学习](../3-Spring%20AI%20增强扩展/07-模型微调与训练/44、Spring%20AI%20增强扩展：模型微调：参数高效微调、蒸馏、偏好优化与强化学习.md)  
- [docs/README.md](../README.md) 总目录
