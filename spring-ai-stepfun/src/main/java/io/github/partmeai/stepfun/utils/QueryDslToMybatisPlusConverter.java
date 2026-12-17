package io.github.partmeai.stepfun.utils;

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

/**
 * 将 QueryDSL 结构化条件转换为 MyBatis-Plus 参数化条件。仅允许实体映射的列。
 *
 * <p>递归转换谓词中的逻辑与比较运算，依据 MyBatis-Plus 表映射将实体属性解析为数据库列。无法映射的表达式会被拒绝。
 *
 * @author hiwepy
 * @since 2025-02-27
 * @see com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
 */
public final class QueryDslToMybatisPlusConverter {

    /**
     * 构造 {@code QueryDslToMybatisPlusConverter} 实例，供当前类内部使用。
     */
    private QueryDslToMybatisPlusConverter() {
    }

    /**
     * 将 QueryDSL 谓词转换为 MyBatis-Plus 查询条件。空谓词生成无过滤条件的包装器。
     *
     * @param <T>         查询包装器对应的实体类型
     * @param predicate   用于匹配候选结果的条件
     * @param entityClass 待查询实体的 Java 类型
     * @return 包含转换结果的 Lambda 查询包装器
     * @throws IllegalArgumentException 实体缺少映射或谓词包含不支持的表达式时
     */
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

    /**
     * 递归解析逻辑运算和比较表达式，将条件追加到查询包装器。
     *
     * @param <T>        查询包装器对应的实体类型
     * @param wrapper    承载已组装查询条件的对象
     * @param expression 待处理的查询表达式
     * @param table      用于将实体属性解析为数据库列的表映射
     * @throws IllegalArgumentException 表达式、运算符或属性无法转换时
     */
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
