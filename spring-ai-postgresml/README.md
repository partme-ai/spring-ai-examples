# spring-ai-postgresml

需要启用 PostgresML 的专用数据库。配置 `POSTGRESML_URL`、`POSTGRESML_USER`、`POSTGRESML_PASSWORD`。
`GET /v1/embedding?message=hello` 验证嵌入。自定义 SQL 查询和更新默认关闭。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-postgresml -am package
java -jar spring-ai-postgresml/target/spring-ai-postgresml-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
