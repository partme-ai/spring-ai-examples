package io.github.partmeai.openai.config;

import io.github.partmeai.openai.service.MockWeatherService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

/**
 * 提供当前测试所需的 Spring 容器配置。
 *
 * <p>集中注册当前示例可用的应用内工具或支持组件，供 Spring 容器在测试或运行时装配。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
@Configuration
public class Config {

    /**
     * 注册示例使用的备用天气工具。
     *
     * @return 本次操作得到的 {@code Function<MockWeatherService.Request, MockWeatherService.Response>} 结果
     */
    @Bean
    @Description("Get the weather in location") // function description
    public Function<MockWeatherService.Request, MockWeatherService.Response> weatherFunction1() {
        return new MockWeatherService();
    }

}
