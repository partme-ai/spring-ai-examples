# spring-ai-ollama-mcp-webflux-server

先启动 server（8092），再启动 client（8102）。服务端通过 `/mcp` 暴露 `weekday`，客户端 `MCP_SERVER_URL` 默认指向本机服务端。

```bash
curl -fsS http://127.0.0.1:8102/examples/mcp/tools
curl -fsS "http://127.0.0.1:8102/examples/mcp/weekday?date=2026-12-16"
```

预期返回 `WEDNESDAY`。根目录执行 `python3 -B scripts/verify-mcp.py` 自动验证两对进程。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-ollama-mcp-webflux-server -am package
java -jar spring-ai-ollama-mcp-webflux-server/target/spring-ai-ollama-mcp-webflux-server-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
