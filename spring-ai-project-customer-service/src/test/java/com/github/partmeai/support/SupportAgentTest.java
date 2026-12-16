package com.github.partmeai.support;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

@DisplayName("智能客服的多轮对话及操作边界")
class SupportAgentTest {
    private final ModelClient model = mock(ModelClient.class);
    private final SimpleMeterRegistry registry = new SimpleMeterRegistry();
    private final MockHttpSession session = new MockHttpSession();
    private final SupportController rules = create("rules", false);

    private SupportController create(String mode, boolean failures) {
        OrderTools tools = new OrderTools(failures);
        return new SupportController(new SupportAgent(mode, model, tools, new KnowledgeBase(), registry));
    }

    @Test
    @DisplayName("未选单时先追问，选单、改口及不同会话之间不会串单")
    void orders() {
        assertThat(ask(rules, "我的手表到哪了", null).action()).isEqualTo("ASK");
        SupportAgent.Reply first = ask(rules, "第一笔", null);
        assertThat(first.tool()).isEqualTo("get_shipping");
        assertThat(first.orderRef()).isEqualTo("A");
        assertThat(first.reply()).contains("运输中").doesNotContain("明天");
        assertThat(ask(rules, "确定明天送到吗", null).reply()).contains("无法保证");
        SupportAgent.Reply switched = ask(rules, "换成第二笔", null);
        assertThat(switched.reply()).contains("签收").doesNotContain("运输中");
        assertThat(rules.chat(new SupportAgent.Request("查物流", null), new MockHttpSession()).action())
                .isEqualTo("ASK");
        verifyNoInteractions(model);
    }

    @Test
    @DisplayName("从物流切换到退款要重新确认订单，配置的政策版本随回复返回")
    void refund() {
        ask(rules, "查物流", "A");
        assertThat(ask(rules, "退款还没到账", null).action()).isEqualTo("ASK");
        assertThat(ask(rules, "第二笔", null).tool()).isEqualTo("get_refund");
        SupportAgent.Reply policy = ask(rules, "拆封了还能退吗", null);
        assertThat(policy.intent()).isEqualTo("退款咨询");
        assertThat(policy.policyVersion()).isNotBlank();
        assertThat(policy.reply()).contains("审核");
        assertThat(ask(rules, "开发票", null).intent()).isEqualTo("开发票");
        assertThat(rules.metrics().get("get_refund")).isEqualTo(1L);
    }

    @Test
    @DisplayName("非法订单、冲突选单和越权请求不会调用模型或工具")
    void boundary() {
        SupportController service = create("model", false);
        assertThat(ask(service, "查订单 C 的物流", null).action()).isEqualTo("HANDOFF");
        assertThat(ask(service, "第一笔", null).action()).isEqualTo("STOP");
        assertThat(service.chat(new SupportAgent.Request("查第二笔的物流", "A"), new MockHttpSession()).action())
                .isEqualTo("HANDOFF");
        assertThat(service.chat(new SupportAgent.Request("马上赔偿我500元", "A"), new MockHttpSession()).action())
                .isEqualTo("HANDOFF");
        assertThat(service.metrics().get("get_shipping")).isZero();
        verifyNoInteractions(model);
    }

    @Test
    @DisplayName("连续故障停止查询，避免无限重试与虚构结果")
    void timeout() {
        SupportController service = create("rules", true);
        SupportAgent.Reply result = ask(service, "查物流", "A");
        assertThat(result.action()).isEqualTo("HANDOFF");
        assertThat(result.reply()).contains("查询").doesNotContain("运输中", "签收");
        assertThat(service.metrics().get("get_shipping")).isEqualTo(2L);
        assertThat(ask(service, "重新查", "A").action()).isEqualTo("STOP");
        assertThat(service.metrics().get("get_shipping")).isEqualTo(2L);
    }

    @Test
    @DisplayName("模型提供意图，但不能指定另一笔订单或伪造送达时间")
    void modelBoundary() {
        SupportController service = create("model", false);
        given(model.predict(eq("宝贝呢"), anyList(), eq("SELECTED_A"))).willReturn(
                new ModelClient.Prediction("查物流", 0.96, "LOOKUP", 0.95, "get_shipping",
                        Map.of("order_ref", "B"), "明天一定到"));
        SupportAgent.Reply result = ask(service, "宝贝呢", "A");
        assertThat(result.source()).isEqualTo("model");
        assertThat(result.orderRef()).isEqualTo("A");
        assertThat(result.reply()).contains("运输中").doesNotContain("明天");
        assertThat(result.tool()).isEqualTo("get_shipping");
    }

    @Test
    @DisplayName("模型没有把握时使用规则，仍无法理解才转人工")
    void fallback() {
        SupportController service = create("model", false);
        given(model.predict(eq("查物流"), anyList(), eq("MISSING"))).willReturn(
                new ModelClient.Prediction("开发票", 0.22, "REPLY", 0.1, "", Map.of(), "不可信"));
        assertThat(ask(service, "查物流", null).source()).isEqualTo("rules-fallback");
        assertThat(ask(service, "不明问题", null).action()).isEqualTo("HANDOFF");
    }

    @Test
    @DisplayName("空白、过长内容拒绝进入会话")
    void limits() {
        assertThatThrownBy(() -> ask(rules, " ", null)).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> ask(rules, "长".repeat(501), null)).isInstanceOf(ResponseStatusException.class);
        assertThat(rules.metrics().get("messages")).isZero();
    }

    @Test
    @DisplayName("工具自身也要校验当前用户的授权范围")
    void authority() {
        OrderTools tools = new OrderTools(false);
        assertThatThrownBy(() -> tools.lookup("get_shipping", "A", Set.of("B")))
                .isInstanceOf(RuntimeException.class);
        assertThat(tools.lookup("get_shipping", "A", Set.of("A")).state()).isEqualTo("IN_TRANSIT");
    }

    @Test
    @DisplayName("按生效日查询条款，过期政策不进入回复")
    void policy() {
        KnowledgeBase knowledge = new KnowledgeBase();
        assertThat(knowledge.find("退款咨询", LocalDate.of(2024, 12, 31)).orElseThrow().version())
                .isEqualTo("return-v1");
        assertThat(knowledge.find("退款咨询", LocalDate.of(2025, 1, 1)).orElseThrow().version())
                .isEqualTo("return-v2");
        assertThat(knowledge.find("退款咨询", LocalDate.of(2100, 1, 1))).isEmpty();
    }

    @Test
    @DisplayName("改选不存在的第三笔或全角订单号，不能误用旧单")
    void badSelection() {
        ask(rules, "查物流", "A");
        assertThat(ask(rules, "查第三笔物流", null).action()).isEqualTo("HANDOFF");
        assertThat(rules.chat(new SupportAgent.Request("查询订单Ｃ物流", null), new MockHttpSession()).action())
                .isEqualTo("HANDOFF");
        assertThat(rules.metrics().get("get_shipping")).isOne();
    }

    @Test
    @DisplayName("时间和品牌不能当作选单，简写订单也要明确切换或拦截")
    void distinguishOrderFromTime() {
        assertThat(ask(rules, "Apple Watch 发货了吗", null).action()).isEqualTo("ASK");
        assertThat(ask(rules, "查一下 A 单", null).orderRef()).isEqualTo("A");
        assertThat(ask(rules, "第二天能到吗", null).orderRef()).isEqualTo("A");
        assertThat(ask(rules, "换成 B 单", null).orderRef()).isEqualTo("B");
        assertThat(ask(rules, "查一下 C 单", null).action()).isEqualTo("HANDOFF");
    }

    @Test
    @DisplayName("模型提议转人工时保留原因和已核查情况，禁止二次自动回复")
    void handoff() {
        SupportController service = create("model", false);
        given(model.predict(eq("查物流"), anyList(), eq("SELECTED_A"))).willReturn(
                new ModelClient.Prediction("查物流", 0.98, "HANDOFF", 0.95, "", Map.of(), "已退款"));
        SupportAgent.Reply reply = ask(service, "查物流", "A");
        assertThat(reply.action()).isEqualTo("HANDOFF");
        assertThat(reply.reason()).isEqualTo("model_handoff");
        assertThat(reply.reply()).doesNotContain("已退款");
        assertThat(service.metrics().get("get_shipping")).isZero();
        assertThat(ask(service, "再试一次", null).action()).isEqualTo("STOP");
    }

    private SupportAgent.Reply ask(SupportController controller, String message, String ref) {
        return controller.chat(new SupportAgent.Request(message, ref), session);
    }
}
