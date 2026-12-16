package com.github.partmeai.support;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.util.JsonHelper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 只读的 Spring AI 订单工具。工具权限来自服务端 ToolContext，不在模型参数中暴露。 */
@Component
public class OrderTools {
    private static final JsonHelper JSON = new JsonHelper();
    static final Set<String> DEMO_ORDERS = Set.of("A", "B");
    private final boolean simulateFailure;
    private final Map<String, ToolCallback> callbacks;

    OrderTools(@Value("${customer.simulate-failure:false}") boolean simulateFailure) {
        this.simulateFailure = simulateFailure;
        callbacks = Arrays.stream(ToolCallbacks.from(new ReadOnlyOrders()))
                .collect(Collectors.toUnmodifiableMap(c -> c.getToolDefinition().name(), Function.identity()));
    }

    /** 演示订单的实际查询结果，FAILED 代表上游暂不可用。 */
    public record Snapshot(String state, String message) {
    }

    /** 通过 Spring AI 回调进行参数反序列化和调用，禁止外部请求动态注册或选择工具。 */
    Snapshot lookup(String name, String orderRef, Set<String> allowed) {
        ToolCallback callback = Objects.requireNonNull(callbacks.get(name));
        String result = callback.call(JSON.toJson(Map.of("orderRef", orderRef)),
                new ToolContext(Map.of("allowedOrders", allowed)));
        return JSON.fromJson(result, Snapshot.class);
    }

    /** 合成订单数据源。真实接入时应由业务服务校验已登录用户与订单的归属。 */
    public class ReadOnlyOrders {
        @Tool(name = "get_shipping", description = "查询授权订单最新物流状态")
        public Snapshot shipping(String orderRef, ToolContext context) {
            checkOrder(orderRef, context);
            if (simulateFailure) {
                return new Snapshot("FAILED", "暂时无法查询物流");
            }
            if ("A".equals(orderRef)) {
                return new Snapshot("IN_TRANSIT", "订单 A 正在运输中，暂无预计送达时间，无法保证具体送达日期。");
            }
            return new Snapshot("DELIVERED", "承运商记录显示订单 B 已签收。如未收到，请联系人工客服核实。");
        }

        @Tool(name = "get_refund", description = "查询授权订单已有的退款申请进度")
        public Snapshot refund(String orderRef, ToolContext context) {
            checkOrder(orderRef, context);
            if (simulateFailure) {
                return new Snapshot("FAILED", "暂时无法查询退款进度");
            }
            if ("A".equals(orderRef)) {
                return new Snapshot("NO_RECORD", "订单 A 暂未查到退款申请。");
            }
            return new Snapshot("REFUNDING", "订单 B 的退款申请审核中，暂时无法确认到账时间。");
        }

        private void checkOrder(String orderRef, ToolContext context) {
            Object allowed = context.getContext().get("allowedOrders");
            if (!(allowed instanceof Set<?> orders) || !orders.contains(orderRef) || !DEMO_ORDERS.contains(orderRef)) {
                throw new IllegalArgumentException("订单不在授权范围内");
            }
        }
    }
}
