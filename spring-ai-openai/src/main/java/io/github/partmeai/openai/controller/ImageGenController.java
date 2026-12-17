package io.github.partmeai.openai.controller;

import org.springframework.ai.image.Image;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.Map;
import java.util.Objects;

/**
 * 接收提示词并调用图像生成模型。
 *
 * <p>从请求取得图像生成提示和模型选项，调用图像模型后向调用方返回生成结果。本类型声明的入口包括 {@code POST /imagegen}。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
@RestController
public class ImageGenController {

    /**
     * 执行图片生成的模型。
     */
    private final ImageModel imageModel;

    /**
     * 使用传入的参数初始化 {@code ImageGenController}。
     *
     * @param imageModel 执行图片生成的模型
     */
    public ImageGenController(ImageModel imageModel) {
        this.imageModel = imageModel;
    }

    /**
     * 根据输入提示生成图像。对应路径片段为 {@code /imagegen}。
     *
     * @param request 本次操作的输入请求
     * @return 本次操作得到的 {@code ResponseEntity<?>} 结果
     */
    @PostMapping("/imagegen")
    public ResponseEntity<?> imageGen(@RequestBody ImageGenRequest request) {
        if (!StringUtils.hasText(request.prompt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "prompt 不能为空");
        }
        ImageResponse response = imageModel.call(new ImagePrompt(request.prompt()));
        if (Objects.nonNull(response) && Objects.nonNull(response.getResult())
                && Objects.nonNull(response.getResult().getOutput())) {
            Image image = response.getResult().getOutput();
            if (StringUtils.hasText(image.getB64Json())) {
                return ResponseEntity.ok(Map.of("b64_json", image.getB64Json()));
            }
            if (StringUtils.hasText(image.getUrl()) && image.getUrl().startsWith("https://")) {
                return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(image.getUrl())).build();
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "模型没有返回可用图片");
    }
}
