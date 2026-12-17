package io.github.partmeai.ollama;

import org.springframework.ai.document.Document;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaEmbeddingOptions;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
import java.util.Scanner;

/**
 * 验证或演示文本向量生成和输入处理。
 *
 * <p>从文本或文档构造嵌入请求，供开发者检查向量生成和输入处理过程。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-05-05
 */
public class OllamaEmbeddingTest {

    /**
     * 运行本类提供的命令行演示。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {

        /*
         * bge-m3 ：https://ollama.com/library/bge-m3
         */
        var ollamaApi = OllamaApi.builder().build();
        var ollamaOptions = OllamaEmbeddingOptions.builder().model("bge-m3:latest").build();
        var embeddingModel = OllamaEmbeddingModel.builder().ollamaApi(ollamaApi)
                .options(ollamaOptions).build();
        //测试数据
        VectorStore vectorStore = SimpleVectorStore.builder(embeddingModel).build();
        vectorStore.add(List.of(
                new Document("白日依山尽，黄河入海流。欲穷千里目，更上一层楼。"),
                new Document("青山依旧在，几度夕阳红。白发渔樵江渚上，惯看秋月春风。"),
                new Document("一片孤城万仞山，羌笛何须怨杨柳。春风不度玉门关。"),
                new Document("危楼高百尺，手可摘星辰。不敢高声语，恐惊天上人。")
        ));
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("请输入关键词: ");
            String message = scanner.nextLine();
            if (message.equals("exit")) {
                break;
            }
            List<Document> documents = vectorStore.similaritySearch(SearchRequest.builder().query(message).topK(3).build());
            System.out.println("查询结果: ");
            for (Document doc : documents) {
                System.out.println(doc.getFormattedContent());
            }
        }
    }

}
