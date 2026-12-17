package io.github.partmeai.amazon.bedrock.functions;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

/**
 * 工具函数注册：使用 Spring AI 1.1.x {@link FunctionToolCallback} API（替代已移除的 FunctionCallback）。
 *
 * <p>把天气或地区等示例能力注册到 Spring 容器，供需要工具或函数调用的对话请求选择。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-15
 */
@Configuration
public class FunctionConfig {

    /**
     * 注册按城市编号查询天气的工具。
     *
     * @return 本次操作得到的 {@code Function<GetWeatherFunction.Request, GetWeatherFunction.Response>} 结果
     */
    @Bean
    @Description("获取天气：根据给出的城市ID获取天气信息")
    public Function<GetWeatherFunction.Request, GetWeatherFunction.Response> weatherFunction() {
        return new GetWeatherFunction();
    }

    /**
     * 注册按 IP 地址查询地区的模型工具。
     *
     * @return 封装可调用方法的工具回调
     */
    @Bean
    public ToolCallback ipRegionFunctionInfo() {
        return FunctionToolCallback.builder("getLocationByIp", new PconlineRegionFunction())
                .description("IP地址解析: 根据IP解析IP所在位置信息")
                .inputType(PconlineRegionFunction.Request.class)
                .inputSchema(
                        """
                                {
                                  "type": "object",
                                  "properties": {
                                    "ip": {
                                      "type": "string"
                                    }
                                  },
                                  "required": ["ip"]
                                }""")
                .toolCallResultConverter((response, _type) -> String.format("您的IP当前位置是：%s",
                        ((PconlineRegionFunction.Response) response).addr()))
                .build();
    }
}
