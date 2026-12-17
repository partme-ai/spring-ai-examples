package io.github.partmeai.ollama.audio.speech;


import io.github.partmeai.ollama.api.common.OllamaApiException;
import io.github.partmeai.ollama.metadata.audio.ChatTtsAudioSpeechMetadata;
import org.springframework.ai.model.ModelResult;
import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.Objects;

/**
 * The Speech class represents the result of speech synthesis from an AI model. It
 * implements the ModelResult interface with the output type of byte array.
 *
 * <p>承载一次语音生成输出及对应的生成元数据，供语音模型从上游响应构造结果。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024.06.28
 */
public class Speech implements ModelResult<InputStream> {

    /**
     * 本次请求或处理的文件。
     */
    private String file;
    /**
     * 请求或资源的访问地址。
     */
    private String url;

    /**
     * 用于描述本段语音的元数据。
     */
    private ChatTtsAudioSpeechMetadata speechMetadata;

    /**
     * 构造 {@code Speech} 实例。
     */
    public Speech() {
    }

    /**
     * 使用传入的参数初始化 {@code Speech}。
     *
     * @param file 本次请求或处理的文件
     * @param url  请求或资源的访问地址
     */
    public Speech(String file, String url) {
        this.file = file;
        this.url = url;
    }

    /**
     * 取得生成或转换后的输出。
     *
     * @return 生成或转换后的输出
     */
    @Override
    public InputStream getOutput() {
        if (StringUtils.hasText(this.file)) {
            File file1 = new File(this.file);
            if (file1.exists() && file1.isFile()) {
                try {
                    return new FileInputStream(file1);
                } catch (Exception e) {
                    throw new OllamaApiException("Audio File Read Error, ", e);
                }
            }
        }
        if (StringUtils.hasText(this.url)) {
            try {
                return new URL(this.url).openStream();
            } catch (Exception e) {
                throw new OllamaApiException("Audio File Read Error, ", e);
            }
        }
        return null;
    }

    /**
     * 返回当前生成结果或响应附带的元数据。
     *
     * @return 当前结果或响应附带的元数据
     */
    @Override
    public ChatTtsAudioSpeechMetadata getMetadata() {
        return speechMetadata != null ? speechMetadata : ChatTtsAudioSpeechMetadata.NULL;
    }

    /**
     * 指定用于描述本段语音的元数据。
     *
     * @param speechMetadata 用于描述本段语音的元数据
     * @return 当前配置对象，便于继续设置其他选项
     */
    public Speech withSpeechMetadata(@Nullable ChatTtsAudioSpeechMetadata speechMetadata) {
        this.speechMetadata = speechMetadata;
        return this;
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
        if (!(o instanceof Speech that)) {
            return false;
        }
        return StringUtils.endsWithIgnoreCase(file, that.file)
                && Objects.equals(speechMetadata, that.speechMetadata);
    }

    /**
     * 计算当前对象的哈希值。
     *
     * @return 基于当前对象参与比较的内容计算的哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(file, speechMetadata);
    }

    /**
     * 生成当前对象的可读字符串表示。
     *
     * @return 当前对象的字符串表示
     */
    @Override
    public String toString() {
        return "Speech{" + "audio=" + file + ", speechMetadata=" + speechMetadata + '}';
    }

}
