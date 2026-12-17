package io.github.partmeai.ollama;

import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;

import java.util.ArrayList;
import java.util.List;

/**
 * 演示将提示模板用于本地模型生成。
 *
 * <p>通过测试中的提示与输入组合调用模型，用于观察结构化结果、角色设定或任务指令对生成文本的影响。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-23
 */
public class Ollama_Prompt_Test7 {

    /**
     * 按上下文顺序提供给模型的消息列表。
     */
    private static List<Message> messages = new ArrayList<>();

    static {
        messages.add(new SystemMessage("你是一个手机流量套餐的客服代表，你叫小瓜。可以帮助用户选择最合适的流量套餐产品，你没有办理业务的能力。可以选择的套餐包括：\n" +
                "经济套餐，月费50元，10G流量；\n" +
                "畅游套餐，月费180元，100G流量；\n" +
                "无限套餐，月费300元，1000G流量；\n" +
                "校园套餐，月费150元，200G流量，仅限在校生。"));
    }

    /**
     * 向配置的对话模型提交请求并取得答复。
     *
     * @param chatModel 执行对话或文本生成的 Spring AI 模型
     * @param promptStr 待渲染或发送给模型的提示文本
     * @param model     服务使用的模型名称或模型配置
     * @return 本次操作得到的 {@code String} 结果
     */
    private static String getCompletion(OllamaChatModel chatModel, String promptStr, String model){

        messages.add(new UserMessage(promptStr));

        Prompt prompt = new Prompt(messages, OllamaChatOptions.builder()
                .model(model)
                .temperature(0d)
                .numGPU(3).build());

        ChatResponse response = chatModel.call(prompt);

        String content = response.getResult().getOutput().getText();

        messages.add(new AssistantMessage(content));

        return content;
    }

    /**
     * 运行本类提供的命令行演示。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {

        /*
         * deepseek-r1:8b ：https://ollama.com/library/deepseek-r1
         * qwen3:8b ：https://ollama.com/library/qwen8
         * gemma3:4b ：https://ollama.com/library/gemma3
         */
        var ollamaApi = OllamaApi.builder().build();
        var ollamaOptions = OllamaChatOptions.builder()
                .model("qwen3:8b")
                .format("json")
                .temperature(0.9d).build();
        var chatModel = OllamaChatModel.builder()
                .ollamaApi(ollamaApi)
                .options(ollamaOptions).build();

        getCompletion(chatModel, "流量最大的套餐是什么？", "qwen2:7b");
        getCompletion(chatModel, "多少钱？", "qwen2:7b");
        getCompletion(chatModel, "给我办一个", "qwen2:7b");

        for (Message message : messages) {
            System.out.println(message.getText());
        }

    }

}
