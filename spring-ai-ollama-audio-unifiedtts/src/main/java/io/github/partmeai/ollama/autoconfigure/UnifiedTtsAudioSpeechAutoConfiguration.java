package io.github.partmeai.ollama.autoconfigure;


import io.github.partmeai.ollama.UnifiedTtsAudioSpeechModel;
import io.github.partmeai.ollama.api.UnifiedTtsAudioApi;
import org.springframework.ai.model.SimpleApiKey;
import org.springframework.ai.model.SpringAIModelProperties;
import org.springframework.ai.retry.autoconfigure.SpringAiRetryAutoConfiguration;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.restclient.autoconfigure.RestClientAutoConfiguration;
import org.springframework.boot.webclient.autoconfigure.WebClientAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * {@link AutoConfiguration Auto-configuration} for UnifiedTts.
 *
 * <p>使用绑定后的合成与连接属性创建语音 API 客户端，并把它接入 Spring AI 语音模型。
 *
 * @author Christian Tzolov
 * @author Stefan Vassilev
 * @author Thomas Vitale
 * @author Ilayaperumal Gopinathan
 * @since 2025-10-19
 */
@AutoConfiguration(after = {RestClientAutoConfiguration.class, WebClientAutoConfiguration.class, SpringAiRetryAutoConfiguration.class})
@ConditionalOnClass(UnifiedTtsAudioApi.class)
@ConditionalOnProperty(name = SpringAIModelProperties.AUDIO_SPEECH_MODEL, havingValue = "unifiedtts", matchIfMissing = true)
@EnableConfigurationProperties({UnifiedTtsConnectionProperties.class, UnifiedTtsAudioSpeechProperties.class})
@ImportAutoConfiguration(classes = {SpringAiRetryAutoConfiguration.class, RestClientAutoConfiguration.class, WebClientAutoConfiguration.class})
public class UnifiedTtsAudioSpeechAutoConfiguration {

    /**
     * 装配使用统一语音服务的语音合成模型。
     *
     * @param commonProperties          语音服务共享的连接配置
     * @param speechProperties          语音合成的默认属性
     * @param restClientBuilderProvider 按需取得同步 HTTP 客户端构建器的提供者
     * @param webClientBuilderProvider  按需取得响应式 HTTP 客户端构建器的提供者
     * @param responseErrorHandler      将失败的 HTTP 响应转换为异常的处理器
     * @return 本次操作得到的 {@code UnifiedTtsAudioSpeechModel} 结果
     */
    @Bean
    @ConditionalOnMissingBean
    public UnifiedTtsAudioSpeechModel unifiedttsAudioSpeechModel(UnifiedTtsConnectionProperties commonProperties,
                                                                 UnifiedTtsAudioSpeechProperties speechProperties,
                                                                 ObjectProvider<RestClient.Builder> restClientBuilderProvider,
                                                                 ObjectProvider<WebClient.Builder> webClientBuilderProvider, ResponseErrorHandler responseErrorHandler) {

        UnifiedTtsAudioApi unifiedTtsAudioApi = UnifiedTtsAudioApi.builder()
                .baseUrl(commonProperties.getBaseUrl())
                .apiKey(new SimpleApiKey(commonProperties.getApiKey()))
                .restClientBuilder(restClientBuilderProvider.getIfAvailable(RestClient::builder))
                .webClientBuilder(webClientBuilderProvider.getIfAvailable(WebClient::builder))
                .responseErrorHandler(responseErrorHandler)
                .build();

        return new UnifiedTtsAudioSpeechModel(unifiedTtsAudioApi, speechProperties.getOptions());
    }

}
