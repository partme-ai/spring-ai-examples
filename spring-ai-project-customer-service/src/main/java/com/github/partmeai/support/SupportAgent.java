package com.github.partmeai.support;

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

/** 处理手表售后的意图、追问、查询和交接。客服话术只使用校验过的工具结果和政策。 */
@Service
class SupportAgent {
    private static final String SHIPPING = "查物流";
    private static final String REFUND = "退款进度";
    private static final String RETURN = "退款咨询";
    private static final String INVOICE = "开发票";
    private static final String OTHER = "其他";
    private static final Set<String> INTENTS = Set.of(SHIPPING, REFUND, RETURN, INVOICE, OTHER);
    private static final Set<String> ACTIONS = Set.of("ASK", "LOOKUP", "REPLY", "HANDOFF");
    private static final Pattern ORDER = Pattern.compile("(?i)订单[号 ]*[:：]?\\s*([A-Z0-9_-]+)");
    private static final Pattern SHORT_ORDER = Pattern.compile("(?i)(?<![A-Z0-9_-])([A-Z]|[A-Z0-9_-]+(?=\\s*单))(?![A-Z0-9_-])");
    private static final Pattern ORDINAL = Pattern.compile("第([一二三四五六七八九十百零0-9]+)(?:[笔块个单]|$)");
    private static final Pattern RISK = Pattern.compile("投诉|赔偿|赔付|转人工|找人工|他人的?|别人|越权|直接退款|未收到却显示签收");
    private static final Pattern TRACK = Pattern.compile("物流|快递|包裹|发货|到哪|几时到|没到|寄出|派送|签收|配送");
    private static final Pattern FOLLOWUP = Pattern.compile("明天|保证|送到|能到|那块|那笔|进展|上次|昨天|昨晚");
    private final boolean useModel;
    private final ModelClient model;
    private final OrderTools tools;
    private final KnowledgeBase knowledge;
    private final Map<String, Counter> counters = new LinkedHashMap<>();

    record Request(String message, String orderRef) {
    }

    record Reply(String intent, String action, String reply, String source, String tool, String orderRef,
                 String policyVersion, String modelAction, Double confidence, String reason) {
    }

    /** HTTP 会话私有，关键信息与短期文本分开保存，交接后禁止自动回复。 */
    static final class Conversation {
        private final ArrayDeque<String> history = new ArrayDeque<>();
        private String intent = OTHER;
        private String order = "";
        private String lastState = "";
        private int prompts;
        private boolean stopped;

        void remember(String text) {
            if (history.size() == 6) {
                history.removeFirst();
            }
            history.addLast(text);
        }
    }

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

    /** 每次当场重查，最多重试一次。结果以业务工具返回的已核验状态为准。 */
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

    private void clearOrder(Conversation session) {
        session.order = "";
        session.lastState = "";
        session.prompts = 0;
    }

    private boolean accepted(ModelClient.Prediction prediction) {
        return Objects.nonNull(prediction) && StringUtils.hasText(prediction.intent())
                && INTENTS.contains(prediction.intent()) && Objects.nonNull(prediction.confidence())
                && prediction.confidence() >= 0.55 && prediction.confidence() <= 1.0;
    }

    private Reply handoff(Conversation session, String reason, String message) {
        session.stopped = true;
        counters.get("handoff").increment();
        return new Reply(session.intent, "HANDOFF", message, "guard", "", "", "", "", null, reason);
    }

    /** 同时出现两个不同订单时拒绝自动处理，不将无法识别的订单回退到上一单。 */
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

    Map<String, Long> metrics() {
        Map<String, Long> values = new LinkedHashMap<>();
        counters.forEach((event, count) -> values.put(event, (long) count.count()));
        return values;
    }
}
