package com.github.partmeai.support;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.WebUtils;

import java.util.Map;
import java.util.Objects;

/** 客服 API。服务端按会话串行处理，避免并发换单时交叉返回数据。 */
@RestController
@RequestMapping("/api/customer-service")
@RequiredArgsConstructor
class SupportController {
    private static final String HISTORY = SupportController.class.getName() + ".conversation";
    private final SupportAgent agent;

    /** 仅接受当轮发言和可选的订单短引用，身份和聊天历史不由客户端指定。 */
    @PostMapping("/chat")
    public SupportAgent.Reply chat(@RequestBody SupportAgent.Request request, HttpSession session) {
        if (!StringUtils.hasText(request.message()) || request.message().length() > 500
                || (Objects.nonNull(request.orderRef()) && request.orderRef().length() > 20)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "消息长度为 1 至 500 个字符");
        }
        synchronized (WebUtils.getSessionMutex(session)) {
            SupportAgent.Conversation conversation = (SupportAgent.Conversation) session.getAttribute(HISTORY);
            if (Objects.isNull(conversation)) {
                conversation = new SupportAgent.Conversation();
                session.setAttribute(HISTORY, conversation);
            }
            return agent.answer(conversation, request);
        }
    }

    /** 汇总应用启动以来的消息、工具调用与接管次数，不返回对话内容。 */
    @GetMapping("/metrics")
    public Map<String, Long> metrics() {
        return agent.metrics();
    }
}
