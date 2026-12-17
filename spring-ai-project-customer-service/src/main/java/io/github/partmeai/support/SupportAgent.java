package io.github.partmeai.support;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 处理手表售后的意图、追问、查询和交接。客服话术只使用校验过的工具结果和政策。
 *
 * <p>结合当前消息、会话状态和可选模型预测识别业务动作。选单与工具参数需要通过业务校验，回复使用已核实的政策或工具结果。转人工后记录交接状态。
 *
 * @author loong10k
 * @since 2026-12-16
 * @see SupportController
 * @see OrderTools
 * @see ModelClient
 */
@Service
class SupportAgent {
    /**
     * 物流查询业务意图，初始值为 {@code "查物流"}。
     */
    private static final String SHIPPING = "查物流";
    /**
     * 退款进度查询意图，初始值为 {@code "退款进度"}。
     */
    private static final String REFUND = "退款进度";
    /**
     * 退货政策咨询意图，初始值为 {@code "退款咨询"}。
     */
    private static final String RETURN = "退款咨询";
    /**
     * 发票业务意图，初始值为 {@code "开发票"}。
     */
    private static final String INVOICE = "开发票";
    /**
     * 未匹配到具体业务的意图，初始值为 {@code "其他"}。
     */
    private static final String OTHER = "其他";
    /**
     * 客服服务认可的意图集合。
     */
    private static final Set<String> INTENTS = Set.of(SHIPPING, REFUND, RETURN, INVOICE, OTHER);
    /**
     * 客服服务认可的模型动作集合。
     */
    private static final Set<String> ACTIONS = Set.of("ASK", "LOOKUP", "REPLY", "HANDOFF");
    /**
     * 提取显式订单引用的匹配规则。
     */
    private static final Pattern ORDER = Pattern.compile("(?i)订单[号 ]*[:：]?\\s*([A-Z0-9_-]+)");
    /**
     * 识别短订单引用的匹配规则。
     */
    private static final Pattern SHORT_ORDER = Pattern.compile("(?i)(?<![A-Z0-9_-])([A-Z]|[A-Z0-9_-]+(?=\\s*单))(?![A-Z0-9_-])");
    /**
     * 识别客户用序号选单的匹配规则。
     */
    private static final Pattern ORDINAL = Pattern.compile("第([一二三四五六七八九十百零0-9]+)(?:[笔块个单]|$)");
    /**
     * 识别必须转人工处理的风险诉求。
     */
    private static final Pattern RISK = Pattern.compile("投诉|赔偿|赔付|转人工|找人工|他人的?|别人|越权|直接退款|未收到却显示签收");
    /**
     * 播放时使用的音轨信息。
     */
    private static final Pattern TRACK = Pattern.compile("物流|快递|包裹|发货|到哪|几时到|没到|寄出|派送|签收|配送");
    /**
     * 识别后续追问文本的规则。
     */
    private static final Pattern FOLLOWUP = Pattern.compile("明天|保证|送到|能到|那块|那笔|进展|上次|昨天|昨晚");
    /**
     * 是否启用本机模型预测。
     */
    private final boolean useModel;
    /**
     * 访问本机预测服务的客户端。
     */
    private final ModelClient model;
    /**
     * 受控的只读订单工具。
     */
    private final OrderTools tools;
    /**
     * 根据意图和日期查询政策的本地知识库。
     */
    private final KnowledgeBase knowledge;
    /**
     * 按名称保存的客服流程计数器。
     */
    private final Map<String, Counter> counters = new LinkedHashMap<>();

    /**
     * 承载发往上游接口的请求数据。
     *
     * <p>承载客户本轮发言及可选的订单引用。已保存的历史和选单状态由客服会话提供。
     *
     * @param message  提交给当前处理流程的消息
     * @param orderRef 客户选中的订单短引用
     * @author loong10k
     * @since 2026-12-16
     */
    record Request(String message, String orderRef) {
    }

    /**
     * 承载客服的客户可见答复及该轮处理依据。
     *
     * <p>同时提供客户可见文本和本次处理的动作、来源、工具及依据，方便前端展示和回放验证。
     *
     * @param intent        从客户消息和历史推定的业务意图
     * @param action        当前请求建议或实际采取的动作
     * @param reply         根据核实信息生成的客户可见答复
     * @param source        当前答复所采用的处理来源
     * @param tool          当前业务动作使用的工具名称
     * @param orderRef      客户选中的订单短引用
     * @param policyVersion 本次答复所依据的政策版本
     * @param modelAction   模型建议的下一步动作
     * @param confidence    模型给出的意图置信分数
     * @param reason        代码记录的处理原因
     * @author loong10k
     * @since 2026-12-16
     */
    record Reply(String intent, String action, String reply, String source, String tool, String orderRef,
                 String policyVersion, String modelAction, Double confidence, String reason) {
    }

    /**
     * HTTP 会话私有，关键信息与短期文本分开保存，交接后禁止自动回复。
     *
     * <p>保留当前业务意图、已选订单、最近查询状态和有限的用户历史。该对象随 HTTP 会话保存，交接后用于阻止后续自动答复。
     *
     * @author loong10k
     * @since 2026-12-16
     */
    static final class Conversation {
        /**
         * 按时间排列的已知会话历史。
         */
        private final ArrayDeque<String> history = new ArrayDeque<>();
        /**
         * 从客户消息和历史推定的业务意图，初始值为 {@code OTHER}。
         */
        private String intent = OTHER;
        /**
         * 当前会话确认查询的订单引用，初始值为 {@code ""}。
         */
        private String order = "";
        /**
         * 当前已选订单最近一次返回的可用状态，初始值为 {@code ""}。
         */
        private String lastState = "";
        /**
         * 当前会话已经发出的追问次数。
         */
        private int prompts;
        /**
         * 当前会话是否已经停止自动处理。
         */
        private boolean stopped;

        /**
         * 将客户本轮发言加入会话，并限制保留历史数。
         *
         * @param text 待处理的文本内容
         */
        void remember(String text) {
            if (history.size() == 6) {
                history.removeFirst();
            }
            history.addLast(text);
        }
    }

    /**
     * 装配指定运行模式下的客服处理器并注册处理指标。
     *
     * @param mode      运行模式，接受 {@code rules} 和 {@code model}
     * @param model     访问本机预测服务的客户端
     * @param tools     受控的只读订单工具
     * @param knowledge 根据意图和日期查询政策的本地知识库
     * @param registry  注册和读取运行指标的计量注册表
     * @throws IllegalArgumentException 模式不在允许范围内时
     */
    SupportAgent(@Value("${customer.mode:rules}") String mode, ModelClient model, OrderTools tools,
                 KnowledgeBase knowledge, MeterRegistry registry) {
        if (!"rules".equals(mode) && !"model".equals(mode)) {
            throw new IllegalArgumentException("customer.mode 只支持 rules 和 model");
        }
        this.useModel = "model".equals(mode);
        this.model = model;
        this.tools = tools;
        this.knowledge = knowledge;
        for (String event : List.of("messages", "model", "fallback", "get_shipping", "get_refund", "handoff", "rejected")) {
            counters.put(event, registry.counter("customer.events", "event", event));
        }
    }

    /**
     * 结合当前消息和会话状态处理本轮请求，核验工具建议后再查询订单。
     *
     * <p>更新会话的历史、所选订单以及交接状态。模型不可用时按业务规则继续处理，
     * 已交接的会话直接返回 {@code STOP}。
     *
     * @param session 当前客服会话及其处理状态
     * @param request 已由控制器校验的客户消息和可选订单引用
     * @return 包含动作和处理原因的本轮客服回复
     */
    Reply answer(Conversation session, Request request) {
        counters.get("messages").increment();
        if (session.stopped) {
            return new Reply(session.intent, "STOP", "", "guard", "", "", "", "", null, "already_handed_off");
        }
        String text = Normalizer.normalize(request.message().trim(), Normalizer.Form.NFKC);
        if (RISK.matcher(text).find() || ("DELIVERED".equals(session.lastState) && text.contains("没收到"))) {
            return handoff(session, "manual_review", "需要人工核实，我会停止自动处理。");
        }
        String selected = selectedOrder(text, request.orderRef());
        if (StringUtils.hasText(selected) && !OrderTools.DEMO_ORDERS.contains(selected)) {
            counters.get("rejected").increment();
            return handoff(session, "order_denied", "无法确认订单归属，请联系人工客服核实。");
        }

        String rule = classify(text);
        boolean follow = !StringUtils.hasText(rule) && !OTHER.equals(session.intent)
                && (StringUtils.hasText(selected) || FOLLOWUP.matcher(text).find());
        if (follow) {
            rule = session.intent;
        }
        boolean switchTopic = StringUtils.hasText(rule) && !session.intent.equals(rule);
        if (switchTopic || (StringUtils.hasText(selected) && !session.order.equals(selected))) {
            clearOrder(session);
        }
        String order = StringUtils.hasText(selected) ? selected : session.order;
        String state = StringUtils.hasText(session.lastState) ? session.lastState
                : StringUtils.hasText(order) ? "SELECTED_" + order : "MISSING";
        ModelClient.Prediction prediction = useModel ? model.predict(text, List.copyOf(session.history), state) : null;
        session.remember(text);
        boolean trusted = accepted(prediction) && (!StringUtils.hasText(rule) || rule.equals(prediction.intent()));
        String intent = trusted ? prediction.intent() : StringUtils.hasText(rule) ? rule : OTHER;
        String source = trusted ? "model" : useModel ? "rules-fallback" : "rules";
        if (useModel) {
            counters.get(trusted ? "model" : "fallback").increment();
        }
        if (!session.intent.equals(intent)) {
            clearOrder(session);
        }
        session.intent = intent;
        if (OTHER.equals(intent)) {
            return handoff(session, "unknown", "暂时无法确定您的需求，请联系人工客服。");
        }

        String modelAction = trusted && Objects.nonNull(prediction.actionConfidence())
                && prediction.actionConfidence() >= 0.55 && prediction.actionConfidence() <= 1.0
                && StringUtils.hasText(prediction.action())
                && ACTIONS.contains(prediction.action()) ? prediction.action() : "";
        Double confidence = trusted ? prediction.confidence() : null;
        if (RETURN.equals(intent) || INVOICE.equals(intent)) {
            Optional<KnowledgeBase.Article> article = knowledge.find(intent, LocalDate.now(ZoneId.of("Asia/Shanghai")));
            if (article.isEmpty()) {
                return handoff(session, "policy_missing", "暂时没有适用的有效政策，请联系人工客服。");
            }
            return new Reply(intent, "REPLY", article.get().answer(), source, "", "", article.get().version(),
                    modelAction, confidence, "policy");
        }
        if ("HANDOFF".equals(modelAction)) {
            return handoff(session, "model_handoff", "建议由人工客服进一步核实，我会停止自动处理。");
        }
        if (StringUtils.hasText(selected)) {
            session.order = selected;
        }
        if (!StringUtils.hasText(session.order)) {
            if (++session.prompts > 2) {
                return handoff(session, "order_missing", "仍无法确定订单，请联系人工客服。");
            }
            return new Reply(intent, "ASK", "您想查哪一笔订单？第一笔是 A，第二笔是 B。", source, "", "", "",
                    modelAction, confidence, "order_required");
        }
        session.prompts = 0;
        String tool = SHIPPING.equals(intent) ? "get_shipping" : "get_refund";
        // 工具名与参数必须和可靠状态一致，即使模型建议查另一单，也只能查当前已确认订单。
        boolean matched = "LOOKUP".equals(modelAction) && tool.equals(prediction.tool())
                && Map.of("order_ref", session.order).equals(prediction.arguments());
        String allowedTool = matched ? prediction.tool() : tool;
        String allowedOrder = matched ? prediction.arguments().get("order_ref") : session.order;
        return lookup(session, allowedTool, allowedOrder, source, modelAction, confidence, matched);
    }

    /**
     * 每次当场重查，最多重试一次。结果以业务工具返回的已核验状态为准。
     *
     * @param session     当前客服会话及其处理状态
     * @param tool        当前业务动作使用的工具名称
     * @param order       当前会话确认查询的订单引用
     * @param source      当前答复所采用的处理来源
     * @param modelAction 模型建议的下一步动作
     * @param confidence  模型给出的意图置信分数
     * @param matched     模型建议的工具和参数是否经过业务状态校验且一致
     * @return 包含动作和处理原因的本轮客服回复
     */
    private Reply lookup(Conversation session, String tool, String order, String source,
                         String modelAction, Double confidence, boolean matched) {
        for (int attempt = 0; attempt < 2; attempt++) {
            counters.get(tool).increment();
            OrderTools.Snapshot snapshot = tools.lookup(tool, order, OrderTools.DEMO_ORDERS);
            if (!"FAILED".equals(snapshot.state())) {
                session.lastState = "NO_RECORD".equals(snapshot.state()) ? "" : snapshot.state();
                return new Reply(session.intent, "REPLY", snapshot.message(), source, tool, order, "", modelAction,
                        confidence, matched ? "model_tool_confirmed" : "verified_lookup");
            }
        }
        return handoff(session, "lookup_failed", "查询服务暂时不可用，请联系人工客服核实。");
    }

    /**
     * 清除会话的已选订单、查询状态和追问计数。
     *
     * @param session 当前客服会话及其处理状态
     */
    private void clearOrder(Conversation session) {
        session.order = "";
        session.lastState = "";
        session.prompts = 0;
    }

    /**
     * 检查预测的意图是否受支持且分数在允许区间内。
     *
     * @param prediction 本机模型服务返回的意图和动作建议
     * @return 预测通过基本校验时为 {@code true}
     */
    private boolean accepted(ModelClient.Prediction prediction) {
        return Objects.nonNull(prediction) && StringUtils.hasText(prediction.intent())
                && INTENTS.contains(prediction.intent()) && Objects.nonNull(prediction.confidence())
                && prediction.confidence() >= 0.55 && prediction.confidence() <= 1.0;
    }

    /**
     * 标记当前会话已转人工并停止后续自动处理。
     *
     * @param session 当前客服会话及其处理状态
     * @param reason  代码记录的处理原因
     * @param message 提交给当前处理流程的消息
     * @return 客服交接回复
     */
    private Reply handoff(Conversation session, String reason, String message) {
        session.stopped = true;
        counters.get("handoff").increment();
        return new Reply(session.intent, "HANDOFF", message, "guard", "", "", "", "", null, reason);
    }

    /**
     * 同时出现两个不同订单时拒绝自动处理，不将无法识别的订单回退到上一单。
     *
     * @param text     待处理的文本内容
     * @param explicit 调用方显式提供的订单引用
     * @return 识别出的订单引用或用于后续校验的结果
     */
    private String selectedOrder(String text, String explicit) {
        Set<String> choices = new HashSet<>();
        if (StringUtils.hasText(explicit)) {
            choices.add(explicit.trim().toUpperCase(Locale.ROOT));
        }
        for (Pattern form : List.of(ORDER, SHORT_ORDER)) {
            Matcher matcher = form.matcher(text);
            while (matcher.find()) {
                choices.add(matcher.group(1).toUpperCase(Locale.ROOT));
            }
        }
        // “第二天能到吗”是时间追问，只有明确的订单序数才允许换单。
        Matcher ordinal = ORDINAL.matcher(text);
        while (ordinal.find()) {
            String number = ordinal.group(1);
            if ("一".equals(number) || "1".equals(number)) {
                choices.add("A");
            } else if ("二".equals(number) || "2".equals(number)) {
                choices.add("B");
            } else {
                return "UNKNOWN";
            }
        }
        return choices.size() > 1 ? "CONFLICT" : choices.stream().findFirst().orElse("");
    }

    /**
     * 根据当前文本中的业务用语匹配客服意图。
     *
     * @param text 待处理的文本内容
     * @return 匹配到的意图或无匹配时的空字符串
     */
    private String classify(String text) {
        if (text.contains("发票") || text.contains("开票") || text.contains("抬头")) {
            return INVOICE;
        }
        if (text.contains("到账") || text.contains("退款进度") || text.contains("退到") || text.contains("审核")
                || text.contains("退款申请交") || text.contains("申请退款了") || text.contains("钱呢")) {
            return REFUND;
        }
        if (text.contains("退") || text.contains("坏了") || text.contains("售后")) {
            return RETURN;
        }
        if (TRACK.matcher(text).find()) {
            return SHIPPING;
        }
        return "";
    }

    /**
     * 读取当前进程记录的客服流程计数。
     *
     * @return 本次操作得到的 {@code Map<String, Long>} 结果
     */
    Map<String, Long> metrics() {
        Map<String, Long> values = new LinkedHashMap<>();
        counters.forEach((event, count) -> values.put(event, (long) count.count()));
        return values;
    }
}
