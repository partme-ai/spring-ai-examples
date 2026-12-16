package com.github.partmeai.stepfun.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.querydsl.core.types.Constant;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.Operation;
import com.querydsl.core.types.Ops;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.Predicate;

import java.util.Objects;

/** 将 QueryDSL 结构化条件转换为 MyBatis-Plus 参数化条件。仅允许实体映射的列。 */
public final class QueryDslToMybatisPlusConverter {

    private QueryDslToMybatisPlusConverter() {
    }

    public static <T> LambdaQueryWrapper<T> convert(Predicate predicate, Class<T> entityClass) {
        QueryWrapper<T> wrapper = new QueryWrapper<>(entityClass);
        if (Objects.nonNull(predicate)) {
            TableInfo table = TableInfoHelper.getTableInfo(entityClass);
            if (Objects.isNull(table)) {
                throw new IllegalArgumentException("实体尚未注册到 MyBatis-Plus");
            }
            append(wrapper, predicate, table);
        }
        return wrapper.lambda();
    }

    private static <T> void append(QueryWrapper<T> wrapper, Expression<?> expression, TableInfo table) {
        if (!(expression instanceof Operation<?> operation) || !(operation.getOperator() instanceof Ops op)) {
            throw new IllegalArgumentException("不支持该 QueryDSL 表达式");
        }
        if (op == Ops.AND || op == Ops.OR) {
            wrapper.nested(left -> append(left, operation.getArg(0), table));
            if (op == Ops.OR) {
                wrapper.or();
            }
            wrapper.nested(right -> append(right, operation.getArg(1), table));
            return;
        }
        if (op == Ops.NOT) {
            wrapper.not(inner -> append(inner, operation.getArg(0), table));
            return;
        }
        if (!(operation.getArg(0) instanceof Path<?> path)) {
            throw new IllegalArgumentException("左侧应为实体属性");
        }
        String property = path.getMetadata().getName();
        String column = property.equals(table.getKeyProperty()) ? table.getKeyColumn()
                : table.getFieldList().stream().filter(field -> property.equals(field.getProperty()))
                        .map(TableFieldInfo::getColumn).findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("属性不存在"));
        if (op == Ops.IS_NULL || op == Ops.IS_NOT_NULL) {
            wrapper.isNull(op == Ops.IS_NULL, column).isNotNull(op == Ops.IS_NOT_NULL, column);
            return;
        }
        if (operation.getArgs().size() != 2 || !(operation.getArg(1) instanceof Constant<?> constant)) {
            throw new IllegalArgumentException("右侧应为常量");
        }
        Object value = constant.getConstant();
        switch (op) {
            case EQ -> wrapper.eq(column, value);
            case NE -> wrapper.ne(column, value);
            case GT -> wrapper.gt(column, value);
            case LT -> wrapper.lt(column, value);
            case GOE -> wrapper.ge(column, value);
            case LOE -> wrapper.le(column, value);
            case LIKE -> wrapper.apply(column + " LIKE {0}", value);
            case STARTS_WITH -> wrapper.likeRight(column, value);
            case ENDS_WITH -> wrapper.likeLeft(column, value);
            case STRING_CONTAINS -> wrapper.like(column, value);
            default -> throw new IllegalArgumentException("不支持的运算符 " + op);
        }
    }
}
