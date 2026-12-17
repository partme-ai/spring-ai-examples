package io.github.partmeai.ollama.audio.speech;



import org.springframework.ai.model.Model;

import java.io.InputStream;

/**
 * The {@link SpeechModel} interface provides a way to interact with the ChatTTS
 * Text-to-Speech (TTS) API. It allows you to convert text input into lifelike spoken
 * audio.
 *
 * <p>定义 Spring AI 语音合成的模型级调用契约，将统一的提示和选项交给具体供应端实现。
 *
 * @author hiwepy@gmail.com
 * @since 2026.06.28
 */
@FunctionalInterface
public interface SpeechModel extends Model<SpeechPrompt, SpeechResponse> {

    /**
     * Generates spoken audio from the provided text message.
     *
     * @param message the text message to be converted to audio
     * @return the resulting audio bytes
     */
    default InputStream call(String message) {
        SpeechPrompt prompt = new SpeechPrompt(message);
        return call(prompt).getResult().getOutput();
    }

    /**
     * Sends a speech request to the OpenAI TTS API and returns the resulting speech
     * response.
     *
     * @param request the speech prompt containing the input text and other parameters
     * @return the speech response containing the generated audio
     */
    @Override
    SpeechResponse call(SpeechPrompt request);

}
