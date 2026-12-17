package io.github.partmeai.ollama;

import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;

import java.util.Scanner;

/**
 * 演示或验证本地模型的对话生成调用。
 *
 * <p>以独立请求验证模型调用及返回内容，区分同步调用、流式生成或工具选择等路径。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-05-05
 */
public class OllamaChatTest {

    /**
     * 运行本类提供的命令行演示。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {

         var ollamaApi = OllamaApi.builder().build();
        var chatModel = OllamaChatModel.builder()
                .ollamaApi(ollamaApi)
                .options(OllamaChatOptions.builder()
                        .model("qwen:7b")
                        .temperature(0.9d)
                        .build())
                .build();

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print(">>> ");
            String message = scanner.nextLine();
            if (message.equals("exit")) {
                break;
            }
            String resp = chatModel.call(message);
            System.out.println("<<< " + resp);
        }
    }

}
