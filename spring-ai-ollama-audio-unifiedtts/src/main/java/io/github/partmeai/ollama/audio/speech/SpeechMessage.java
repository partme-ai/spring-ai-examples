package io.github.partmeai.ollama.audio.speech;

import java.util.Objects;

/**
 * The {@link SpeechMessage} class represents a single text message to be converted to
 * speech by the UnifiedTTS API.
 *
 * <p>封装传给语音模型的文本或其他请求内容，作为组装合成提示的输入消息。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2026.06.28
 */
public class SpeechMessage {

    /**
     * 待处理的文本内容。
     */
    private String text;

    /**
     * Constructs a new {@link SpeechMessage} object with the given text.
     *
     * @param text the text to be converted to speech
     */
    public SpeechMessage(String text) {
        this.text = text;
    }

    /**
     * Returns the text of this speech message.
     *
     * @return the text of this speech message
     */
    public String getText() {
        return text;
    }

    /**
     * Sets the text of this speech message.
     *
     * @param text the new text for this speech message
     */
    public void setText(String text) {
        this.text = text;
    }

    /**
     * 比较给定对象与当前对象是否相等。
     *
     * @param o 待比较对象
     * @return 对象相等时为 {@code true}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SpeechMessage that)) {
            return false;
        }
        return Objects.equals(text, that.text);
    }

    /**
     * 计算当前对象的哈希值。
     *
     * @return 基于当前对象参与比较的内容计算的哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(text);
    }

}
