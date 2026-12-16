package com.github.partmeai.stepfun.utils;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.querydsl.core.types.dsl.PathBuilder;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueryDslToMybatisPlusConverterTest {
    static class Item {
        private Long id;
        private String title;
    }

    @Test
    @DisplayName("保留条件分组和含空格的参数值，拒绝未映射字段")
    void conditions() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), "test"), Item.class);
        PathBuilder<Item> item = new PathBuilder<>(Item.class, "item");
        LambdaQueryWrapper<Item> result = QueryDslToMybatisPlusConverter.convert(
                item.getString("title").eq("spring ai").or(item.getNumber("id", Long.class).gt(2L)), Item.class);
        assertTrue(result.getSqlSegment().contains("OR"));
        assertTrue(result.getParamNameValuePairs().containsValue("spring ai"));
        assertThrows(IllegalArgumentException.class, () -> QueryDslToMybatisPlusConverter.convert(
                item.getString("other").eq("data"), Item.class));
    }
}
