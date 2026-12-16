package com.github.partmeai.hotel;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.List;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HotelCatalogTest {
    @Test
    @DisplayName("使用仓库内酒店数据按位置、价格和评分筛选，限制返回数")
    void search() throws Exception {
        HotelCatalog catalog = new HotelCatalog(JsonMapper.builder().build());
        assertEquals(1133, catalog.size());
        List<HotelCatalog.Hotel> results = catalog.find("北京", 800, 4, 4);
        assertFalse(results.isEmpty());
        assertTrue(results.size() <= 4);
        assertTrue(results.stream().allMatch(h -> h.price() <= 800 && h.rating() >= 4));
        assertTrue(catalog.find("不存在的地区", 50, 0, 3).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> catalog.find("北京", 1000, 0, 0));
    }
}
