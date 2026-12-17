package io.github.partmeai.ollama.audio.speech;

import io.github.partmeai.ollama.ChatTtsAudioSpeechOptions;
import io.github.partmeai.ollama.api.ApiUtils;
import io.github.partmeai.ollama.api.ChatTtsAudioApi;
import org.springframework.ai.model.ModelOptions;
import org.springframework.ai.model.ModelRequest;

import java.util.Objects;

/**
 * The {@link SpeechPrompt} class represents a request to the OpenAI Text-to-Speech (TTS)
 * API. It contains a list of {@link SpeechMessage} objects, each representing a piece of
 * text to be converted to speech.
 *
 * <p>将待合成的输入与本次请求选项组合，允许调用方为单次推理覆盖默认语音参数。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2026.06.28
 */
public class SpeechPrompt implements ModelRequest<SpeechMessage> {

    /**
     * 本次音频合成使用的模型选项。
     */
    private ChatTtsAudioSpeechOptions speechOptions;

    /**
     * 提交给当前处理流程的消息。
     */
    private final SpeechMessage message;

    /**
     * 用传入的数据和未指定项的默认设置创建 {@code SpeechPrompt}。
     *
     * @param instructions 提供给语音模型的指令文本
     */
    public SpeechPrompt(String instructions) {
        this(new SpeechMessage(instructions), ChatTtsAudioSpeechOptions.builder()
                .temperature(ApiUtils.DEFAULT_TEMPERATURE)
                .topP(ApiUtils.DEFAULT_TOP_P)
                .topK(ApiUtils.DEFAULT_TOP_K)
                .withMaxInferTokens(ApiUtils.DEFAULT_MAX_INFER_TOKENS)
                .withMaxRefineTokens(ApiUtils.DEFAULT_MAX_REFINE_TOKENS)
                .withSpeed(ApiUtils.DEFAULT_SPEED)
                .withTextSeed(ApiUtils.DEFAULT_TEXT_SEED)
                .withCustomVoice(0)
                .withSkipRefine(0)
                .withStream(0)
                .withVoice(ChatTtsAudioApi.SpeechRequest.Voice.VOICE_SEED_1983_RESTORED_EMB.getValue())
                .build());
    }

    /**
     * 用传入的数据和未指定项的默认设置创建 {@code SpeechPrompt}。
     *
     * @param instructions  提供给语音模型的指令文本
     * @param speechOptions 本次音频合成使用的模型选项
     */
    public SpeechPrompt(String instructions, ChatTtsAudioSpeechOptions speechOptions) {
        this(new SpeechMessage(instructions), speechOptions);
    }

    /**
     * 用传入的数据和未指定项的默认设置创建 {@code SpeechPrompt}。
     *
     * @param speechMessage 提交给语音模型的消息
     */
    public SpeechPrompt(SpeechMessage speechMessage) {
        this(speechMessage, ChatTtsAudioSpeechOptions.builder()
                .temperature(ApiUtils.DEFAULT_TEMPERATURE)
                .topP(ApiUtils.DEFAULT_TOP_P)
                .topK(ApiUtils.DEFAULT_TOP_K)
                .withMaxInferTokens(ApiUtils.DEFAULT_MAX_INFER_TOKENS)
                .withMaxRefineTokens(ApiUtils.DEFAULT_MAX_REFINE_TOKENS)
                .withSpeed(ApiUtils.DEFAULT_SPEED)
                .withTextSeed(ApiUtils.DEFAULT_TEXT_SEED)
                .withCustomVoice(0)
                .withSkipRefine(0)
                .withStream(0)
                .withVoice(ChatTtsAudioApi.SpeechRequest.Voice.VOICE_SEED_1983_RESTORED_EMB.getValue())
                .build());
    }

    /**
     * 使用传入的参数初始化 {@code SpeechPrompt}。
     *
     * @param speechMessage 提交给语音模型的消息
     * @param speechOptions 本次音频合成使用的模型选项
     */
    public SpeechPrompt(SpeechMessage speechMessage, ChatTtsAudioSpeechOptions speechOptions) {
        this.message = speechMessage;
        this.speechOptions = speechOptions;
    }

    /**
     * 取得提供给语音模型的指令文本。
     *
     * @return 提供给语音模型的指令文本
     */
    @Override
    public SpeechMessage getInstructions() {
        return this.message;
    }

    /**
     * 返回当前模型使用的默认配置。
     *
     * @return 模型调用或客户端构建所用的选项
     */
    @Override
    public ModelOptions getOptions() {
        return speechOptions;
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
        if (!(o instanceof SpeechPrompt that)) {
            return false;
        }
        return Objects.equals(speechOptions, that.speechOptions) && Objects.equals(message, that.message);
    }

    /**
     * 计算当前对象的哈希值。
     *
     * @return 基于当前对象参与比较的内容计算的哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(speechOptions, message);
    }

}
