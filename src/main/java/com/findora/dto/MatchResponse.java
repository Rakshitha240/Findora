package com.findora.dto;

import java.time.LocalDate;
import java.util.Map;

public record MatchResponse(
        Long lostItemId,
        Long foundItemId,
        String title,
        String description,
        String categoryName,
        String location,
        LocalDate dateReported,
        String lostImagePath,
        String foundImagePath,
        double score,
        Map<String, Double> factors
) {
}
