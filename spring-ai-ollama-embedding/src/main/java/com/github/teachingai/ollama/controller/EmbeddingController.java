package com.github.partmeai.ollama.controller;

import com.github.partmeai.ollama.service.IEmbeddingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
public class EmbeddingController {

    private final IEmbeddingService embeddingService;

    @Autowired
    public EmbeddingController(IEmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @GetMapping("/v1/embedding")
    public Map<String, Object> embedding(
            @RequestParam(value = "text", required = false) String text,
            @RequestParam(value = "message", required = false) String message) {
        String input = StringUtils.hasText(text) ? text : message;
        if (!StringUtils.hasText(input)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请提供 text 或 message");
        }
        return embeddingService.embedding(input);
    }

    @PostMapping("/v1/embedding")
    public List<Map<String, Object>> embedding(@RequestParam(value = "file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择非空 PDF");
        }
        return embeddingService.embedding(file);
    }

}
