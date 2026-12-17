package io.github.partmeai.openai.service;

import java.util.function.Function;

/**
 * 为工具调用示例返回模拟天气数据。
 *
 * <p>为函数调用示例返回固定天气结果，便于验证模型能否调用该函数并使用结构化响应。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
public class MockWeatherService implements Function<MockWeatherService.Request, MockWeatherService.Response> {

    /**
     * 按城市编号读取缓存或查询天气接口。
     *
     * @param request 本次操作的输入请求
     * @return 包含温度和空气质量读数的天气信息
     */
    @Override
    public Response apply(Request request) {
        return new Response(30.0, Unit.C);
    }

    /**
     * 定义天气接口支持的温度单位。
     *
     * <p>使调用方能够明确指定或读取温度采用摄氏还是华氏标度。
     *
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-04-06
     */
    public enum Unit {
        /**
         * 摄氏温度。
         */
        C,
        /**
         * 华氏温度。
         */
        F
    }

    /**
     * 承载按城市查询天气所需的参数。
     *
     * <p>作为此调用流程的结构化数据载体，采用 {@code location}、{@code unit} 等组件传递输入或输出。
     *
     * @param location 要查询的地点
     * @param unit     当前天气信息使用的温度单位
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-04-06
     */
    public record Request(String location, Unit unit) {
    }

    /**
     * 承载城市天气的温度、湿度及空气质量读数。
     *
     * <p>作为模拟天气工具的响应，在结构化输出中提供读数和对应的温度单位。
     *
     * @param temp 本次调用的采样温度
     * @param unit 当前天气信息使用的温度单位
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-04-06
     */
    public record Response(double temp, Unit unit) {
    }

}
