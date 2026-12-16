package com.github.partmeai.openai.controller;

import org.springframework.ai.image.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.Map;
import java.util.Objects;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
public class ImageGenController {

    private final ImageModel imageModel;

    public ImageGenController(ImageModel imageModel) {
        this.imageModel = imageModel;
    }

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
