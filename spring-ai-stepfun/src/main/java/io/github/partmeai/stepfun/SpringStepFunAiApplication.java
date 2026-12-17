package io.github.partmeai.stepfun;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 启动 阶跃星辰 的 Spring Boot 示例应用。
 * <p>创建于 2024/4/27 13:29。
 *
 * <p>Spring Boot 通过此入口加载阶跃星辰 模型示例的组件及配置。
 *
 * @author lujun
 * @since 2026-12-17
 */
@SpringBootApplication
public class SpringStepFunAiApplication {
    /**
     * 启动当前示例应用并传递命令行参数。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringStepFunAiApplication.class, args);
    }

}
