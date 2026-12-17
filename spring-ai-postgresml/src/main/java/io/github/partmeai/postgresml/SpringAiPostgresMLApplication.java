package io.github.partmeai.postgresml;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 启动 {@code postgresml} 的 Spring Boot 示例应用。
 *
 * <p>Spring Boot 通过此入口加载当前 Spring AI 示例的组件及配置。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2026-04-05
 */
@SpringBootApplication
public class SpringAiPostgresMLApplication {

    /**
     * 启动当前示例应用并传递命令行参数。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringAiPostgresMLApplication.class, args);
    }
}
