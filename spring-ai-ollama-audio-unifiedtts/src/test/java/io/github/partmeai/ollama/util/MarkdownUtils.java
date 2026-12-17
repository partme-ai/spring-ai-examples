package io.github.partmeai.ollama.util;

import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.text.TextContentRenderer;

/**
 * 提供示例所需的 Markdown 文本清理操作。
 * <p>创建于 2024/01/31。
 * <p>去除markdown格式，将markdown转成纯文本。
 *
 * <p>供语音示例在朗读前把 Markdown 转成纯文本并规范化标点，使模型生成的格式标记不进入合成内容。
 *
 * @author hzz
 * @since 2024-06-30
 */
public class MarkdownUtils {
    /**
     * 移除文本中的 Markdown 格式标记。
     *
     * @param markdownText 待处理的 Markdown 文本
     * @return 移除格式标记后的文本
     */
    public static String removeMarkdownTags(String markdownText) {
        Parser parser = Parser.builder().build();
        Node document = parser.parse(markdownText);
        // HtmlRenderer renderer = HtmlRenderer.builder().build(); //可以markdown转html
        TextContentRenderer renderer = TextContentRenderer.builder().build();
        return renderer.render(document);
    }

    /**
     * 将中文标点替换为对应的英文标点。
     *
     * @param text 待处理的文本内容
     * @return 替换标点后的文本
     */
    public static String convertChinesePunctuationToEnglish(String text) {
        String[] chinesePunctuations = {"，", "。", "！", "？", "：", "；", "“", "”", "‘", "’", "（", "）", "【", "】", "—", "…"};
        String[] englishPunctuations = {",", ".", "!", "?", ":", ";", "\"", "\"", "'", "'", "(", ")", "[", "]", "-", "..."};

        for (int i = 0; i < chinesePunctuations.length; i++) {
            text = text.replace(chinesePunctuations[i], englishPunctuations[i]);
        }
        return text;
    }

}