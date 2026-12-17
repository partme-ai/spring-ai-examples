package io.github.partmeai.ollama.api;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.function.Consumer;

/**
 * 提供访问语音服务时构造 HTTP 请求的辅助操作。
 *
 * <p>根据语音服务调用方式构造 JSON 请求头或多值参数，集中处理请求进入 HTTP 客户端前需要的格式转换。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-28
 */
public class ApiUtils {

    /**
     * 未单独设置时使用的默认值，表示上游服务的基础 URL，初始值为 {@code "http://127.0.0.1:9966"}。
     */
    public static final String DEFAULT_BASE_URL = "http://127.0.0.1:9966";

    /**
     * 未单独设置时使用的默认值，表示文本细化阶段所允许的最大 token 数，初始值为 {@code 2048}。
     */
    public static final Integer DEFAULT_MAX_REFINE_TOKENS = 2048;

    /**
     * 未单独设置时使用的默认值，表示推理所允许的最大 token 数，初始值为 {@code 384}。
     */
    public static final Integer DEFAULT_MAX_INFER_TOKENS = 384;

    /**
     * 未单独设置时使用的默认值，表示语音合成使用的音色，初始值为 {@code "zh-CN-XiaoxiaoNeural"}。
     */
    public static final String DEFAULT_VOICE = "zh-CN-XiaoxiaoNeural";

    /**
     * 未单独设置时使用的默认值，表示控制输出随机性的采样温度，初始值为 {@code 0.7F}。
     */
    public static final Float DEFAULT_TEMPERATURE = 0.7F;

    /**
     * 未单独设置时使用的默认值，表示核采样所使用的概率阈值，初始值为 {@code 0.7F}。
     */
    public static final Float DEFAULT_TOP_P = 0.7F;

    /**
     * 未单独设置时使用的默认值，表示候选数量上限，初始值为 {@code 20}。
     */
    public static final Integer DEFAULT_TOP_K = 20;

    /**
     * 未单独设置时使用的默认值，表示语音播放或合成速度，初始值为 {@code 1}。
     */
    public static final Integer DEFAULT_SPEED = 1;

    /**
     * 未单独设置时使用的默认值，表示自定义音色参数，初始值为 {@code 0}。
     */
    public static final Integer DEFAULT_CUSTOM_VOICE = 0;

    /**
     * 构造 JSON 请求所用的 HTTP 请求头。
     *
     * @param apiKey 访问服务使用的 API 密钥
     * @return 本次操作得到的 {@code Consumer<HttpHeaders>} 结果
     */
    public static Consumer<HttpHeaders> getJsonContentHeaders(String apiKey) {
        return (headers) -> {
            headers.setBearerAuth(apiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);
        };
    }

    ;

    /**
     * 将当前数据转换为可携带多值的请求参数。
     *
     * @param speechRequest 发送给语音服务的合成请求
     * @return 本次操作得到的 {@code MultiValueMap} 结果
     */
    public static MultiValueMap toMultiValueMap(EdgeTtsAudioApi.SpeechRequest speechRequest) {

        MultiValueMap map = new LinkedMultiValueMap();
        map.add("text", speechRequest.text());
        return map;
    }

}
