package io.github.partmeai.ollama.router;

import io.github.partmeai.ollama.service.IEmbeddingService;
import jakarta.servlet.http.Part;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.Objects;

/**
 * 配置基于 Spring 函数式路由的模型调用示例。
 *
 * <p>集中注册 {@code GET /route/v1/embedding}、{@code POST /route/v1/embedding} 等函数式路由。路由负责提取 HTTP 参数并调用模型客户端。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-05-05
 */
@Configuration
public class RouterFunctionConfig {

    /**
     * 注册此示例的函数式 HTTP 路由，包括 {@code /route/v1/embedding}。
     *
     * @param embeddingService 组织向量生成请求的服务
     * @return 包含所声明 HTTP 路由的 Spring 路由函数
     */
    @Bean
    RouterFunction<ServerResponse> routes(IEmbeddingService embeddingService) {
        return RouterFunctions.route()
                .GET("/route/v1/embedding", req ->
                        ServerResponse.ok().body(
                                embeddingService.embedding(req.param("text").orElse("tell me a joke"))))
                .POST("/route/v1/embedding", req -> {

                    Part file = req.multipartData().getFirst("file");
                    if (Objects.isNull(file) || file.getSize() == 0) {
                        return ServerResponse.badRequest().build();
                    }
                    return ServerResponse.ok().body(embeddingService.embedding(file));

                })
                .build();
    }

}
