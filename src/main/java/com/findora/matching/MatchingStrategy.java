package com.findora.matching;

import com.findora.domain.entity.ItemEntity;

/**
 * Strategy for scoring a lost/found pair. Implementations must return a score
 * between 0.0 and 1.0 plus a per-factor breakdown for explainability.
 */
public interface MatchingStrategy {

    MatchScore score(ItemEntity lost, ItemEntity found, MatchingContext context);
}
