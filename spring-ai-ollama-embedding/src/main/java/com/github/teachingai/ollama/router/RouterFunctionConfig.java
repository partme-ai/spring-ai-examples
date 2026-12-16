package com.github.partmeai.ollama.router;

import com.github.partmeai.ollama.service.IEmbeddingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import jakarta.servlet.http.Part;
import java.util.Objects;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class RouterFunctionConfig {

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
