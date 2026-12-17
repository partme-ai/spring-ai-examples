package io.github.partmeai.ollama.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 接收音频并调用语音转录模型。
 *
 * <p>把上传音频转换为转录模型请求，向调用方提供识别后的文本或当前接口约定的响应结构。
 *
 * @author loong10k
 * @since 2026-12-16
 */
@RestController
public class TranscriptionController {
    /**
     * 语音命令使用的可执行文件路径。
     */
    private final String executable;
    /**
     * 服务使用的模型名称或模型配置。
     */
    private final String model;

    /**
     * 使用传入的参数初始化 {@code TranscriptionController}。
     *
     * @param executable 语音命令使用的可执行文件路径
     * @param model      服务使用的模型名称或模型配置
     */
    public TranscriptionController(@Value("${WHISPER_CLI:whisper-cli}") String executable,
                                   @Value("${WHISPER_MODEL:}") String model) {
        this.executable = executable;
        this.model = model;
    }

    /**
     * 将输入音频提交给模型并返回转录结果。对应路径片段为 {@code /v1/audio/transcriptions}。
     *
     * @param file 本次请求或处理的文件
     * @return 本次操作得到的 {@code Map<String, String>} 结果
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    @PostMapping(value = "/v1/audio/transcriptions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> transcribe(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE);
        }
        try (java.io.InputStream data = file.getInputStream()) {
            byte[] header = data.readNBytes(12);
            if (header.length != 12 || !new String(header, 0, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("RIFF")
                    || !new String(header, 8, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("WAVE")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请上传 WAV 音频");
            }
        }
        if (!StringUtils.hasText(model) || !Files.isRegularFile(Path.of(model))) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "请配置 WHISPER_MODEL");
        }
        Path dir = Files.createTempDirectory("whisper-");
        Path wav = dir.resolve("audio.wav");
        Path out = dir.resolve("text.txt");
        try {
            file.transferTo(wav);
            Process process;
            try {
                process = new ProcessBuilder(executable, "-m", model, "-f", wav.toString(), "-nt", "-np")
                        .redirectOutput(out.toFile()).redirectError(ProcessBuilder.Redirect.DISCARD).start();
            } catch (IOException ex) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "请检查 WHISPER_CLI", ex);
            }
            try {
                if (!process.waitFor(90, TimeUnit.SECONDS)) {
                    throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "转录超时");
                }
                String text = Files.readString(out).strip();
                if (process.exitValue() != 0 || !StringUtils.hasText(text)) {
                    throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "无法转录，请检查模型及音频");
                }
                return Map.of("text", text);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "转录中断", ex);
            } finally {
                if (process.isAlive()) {
                    process.destroyForcibly();
                }
            }
        } finally {
            Files.deleteIfExists(wav);
            Files.deleteIfExists(out);
            Files.deleteIfExists(dir);
        }
    }
}
