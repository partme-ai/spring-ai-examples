package io.github.partmeai.hotel;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * 提供酒店推荐的 HTTP 接口。
 *
 * <p>先根据请求条件筛选本地酒店，再据候选结果组织推荐说明。调用方可以同时检查结构化酒店数据与模型生成的文本。
 *
 * @author loong10k
 * @since 2026-12-16
 */
@RestController
public class HotelController {
    /**
     * 酒店候选数据目录。
     */
    private final HotelCatalog catalog;
    /**
     * Spring AI 对话客户端。
     */
    private final ChatClient chat;

    /**
     * 使用传入的参数初始化 {@code HotelController}。
     *
     * @param catalog 酒店候选数据目录
     * @param builder 用于装配组件的构建器
     */
    public HotelController(HotelCatalog catalog, ChatClient.Builder builder) {
        this.catalog = catalog;
        this.chat = builder.build();
    }

    /**
     * 筛选酒店候选并生成与结果相符的推荐说明。对应路径片段为 {@code /hotels}。
     *
     * @param keyword   用于筛选候选结果的关键词
     * @param budget    可接受的价格上限
     * @param minRating 允许保留的最低酒店评分
     * @param limit     应用于当前查询或结果集合的上限
     * @param explain   结果的解释
     * @return 本次操作得到的 {@code Recommendation} 结果
     */
    @GetMapping("/hotels")
    public Recommendation recommend(@RequestParam(defaultValue = "") String keyword,
                                    @RequestParam(defaultValue = "1000") double budget,
                                    @RequestParam(defaultValue = "0") double minRating,
                                    @RequestParam(defaultValue = "3") int limit, @RequestParam(defaultValue = "false") boolean explain) {
        List<HotelCatalog.Hotel> results;
        try {
            results = catalog.find(keyword, budget, minRating, limit);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
        if (results.isEmpty() || !explain) {
            return new Recommendation(results, "");
        }
        String reason = chat.prompt().system("仅依据候选酒店，中文简述价格和设施取舍，不推测实时价格、库存。")
                .messages(new UserMessage(results.toString())).call().content();
        return new Recommendation(results, reason);
    }

    /**
     * 承载筛选得到的酒店和模型给出的推荐说明。
     *
     * <p>把已筛选的酒店候选与根据候选生成的推荐理由组合成接口响应。
     *
     * @param hotels      待筛选的酒店集合
     * @param explanation 生成结果的理由
     * @author loong10k
     * @since 2026-12-16
     */
    public record Recommendation(List<HotelCatalog.Hotel> hotels, String explanation) {
    }
}
