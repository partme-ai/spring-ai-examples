package com.github.partmeai.examples.media;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.util.MimeTypeUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImageInputTest {
    @Test
    @DisplayName("识别 PNG 数据 URI，非法及非图片内容必须报错")
    void validateImage() {
        String png = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jR/oAAAAASUVORK5CYII=";
        assertEquals(MimeTypeUtils.IMAGE_PNG, ImageInput.decode("data:image/png;base64," + png).getMimeType());
        assertThrows(IllegalArgumentException.class, () -> ImageInput.decode("not-base64!"));
        assertThrows(IllegalArgumentException.class, () -> ImageInput.decode("dGV4dA=="));
        assertThrows(IllegalArgumentException.class, () -> ImageInput.decode(""));
    }
}
