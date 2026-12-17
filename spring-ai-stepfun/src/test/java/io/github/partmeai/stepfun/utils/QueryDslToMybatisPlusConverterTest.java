package io.github.partmeai.stepfun.utils;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.querydsl.core.types.dsl.PathBuilder;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证查询表达式转换为 MyBatis-Plus 条件的行为。
 *
 * <p>覆盖的场景包括 保留条件分组和含空格的参数值，拒绝未映射字段。
 *
 * @author loong10k
 * @since 2026-12-16
 */
class QueryDslToMybatisPlusConverterTest {
    /**
     * 验证保留条件分组和含空格的参数值，拒绝未映射字段。
     */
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

    /**
     * 描述当前响应中的数据条目。
     *
     * <p>提供 QueryDSL 到 MyBatis-Plus 转换测试所需的实体字段，用于验证属性到列的映射。
     *
     * @author loong10k
     * @since 2026-12-16
     */
    static class Item {
        /**
         * 条目在当前数据集或响应中的标识。
         */
        private Long id;
        /**
         * 供展示的标题。
         */
        private String title;
    }
}
