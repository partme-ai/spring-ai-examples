package io.github.partmeai.support;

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

/**
 * 只读的 Spring AI 订单工具。工具权限来自服务端 ToolContext，不在模型参数中暴露。
 *
 * <p>以 Spring AI 工具回调暴露物流和退款查询。实际调用会核对工具名、订单引用和允许查询的订单集合，返回只读模拟结果。
 *
 * @author loong10k
 * @since 2026-12-16
 * @see OrderTools.Snapshot
 * @see OrderTools.ReadOnlyOrders
 */
@Component
public class OrderTools {
    /**
     * JSON 媒体类型或格式标记。
     */
    private static final JsonHelper JSON = new JsonHelper();
    /**
     * 演示账号可查询的订单引用集合。
     */
    static final Set<String> DEMO_ORDERS = Set.of("A", "B");
    /**
     * 是否启用模拟查询失败。
     */
    private final boolean simulateFailure;
    /**
     * 按工具名登记的 Spring AI 回调。
     */
    private final Map<String, ToolCallback> callbacks;

    /**
     * 使用传入的参数初始化 {@code OrderTools}。
     *
     * @param simulateFailure 是否启用模拟查询失败
     */
    OrderTools(@Value("${customer.simulate-failure:false}") boolean simulateFailure) {
        this.simulateFailure = simulateFailure;
        callbacks = Arrays.stream(ToolCallbacks.from(new ReadOnlyOrders()))
                .collect(Collectors.toUnmodifiableMap(c -> c.getToolDefinition().name(), Function.identity()));
    }

    /**
     * 演示订单的实际查询结果，FAILED 代表上游暂不可用。
     *
     * <p>保存一次只读工具查询得到的订单状态和可用于答复的文本，供客服服务处理成功与失败分支。
     *
     * @param state   本轮模型可见的订单或工具状态
     * @param message 提交给当前处理流程的消息
     * @author loong10k
     * @since 2026-12-16
     */
    public record Snapshot(String state, String message) {
    }

    /**
     * 通过 Spring AI 回调进行参数反序列化和调用，禁止外部请求动态注册或选择工具。
     *
     * @param name     当前条目或上游模型的名称
     * @param orderRef 客户选中的订单短引用
     * @param allowed  当前上下文允许访问的订单集合
     * @return 当前工具返回的订单状态和答复依据
     */
    Snapshot lookup(String name, String orderRef, Set<String> allowed) {
        ToolCallback callback = Objects.requireNonNull(callbacks.get(name));
        String result = callback.call(JSON.toJson(Map.of("orderRef", orderRef)),
                new ToolContext(Map.of("allowedOrders", allowed)));
        return JSON.fromJson(result, Snapshot.class);
    }

    /**
     * 合成订单数据源。真实接入时应由业务服务校验已登录用户与订单的归属。
     *
     * <p>实现演示订单的物流和退款查询。每次查询通过 ToolContext 取得允许访问的订单集合并核验目标。
     *
     * @author loong10k
     * @since 2026-12-16
     */
    public class ReadOnlyOrders {
        /**
         * 查询已确认订单的模拟物流状态。
         *
         * @param orderRef 客户选中的订单短引用
         * @param context  当前调用携带的上下文
         * @return 本次操作得到的 {@code Snapshot} 结果
         */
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

        /**
         * 查询已确认订单的模拟退款状态。
         *
         * @param orderRef 客户选中的订单短引用
         * @param context  当前调用携带的上下文
         * @return 本次操作得到的 {@code Snapshot} 结果
         */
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

        /**
         * 验证提供的订单是否可查询。
         *
         * @param orderRef 客户选中的订单短引用
         * @param context  当前调用携带的上下文
         */
        private void checkOrder(String orderRef, ToolContext context) {
            Object allowed = context.getContext().get("allowedOrders");
            if (!(allowed instanceof Set<?> orders) || !orders.contains(orderRef) || !DEMO_ORDERS.contains(orderRef)) {
                throw new IllegalArgumentException("订单不在授权范围内");
            }
        }
    }
}
