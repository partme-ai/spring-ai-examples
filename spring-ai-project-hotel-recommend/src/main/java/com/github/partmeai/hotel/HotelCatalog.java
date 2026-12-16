package com.github.partmeai.hotel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;

@Component
public class HotelCatalog {
    private final List<Hotel> hotels;

    public HotelCatalog(JsonMapper mapper) throws IOException {
        try (InputStream input = new ClassPathResource("hotel.json").getInputStream()) {
            hotels = List.of(mapper.readValue(input, Hotel[].class));
        }
    }

    int size() {
        return hotels.size();
    }

    public List<Hotel> find(String keyword, double budget, double minRating, int limit) {
        if (!Double.isFinite(budget) || !Double.isFinite(minRating) || budget < 0
                || minRating < 0 || minRating > 5 || limit < 1 || limit > 10) {
            throw new IllegalArgumentException("预算须非负，评分应在 0 到 5，推荐数量应在 1 到 10");
        }
        String term = keyword.strip();
        return hotels.stream().filter(h -> h.price() <= budget && h.rating() >= minRating)
                .filter(h -> h.name().contains(term) || h.address().contains(term) || h.facilities().contains(term))
                .sorted(Comparator.comparingDouble(Hotel::rating).reversed()
                        .thenComparingDouble(Hotel::price).thenComparingInt(Hotel::id))
                .limit(limit).toList();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Hotel(@JsonProperty("hotel_id") int id, String name, String address,
                        String facilities, double price, double rating) {}
}
