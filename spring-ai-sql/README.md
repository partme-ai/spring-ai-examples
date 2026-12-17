# spring-ai-sql

`POST /sql` 传 `{"question":"How many books are there?"}`。配置 `ZHIPUAI_API_KEY`、`ZHIPUAI_BASE_URL`、`ZHIPUAI_MODEL`。本地
H2 含 9 本书。可运行 `python3 -B scripts/verify-ollama.py sql` 用本地兼容端点验收。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-sql -am package
java -jar spring-ai-sql/target/spring-ai-sql-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
