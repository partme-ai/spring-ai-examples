package io.github.partmeai.ollama.autoconfigure;


import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 集中绑定统一语音服务的连接参数。
 *
 * <p>集中管理 Spring 属性绑定所使用的值，便于为同一语音服务配置连接与合成参数。
 *
 * @author luffy
 * @since 2025-10-19
 */
@ConfigurationProperties(UnifiedTtsConnectionProperties.CONFIG_PREFIX)
public class UnifiedTtsConnectionProperties {

    /**
     * Spring 配置绑定使用的属性前缀，初始值为 {@code "spring.ai.unifiedtts"}。
     */
    public static final String CONFIG_PREFIX = "spring.ai.unifiedtts";

    /**
     * 未单独设置时使用的默认值，表示上游服务的基础 URL，初始值为 {@code "https://unifiedtts.com"}。
     */
    public static final String DEFAULT_BASE_URL = "https://unifiedtts.com";

    /**
     * 访问服务使用的 API 密钥。
     */
    private String apiKey;

    /**
     * 上游服务的基础 URL。
     */
    private String baseUrl;

    /**
     * 构造 {@code UnifiedTtsConnectionProperties} 实例。
     */
    public UnifiedTtsConnectionProperties() {
        this.setBaseUrl(DEFAULT_BASE_URL);
    }

    /**
     * 取得访问服务使用的 API 密钥。
     *
     * @return 访问服务使用的 API 密钥
     */
    public String getApiKey() {
        return this.apiKey;
    }

    /**
     * 设置访问服务使用的 API 密钥。
     *
     * @param apiKey 访问服务使用的 API 密钥
     */
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * 取得上游服务的基础 URL。
     *
     * @return 上游服务的基础 URL
     */
    public String getBaseUrl() {
        return this.baseUrl;
    }

    /**
     * 设置上游服务的基础 URL。
     *
     * @param baseUrl 上游服务的基础 URL
     */
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }


}
