# spring-ai-huaweiai-gallery

使用 `spring-ai-starter-model-openai`。需要指定可用的 OpenAI 兼容网关和模型，默认 localhost:8000 仅为示例地址。

配置变量包括 `HUAWEIAI_GALLERY_API_KEY`、`HUAWEIAI_GALLERY_BASE_URL`、`HUAWEIAI_GALLERY_MODEL`、
`HUAWEIAI_GALLERY_EMBED_MODEL`。请按服务实际能力设置嵌入模型。

应用入口包括 `/ask?question=hello`。

在仓库根目录执行。运行前先查阅[模型、服务配置与验收指南](../docs/upgrade-acceptance.md)。

```bash
mvn -pl spring-ai-huaweiai-gallery -am package
java -jar spring-ai-huaweiai-gallery/target/spring-ai-huaweiai-gallery-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```
