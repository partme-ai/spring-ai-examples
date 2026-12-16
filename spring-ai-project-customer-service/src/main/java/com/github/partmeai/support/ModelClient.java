package com.github.partmeai.support;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.util.JsonHelper;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** 仅访问本机训练项目的预测接口，使用有限等待，不向模型发送用户身份、策略或完整订单。 */
@Component
@Slf4j
class ModelClient {
    private static final JsonHelper JSON = new JsonHelper();
    private final RestClient client;

    ModelClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1000);
        factory.setReadTimeout(3000);
        client = RestClient.builder().requestFactory(factory).baseUrl("http://127.0.0.1:18091").build();
    }

    /** 返回值只是建议，模型返回的回复、订单和工具都不能绕过服务端决策。 */
    record Prediction(String intent, Double confidence, String action, Double actionConfidence,
                      String tool, Map<String, String> arguments, String reply) {
    }

    Prediction predict(String text, List<String> history, String state) {
        try {
            // 预测服务只接收固定长度的 JSON。按 UTF-8 字节数声明长度，禁止分块传输。
            byte[] body = JSON.toJson(Map.of("text", text, "history", history, "state", state))
                    .getBytes(StandardCharsets.UTF_8);
            return client.post().uri("/predict").contentType(MediaType.APPLICATION_JSON).contentLength(body.length).body(body)
                    .retrieve().body(Prediction.class);
        } catch (RestClientException unavailable) {
            log.warn("本地微调模型不可用，按业务规则处理。异常类型 {}", unavailable.getClass().getSimpleName());
            return null;
        }
    }
}
