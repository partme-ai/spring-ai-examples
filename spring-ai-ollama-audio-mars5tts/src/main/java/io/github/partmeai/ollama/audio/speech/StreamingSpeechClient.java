package io.github.partmeai.ollama.audio.speech;

import org.springframework.ai.model.StreamingModel;
import reactor.core.publisher.Flux;

import java.io.InputStream;

/**
 * The {@link StreamingSpeechClient} interface provides a way to interact with the OpenAI
 * Text-to-Speech (TTS) API using a streaming approach, allowing you to receive the
 * generated audio in a real-time fashion.
 *
 * <p>以响应式序列提供语音合成输出，调用方按数据到达顺序消费结果。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-28
 */
@FunctionalInterface
public interface StreamingSpeechClient extends StreamingModel<SpeechPrompt, SpeechResponse> {

    /**
     * Generates a stream of audio bytes from the provided text message.
     *
     * @param message the text message to be converted to audio
     * @return a Flux of audio bytes representing the generated speech
     */
    default Flux<InputStream> stream(String message) {
        SpeechPrompt prompt = new SpeechPrompt(message);
        return stream(prompt).map(SpeechResponse::getResult).map(Speech::getOutput);
    }

    /**
     * Sends a speech request to the OpenAI TTS API and returns a stream of the resulting
     * speech responses.
     *
     * @param prompt the speech prompt containing the input text and other parameters
     * @return a Flux of speech responses, each containing a portion of the generated
     * audio
     */
    @Override
    Flux<SpeechResponse> stream(SpeechPrompt prompt);

}
