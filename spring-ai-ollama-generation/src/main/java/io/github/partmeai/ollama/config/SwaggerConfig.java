package io.github.partmeai.ollama.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 提供示例接口使用的 OpenAPI 文档配置。
 *
 * <p>把示例项目的名称、许可和文档链接注册到 OpenAPI 描述，供接口文档页面使用。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-05-05
 */
@Configuration
public class SwaggerConfig {
    /**
     * 注册示例应用接口的 OpenAPI 文档描述。
     *
     * @return 包含标题、许可与项目链接的 OpenAPI 描述
     */
    @Bean
    public OpenAPI springShopOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Spring Boot 中使用 Swagger UI 构建 RESTful API")
                        .contact(new Contact())
                        .description("百草中医药信息管理平台提供的 RESTful API")
                        .version("v1.0.0")
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")))
                .externalDocs(new ExternalDocumentation()
                        .description("外部文档")
                        .url("https://springshop.wiki.github.org/docs"));
    }
}
