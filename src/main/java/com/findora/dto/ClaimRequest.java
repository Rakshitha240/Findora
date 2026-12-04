package com.findora.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClaimRequest(
        @NotNull Long foundItemId,
        Long lostItemId,
        @Size(max = 1000) String message
) {
}
