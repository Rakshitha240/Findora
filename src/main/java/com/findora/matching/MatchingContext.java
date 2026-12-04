package com.findora.matching;

public record MatchingContext(
        Long lostCategoryId,
        Long foundCategoryId,
        Long lostParentCategoryId,
        Long foundParentCategoryId
) {
}
