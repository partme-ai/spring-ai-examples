# spring-ai-project-hotel-recommend

`GET /hotels?budget=800&minRating=4&limit=3` 在 1133 条样本上筛选并排序。可指定 `keyword`。设 `explain=true`
生成说明，价格来自样本。根目录运行 `python3 -B scripts/verify-ollama.py hotel`。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-project-hotel-recommend -am package
java -jar spring-ai-project-hotel-recommend/target/spring-ai-project-hotel-recommend-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
