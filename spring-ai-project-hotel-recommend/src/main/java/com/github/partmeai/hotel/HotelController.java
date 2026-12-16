package com.github.partmeai.hotel;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class HotelController {
    private final HotelCatalog catalog;
    private final ChatClient chat;

    public HotelController(HotelCatalog catalog, ChatClient.Builder builder) {
        this.catalog = catalog;
        this.chat = builder.build();
    }

    @GetMapping("/hotels")
    public Recommendation recommend(@RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1000") double budget,
            @RequestParam(defaultValue = "0") double minRating,
            @RequestParam(defaultValue = "3") int limit, @RequestParam(defaultValue = "false") boolean explain) {
        List<HotelCatalog.Hotel> results;
        try {
            results = catalog.find(keyword, budget, minRating, limit);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
        if (results.isEmpty() || !explain) {
            return new Recommendation(results, "");
        }
        String reason = chat.prompt().system("仅依据候选酒店，中文简述价格和设施取舍，不推测实时价格、库存。")
                .messages(new UserMessage(results.toString())).call().content();
        return new Recommendation(results, reason);
    }

    public record Recommendation(List<HotelCatalog.Hotel> hotels, String explanation) {}
}
