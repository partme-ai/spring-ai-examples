package io.github.partmeai.ollama;

import com.sun.net.httpserver.HttpServer;
import io.github.partmeai.ollama.api.UnifiedTtsAudioApi;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 验证 Ollama 示例的 Spring Bean 能够正常装配。
 *
 * <p>以该示例的测试配置创建 Spring 容器，覆盖启动时的依赖注入和组件自动装配。
 *
 * @author luffy
 * @since 2025-10-19
 */
@SpringBootTest
class SpringAiOllamaApplicationTests {
    /**
     * 用于测试的本机 HTTP 服务端。
     */
    private static HttpServer server;

    /**
     * 服务使用的模型名称或模型配置。
     */
    @Autowired
    private UnifiedTtsAudioSpeechModel model;

    /**
     * 启动测试服务并注册 Spring 动态属性。
     *
     * @param registry 注册和读取运行指标的计量注册表
     * @throws IOException 读取或写入 I/O 数据失败时
     */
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

    /**
     * 关闭用于测试的本地 HTTP 服务。
     */
    @AfterAll
    static void closeServer() {
        if (Objects.nonNull(server)) {
            server.stop(0);
        }
    }

    /**
     * 验证使用自动配置的真实客户端向本地 HTTP 服务发送语音请求。
     */
    @Test
    @DisplayName("使用自动配置的真实客户端向本地 HTTP 服务发送语音请求")
    void contextLoads() {
        UnifiedTtsAudioApi.SpeechResponse.AudioFile audio = model.call("hello world");
        assertEquals("/hello.wav", audio.audioUrl());
        assertEquals(128L, audio.fileSize());
    }
}
