package io.github.partmeai.hotel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;

/**
 * 提供用于筛选与推荐的本地酒店数据。
 *
 * <p>从仓库内的数据资源读取酒店候选，按位置、评分、设施等请求条件筛选。筛选结果供推荐控制器使用。
 *
 * @author loong10k
 * @since 2026-12-16
 * @see HotelCatalog.Hotel
 */
@Component
public class HotelCatalog {
    /**
     * 待筛选的酒店集合。
     */
    private final List<Hotel> hotels;

    /**
     * 使用传入的参数初始化 {@code HotelCatalog}。
     *
     * @param mapper 处理 JSON 序列化与反序列化的对象映射器
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    public HotelCatalog(JsonMapper mapper) throws IOException {
        try (InputStream input = new ClassPathResource("hotel.json").getInputStream()) {
            hotels = List.of(mapper.readValue(input, Hotel[].class));
        }
    }

    /**
     * 返回当前集合或存储中的条目数。
     *
     * @return 本次操作得到的 {@code int} 结果
     */
    int size() {
        return hotels.size();
    }

    /**
     * 从已登记的数据中查找符合条件的记录。
     *
     * @param keyword   用于筛选候选结果的关键词
     * @param budget    可接受的价格上限
     * @param minRating 允许保留的最低酒店评分
     * @param limit     应用于当前查询或结果集合的上限
     * @return 查找或转换后的 {@code List<Hotel>} 结果
     */
    public List<Hotel> find(String keyword, double budget, double minRating, int limit) {
        if (!Double.isFinite(budget) || !Double.isFinite(minRating) || budget < 0
                || minRating < 0 || minRating > 5 || limit < 1 || limit > 10) {
            throw new IllegalArgumentException("预算须非负，评分应在 0 到 5，推荐数量应在 1 到 10");
        }
        String term = keyword.strip();
        return hotels.stream().filter(h -> h.price() <= budget && h.rating() >= minRating)
                .filter(h -> h.name().contains(term) || h.address().contains(term) || h.facilities().contains(term))
                .sorted(Comparator.comparingDouble(Hotel::rating).reversed()
                        .thenComparingDouble(Hotel::price).thenComparingInt(Hotel::id))
                .limit(limit).toList();
    }

    /**
     * 描述酒店候选的名称、位置、价格和设施。
     *
     * <p>提供本地酒店目录筛选时使用的字段，并随候选结果返回以供前端核对。
     *
     * @param id         酒店在本地目录中的编号
     * @param name       当前条目或上游模型的名称
     * @param address    地址
     * @param facilities 要求具备或酒店已有的设施
     * @param price      酒店价格
     * @param rating     酒店评分
     * @author loong10k
     * @since 2026-12-16
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Hotel(@JsonProperty("hotel_id") int id, String name, String address,
                        String facilities, double price, double rating) {
    }
}
