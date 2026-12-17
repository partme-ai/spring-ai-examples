# spring-ai-ollama-observation-prometheus

发起 `GET /v1/generate?message=hello`，然后读取 `GET /actuator/prometheus` 查找 `gen_ai` 或 `spring_ai` 模型指标。根目录执行
`python3 -B scripts/verify-ollama.py prometheus`。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-ollama-observation-prometheus -am package
java -jar spring-ai-ollama-observation-prometheus/target/spring-ai-ollama-observation-prometheus-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
