package com.findora.matching;

import java.util.Map;

public record MatchScore(double score, Map<String, Double> factors) {
}
