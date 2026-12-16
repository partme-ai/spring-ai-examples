package com.github.partmeai.examples.media;

import org.springframework.ai.content.Media;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.util.StringUtils;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Iterator;
import java.util.Locale;

/** 解析 JPEG 或 PNG 数据，以图片内容判断格式，不信任请求提供的 MIME。 */
public final class ImageInput {
    private static final int MAX_BYTES = 8 * 1024 * 1024;

    private ImageInput() {
    }

    public static Media decode(String input) {
        if (!StringUtils.hasText(input) || input.length() > 4 * ((MAX_BYTES + 2) / 3) + 64) {
            throw new IllegalArgumentException("需要 8 MiB 以内的 Base64 图片");
        }
        String encoded = input.startsWith("data:") ? input.substring(input.indexOf(',') + 1) : input;
        byte[] bytes = Base64.getDecoder().decode(encoded);
        if (bytes.length > MAX_BYTES) {
            throw new IllegalArgumentException("图片过大");
        }
        try (MemoryCacheImageInputStream stream = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) {
                throw new IllegalArgumentException("无法识别图片");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(stream, true, true);
                MimeType type = switch (reader.getFormatName().toLowerCase(Locale.ROOT)) {
                    case "png" -> MimeTypeUtils.IMAGE_PNG;
                    case "jpeg" -> MimeTypeUtils.IMAGE_JPEG;
                    default -> throw new IllegalArgumentException("仅支持 JPEG、PNG");
                };
                if ((long) reader.getWidth(0) * reader.getHeight(0) > 16000000L) {
                    throw new IllegalArgumentException("图片像素超过上限");
                }
                return new Media(type, new ByteArrayResource(bytes));
            } finally {
                reader.dispose();
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException("图片头不完整", ex);
        }
    }
}
