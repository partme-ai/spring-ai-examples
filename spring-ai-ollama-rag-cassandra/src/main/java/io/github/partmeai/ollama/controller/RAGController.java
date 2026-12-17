package io.github.partmeai.ollama.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 提供基于文档检索和模型生成的接口。
 *
 * <p>将向量召回的文档内容放入模型上下文，用于生成基于资料的回答。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-26
 */
@RestController
class RAGController {
    /**
     * 执行对话或文本生成的 Spring AI 模型。
     */
    private final ChatClient chatModel;
    /**
     * 读写和检索文档向量的存储。
     */
    private final VectorStore vectorStore;

    /**
     * 使用传入的参数初始化 {@code RAGController}。
     *
     * @param chatModel   执行对话或文本生成的 Spring AI 模型
     * @param vectorStore 读写和检索文档向量的存储
     */
    RAGController(ChatClient chatModel, VectorStore vectorStore) {
        this.chatModel = chatModel;
        this.vectorStore = vectorStore;
    }

    // 假设我们已经从包含人员信息的文件中读取了文档
    // 并按照上一节的描述将其存储在 VectorStore 中。

    /**
     * 检索相关文档并将其作为上下文传给对话模型。对应路径片段为 {@code /ai/rag/people}。
     *
     * @param name 当前条目或上游模型的名称
     * @return 本次操作得到的 {@code Person} 结果
     */
    @GetMapping("/ai/rag/people")
    Person chatWithRag(@RequestParam String name) {
        // 使用自然语言查询 VectorStore，查找有关个人的信息。
        List<Document> similarDocuments = vectorStore.similaritySearch(
                SearchRequest.builder().query(name).topK(2).build());
        String information = similarDocuments.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));

        //构建 systemMessage 以指示人工智能模型使用传递的信息
        // 回答问题。
        var systemPromptTemplate = new SystemPromptTemplate("""
                You are a helpful assistant.
                
                Use the following information to answer the question:
                {information}
                """);
        var systemMessage = systemPromptTemplate.createMessage(
                Map.of("information", information));

        // 使用 BeanOutputConverter 将响应解析为 Person 的实例。
        var outputParser = new BeanOutputConverter<>(Person.class);

        // 构建用户信息（userMessage），要求人工智能模型介绍这个人。
        PromptTemplate userMessagePromptTemplate = new PromptTemplate("""
                Tell me about {name} as if current date is {current_date}.
                
                {format}
                """);
        Map<String, Object> model = Map.of("name", name,
                "current_date", LocalDate.now(),
                "format", outputParser.getFormat());
        var userMessage = new UserMessage(userMessagePromptTemplate.create(model).getContents());

        var prompt = new Prompt(List.of(systemMessage, userMessage));

        String response = chatModel.prompt(prompt).call().content();

        return outputParser.convert(response);
    }
}

/**
 * 承载用于演示结构化生成的人员信息。
 *
 * <p>承载结构化生成示例可直接反序列化的字段，便于验证模型输出是否符合目标结构。
 *
 * @param name              当前条目或上游模型的名称
 * @param dateOfBirth       出生日期
 * @param experienceInYears 从业年限
 * @param books             待处理的书目数据
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-26
 */
record Person(String name,
              String dateOfBirth,
              int experienceInYears,
              List<String> books) {
}