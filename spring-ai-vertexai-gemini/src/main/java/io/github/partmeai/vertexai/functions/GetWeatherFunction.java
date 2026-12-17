package io.github.partmeai.vertexai.functions;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.benmanes.caffeine.cache.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.retry.RetryUtils;
import org.springframework.http.HttpEntity;
import org.springframework.web.client.RestClient;

import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * 免费天气查询
 * https://www.sojson.com/api/weather.html
 *
 * <p>先读取按城市缓存的数据，未命中时请求天气服务，再将上游结果转换为工具响应。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-15
 */
@Slf4j
public class GetWeatherFunction implements Function<GetWeatherFunction.Request, GetWeatherFunction.Response> {

    //请求连接地址
    /**
     * 根据城市编号查询天气的上游接口地址，初始值为 {@code "http://t.weather.sojson.com/api/weather/city"}。
     */
    private final static String SOJSON_WEATHER_URL = "http://t.weather.sojson.com/api/weather/city";

    /**
     * 发送同步 HTTP 请求的客户端。
     */
    private final static RestClient restClient = RestClient.builder().baseUrl(SOJSON_WEATHER_URL)
            .defaultStatusHandler(RetryUtils.DEFAULT_RESPONSE_ERROR_HANDLER).build();

    /**
     * 缓存上游天气或地区查询结果的有界缓存。
     */
    private final LoadingCache<String, Optional<JSONObject>> WEATHER_DATA_CACHES = Caffeine.newBuilder()
            // 设置写缓存后1个小时过期
            .expireAfterWrite(1, TimeUnit.HOURS)
            // 设置缓存容器的初始容量为10
            .initialCapacity(10)
            // 设置缓存最大容量为100，超过100之后就会按照LRU最近虽少使用算法来移除缓存项
            .maximumSize(100)
            // 设置要统计缓存的命中率
            .recordStats()
            // 设置缓存的移除通知
            .removalListener(new RemovalListener<String, Optional<JSONObject>>() {

                /**
                 * 处理或记录缓存条目被移除的事件。
                 *
                 * @param key 用于定位配置或条目的键
                 * @param value 传给接口或经过映射的值
                 * @param cause 导致当前异常的原始原因
                 */
                @Override
                public void onRemoval(String key, Optional<JSONObject> value, RemovalCause cause) {
                    log.info("{} was removed, cause is {}", key, cause);
                }

            })
            // build方法中可以指定CacheLoader，在缓存不存在时通过CacheLoader的实现自动加载缓存
            .build(new CacheLoader<String, Optional<JSONObject>>() {

                /**
                 * 读取并解析当前来源的数据。
                 *
                 * @param city_code 天气服务使用的城市编号
                 * @return 找到的结果，未找到时为空
                 * @throws Exception 当前操作无法按所需条件完成时
                 */
                @Override
                public Optional<JSONObject> load(String city_code) throws Exception {
                    HttpEntity<String> response = restClient.get().uri(String.format("/api/weather/city/%s", city_code))
                            .retrieve().toEntity(String.class);
                    String bodyString = response.getBody();
                    log.info("city_code {} >> weather :  {}", city_code, bodyString);
                    JSONObject jsonObject = JSONObject.parseObject(bodyString);
                    return Optional.ofNullable(jsonObject);
                }
            });

    /**
     * 按城市编号读取缓存或查询天气接口。
     *
     * @param request 本次操作的输入请求
     * @return 包含温度和空气质量读数的天气信息
     */
    @Override
    public Response apply(Request request) {
        Optional<JSONObject> opt = WEATHER_DATA_CACHES.get(request.cityId());
        if (opt.isPresent()) {
            JSONObject jsonObject = opt.get();
            JSONObject data = jsonObject.getJSONObject("data");
            return new Response(data.getDouble("wendu"), data.getDouble("pm25"), data.getDouble("pm10"),
                    data.getString("quality"), data.getDouble("wendu"), Unit.C);
        }
        return new Response(30.0, Unit.C);
    }

    /**
     * 定义天气接口支持的温度单位。
     *
     * <p>使调用方能够明确指定或读取温度采用摄氏还是华氏标度。
     *
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-04-15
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
     * <p>城市编号确定缓存与天气查询目标，温度单位用于解释响应中的读数。
     *
     * @param cityId 天气服务使用的城市编号
     * @param unit   当前天气信息使用的温度单位
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-04-15
     */
    @JsonClassDescription("Get the weather in location")
    public record Request(String cityId, Unit unit) {
    }

    /**
     * 承载城市天气的温度、湿度及空气质量读数。
     *
     * <p>将上游天气读取结果转换为供调用方使用的温度、湿度和空气质量数值。
     *
     * @param shidu   天气接口返回的相对湿度读数
     * @param pm25    PM2.5 读数
     * @param pm10    PM10 读数
     * @param quality 天气接口给出的空气质量描述
     * @param wendu   按指定单位表示的温度
     * @param unit    当前天气信息使用的温度单位
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-04-15
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Response(
            @JsonProperty("shidu") double shidu,
            @JsonProperty("pm25") double pm25,
            @JsonProperty("pm10") double pm10,
            @JsonProperty("quality") String quality,
            @JsonProperty("wendu") double wendu,
            @JsonProperty("unit") Unit unit) {
        /**
         * 用指定的温度和单位创建天气响应。
         *
         * @param wendu 按指定单位表示的温度
         * @param unit  当前天气信息使用的温度单位
         */
        public Response(double wendu, Unit unit) {
            this(0.0, 0.0, 0.0, "", wendu, unit);
        }

    }

}
