package io.github.partmeai.stabilityai;

import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

/**
 * 启动 Stability AI 的 Spring Boot 示例应用。
 *
 * <p>Spring Boot 通过此入口加载Stability AI 模型示例的组件及配置，并注册用于演示模型调用的函数式路由。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-18
 */
@SpringBootApplication
public class SpringAiStabilityAiApplication {

    /**
     * 启动当前示例应用并传递命令行参数。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringAiStabilityAiApplication.class, args);
    }

    /**
     * 函数式路由示例：直接使用 {@link ImageModel}，避免单独引入 spring-ai-client 模块。
     *
     * @param imageModel 执行图片生成的模型
     * @return 包含所声明 HTTP 路由的 Spring 路由函数
     */
    @Bean
    RouterFunction<ServerResponse> routes(ImageModel imageModel) {
        return RouterFunctions.route()
                .GET("/ask", req ->
                        ServerResponse.ok().body(
                                imageModel.call(new ImagePrompt(req.param("question")
                                        .orElse("A mountain at dawn")))))
                .build();
    }
}
