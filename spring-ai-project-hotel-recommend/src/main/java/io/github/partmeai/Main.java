package io.github.partmeai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 启动 {@code project hotel recommend} 的 Spring Boot 示例应用。
 *
 * <p>Spring Boot 通过此入口加载当前 Spring AI 示例的组件及配置。
 *
 * @author luffy
 * @since 2025-09-10
 */
@SpringBootApplication
public class Main {
    /**
     * 启动当前示例应用并传递命令行参数。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}
