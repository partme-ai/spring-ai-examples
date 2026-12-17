package io.github.partmeai.ollama.config;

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
 * @since 2026-04-05
 */
@Configuration
public class SwaggerConfig {

    /**
     * 构建当前示例的 OpenAPI 描述。
     *
     * @return 包含标题、许可与项目链接的 OpenAPI 描述
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("PaddleOCR-VL OCR API")
                        .version("1.0.0")
                        .description("基于 PaddleOCR-VL 的 OCR 识别服务 API")
                        .contact(new Contact()
                                .name("PartMe.AI")
                                .url("https://github.com/partme-ai"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
