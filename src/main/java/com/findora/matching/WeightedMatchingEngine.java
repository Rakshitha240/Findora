package com.findora.matching;

import com.findora.domain.entity.ItemEntity;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Default weighted scoring engine.
 *
 * <pre>
 * score = 0.30 * nameSimilarity
 *       + 0.20 * categoryMatch
 *       + 0.15 * locationMatch
 *       + 0.15 * dateProximity
 *       + 0.20 * keywordOverlap
 * </pre>
 */
@Component
public class WeightedMatchingEngine implements MatchingStrategy {

    private static final double NAME_WEIGHT = 0.30;
    private static final double CATEGORY_WEIGHT = 0.20;
    private static final double LOCATION_WEIGHT = 0.15;
    private static final double DATE_WEIGHT = 0.15;
    private static final double KEYWORD_WEIGHT = 0.20;
    private static final int PROXIMITY_WINDOW_DAYS = 14;

    @Override
    public MatchScore score(ItemEntity lost, ItemEntity found, MatchingContext context) {
        double nameSimilarity = TextSimilarityUtil.jaccard(lost.getTitle(), found.getTitle());
        double categoryMatch = categoryMatch(context);
        double locationMatch = locationMatch(lost.getLocation(), found.getLocation());
        double dateProximity = dateProximity(lost, found);
        double keywordOverlap = TextSimilarityUtil.jaccard(lost.getDescription(), found.getDescription());

        double total = NAME_WEIGHT * nameSimilarity
                + CATEGORY_WEIGHT * categoryMatch
                + LOCATION_WEIGHT * locationMatch
                + DATE_WEIGHT * dateProximity
                + KEYWORD_WEIGHT * keywordOverlap;

        Map<String, Double> factors = new LinkedHashMap<>();
        factors.put("nameSimilarity", round(nameSimilarity));
        factors.put("categoryMatch", round(categoryMatch));
        factors.put("locationMatch", round(locationMatch));
        factors.put("dateProximity", round(dateProximity));
        factors.put("keywordOverlap", round(keywordOverlap));

        return new MatchScore(round(Math.min(1.0, total)), factors);
    }

    private static double categoryMatch(MatchingContext context) {
        if (context.lostCategoryId() != null && context.lostCategoryId().equals(context.foundCategoryId())) {
            return 1.0;
        }
        if (context.lostParentCategoryId() != null
                && context.lostParentCategoryId().equals(context.foundParentCategoryId())) {
            return 0.6;
        }
        return 0.0;
    }

    private static double locationMatch(String lostLocation, String foundLocation) {
        if (lostLocation == null || foundLocation == null) {
            return 0.0;
        }
        String left = lostLocation.trim().toLowerCase();
        String right = foundLocation.trim().toLowerCase();
        if (left.equals(right)) {
            return 1.0;
        }
        if (left.contains(right) || right.contains(left)) {
            return 0.6;
        }
        return 0.0;
    }

    private static double dateProximity(ItemEntity lost, ItemEntity found) {
        if (lost.getDateReported() == null || found.getDateReported() == null) {
            return 0.0;
        }
        long days = Math.abs(ChronoUnit.DAYS.between(lost.getDateReported(), found.getDateReported()));
        return Math.max(0.0, 1.0 - (double) days / PROXIMITY_WINDOW_DAYS);
    }

    private static double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
