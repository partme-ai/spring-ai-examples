package io.github.partmeai.ollama.audio.speech;


import org.springframework.ai.model.Model;

import java.io.InputStream;

/**
 * The {@link SpeechClient} interface provides a way to interact with the ChatTTS
 * Text-to-Speech (TTS) API. It allows you to convert text input into lifelike spoken
 * audio.
 *
 * <p>提供将文本转换为音频的调用契约，调用方可提交文本或带合成参数的请求。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2026.06.28
 */
@FunctionalInterface
public interface SpeechClient extends Model<SpeechPrompt, SpeechResponse> {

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
