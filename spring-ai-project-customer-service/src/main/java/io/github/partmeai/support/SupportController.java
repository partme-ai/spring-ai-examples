package io.github.partmeai.support;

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

/**
 * 客服 API。服务端按会话串行处理，避免并发换单时交叉返回数据。
 *
 * <p>从 HTTP 会话取得客服状态，校验本轮输入后交给 SupportAgent，并对外提供当前进程的客服统计接口。
 *
 * @author loong10k
 * @since 2026-12-16
 * @see SupportAgent
 */
@RestController
@RequestMapping("/api/customer-service")
@RequiredArgsConstructor
class SupportController {
    /**
     * 保存会话历史的配置。
     */
    private static final String HISTORY = SupportController.class.getName() + ".conversation";
    /**
     * 接收会话并协调客服业务处理的组件。
     */
    private final SupportAgent agent;

    /**
     * 仅接受当轮发言和可选的订单短引用，身份和聊天历史不由客户端指定。
     *
     * @param request 本次操作的输入请求
     * @param session 当前客服会话及其处理状态
     * @return 用于发起对话请求的客户端
     */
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

    /**
     * 汇总应用启动以来的消息、工具调用与接管次数，不返回对话内容。
     *
     * @return 本次操作得到的 {@code Map<String, Long>} 结果
     */
    @GetMapping("/metrics")
    public Map<String, Long> metrics() {
        return agent.metrics();
    }
}
