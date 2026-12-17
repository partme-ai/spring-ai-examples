package io.github.partmeai.ollama.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 配置示例 Web 应用的拦截器或跨域规则。
 *
 * <p>为示例 Web 应用集中注册 MVC 扩展。具体拦截范围或跨域规则由对应的配置方法定义。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-05-05
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {


    /**
     * 向 Web 应用注册请求拦截器。
     *
     * @param registry 注册和读取运行指标的计量注册表
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 部分接口不拦截
        //registry.addInterceptor().excludePathPatterns("/swagger-ui/**", "/v3/api-docs/**");
    }
}
