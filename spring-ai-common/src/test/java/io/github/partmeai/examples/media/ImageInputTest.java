package io.github.partmeai.examples.media;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.util.MimeTypeUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证图像数据 URI 及不受支持的输入。
 *
 * <p>覆盖的场景包括 识别 PNG 数据 URI，非法及非图片内容必须报错。
 *
 * @author loong10k
 * @since 2026-12-16
 */
class ImageInputTest {
    /**
     * 验证识别 PNG 数据 URI，非法及非图片内容必须报错。
     */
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
