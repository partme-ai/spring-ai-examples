package io.github.partmeai.support;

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

/**
 * 仅访问本机训练项目的预测接口，使用有限等待，不向模型发送用户身份、策略或完整订单。
 *
 * <p>把当前文本、客户发言历史和已知业务状态发送给本机预测服务。输出提供意图与动作建议，订单和工具是否可用由客服服务判断。
 *
 * @author loong10k
 * @since 2026-12-16
 * @see SupportAgent
 * @see ModelClient.Prediction
 */
@Component
@Slf4j
class ModelClient {
    /**
     * JSON 媒体类型或格式标记。
     */
    private static final JsonHelper JSON = new JsonHelper();
    /**
     * 同步 HTTP 客户端。
     */
    private final RestClient client;

    /**
     * 构造 {@code ModelClient} 实例。
     */
    ModelClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1000);
        factory.setReadTimeout(3000);
        client = RestClient.builder().requestFactory(factory).baseUrl("http://127.0.0.1:18091").build();
    }

    /**
     * 把当前文本、历史和状态发给本机模型服务。
     *
     * @param text    待处理的文本内容
     * @param history 按时间排列的已知会话历史
     * @param state   本轮模型可见的订单或工具状态
     * @return 解析后的模型建议，失败时不提供可用预测
     */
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

    /**
     * 返回值只是建议，模型返回的回复、订单和工具都不能绕过服务端决策。
     *
     * <p>将分类得分、动作和工具候选交给 Java 服务。服务会对照会话、允许范围和实际查询结果处理这些建议。
     *
     * @param intent           从客户消息和历史推定的业务意图
     * @param confidence       模型给出的意图置信分数
     * @param action           当前请求建议或实际采取的动作
     * @param actionConfidence 模型给出的动作置信分数
     * @param tool             当前业务动作使用的工具名称
     * @param arguments        工具调用的参数映射
     * @param reply            根据核实信息生成的客户可见答复
     * @author loong10k
     * @since 2026-12-16
     */
    record Prediction(String intent, Double confidence, String action, Double actionConfidence,
                      String tool, Map<String, String> arguments, String reply) {
    }
}
