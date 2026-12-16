package com.github.partmeai.ollama;

import com.github.partmeai.ollama.api.UnifiedTtsAudioApi;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.util.Objects;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class SpringAiOllamaApplicationTests {
    private static HttpServer server;

    @Autowired
    private UnifiedTtsAudioSpeechModel model;

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/common/tts-sync", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] bytes = """
                    {"success":true,"data":{"request_id":"test","audio_url":"/hello.wav","file_size":128}}
                    """.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(body.contains("hello world") ? 200 : 400, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        registry.add("spring.ai.unifiedtts.base-url", () -> "http://127.0.0.1:" + server.getAddress().getPort());
        registry.add("spring.ai.unifiedtts.api-key", () -> "local-test");
    }

    @AfterAll
    static void closeServer() {
        if (Objects.nonNull(server)) {
            server.stop(0);
        }
    }

    @Test
    @DisplayName("使用自动配置的真实客户端向本地 HTTP 服务发送语音请求")
    void contextLoads() {
        UnifiedTtsAudioApi.SpeechResponse.AudioFile audio = model.call("hello world");
        assertEquals("/hello.wav", audio.audioUrl());
        assertEquals(128L, audio.fileSize());
    }
}
