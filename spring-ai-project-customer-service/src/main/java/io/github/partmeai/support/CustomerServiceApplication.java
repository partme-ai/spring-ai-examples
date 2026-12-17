package io.github.partmeai.support;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 智能手表客服示例。默认只使用本地合成订单与政策。
 *
 * <p>Spring Boot 通过此入口加载提供规则基线和可选模型预测的智能客服示例的组件及配置。
 *
 * @author loong10k
 * @since 2026-12-16
 */
@SpringBootApplication
public class CustomerServiceApplication {
    /**
     * 启动当前示例应用并传递命令行参数。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }
}
