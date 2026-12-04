package com.findora.dto;

import com.findora.domain.enums.ClaimStatus;

import java.time.LocalDateTime;

public record ClaimResponse(
        Long id,
        Long foundItemId,
        String foundItemTitle,
        Long lostItemId,
        Long claimantId,
        String claimantName,
        String message,
        ClaimStatus status,
        LocalDateTime createdAt,
        LocalDateTime decidedAt,
        String decisionNote
) {
}
