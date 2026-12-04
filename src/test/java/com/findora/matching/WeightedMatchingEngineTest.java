package com.findora.matching;

import com.findora.domain.entity.ItemEntity;
import com.findora.domain.enums.ItemType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeightedMatchingEngineTest {

    private final WeightedMatchingEngine engine = new WeightedMatchingEngine();

    @Test
    void similarItemsScoreHigh() {
        ItemEntity lost = item(ItemType.LOST, 10L, "Black Samsung Galaxy phone",
                "Black samsung galaxy phone with a cracked screen", "Central Library", LocalDate.now());
        ItemEntity found = item(ItemType.FOUND, 10L, "Samsung Galaxy phone found",
                "Found a black samsung galaxy phone with cracked screen", "Central Library",
                LocalDate.now().minusDays(1));

        MatchScore score = engine.score(lost, found,
                new MatchingContext(10L, 10L, 2L, 2L));

        assertTrue(score.score() >= 0.7, "Expected a strong match, got " + score.score());
        assertEquals(1.0, score.factors().get("categoryMatch"));
        assertEquals(1.0, score.factors().get("locationMatch"));
    }

    @Test
    void unrelatedItemsScoreLow() {
        ItemEntity lost = item(ItemType.LOST, 10L, "Blue umbrella",
                "Large blue umbrella with wooden handle", "Sports Complex", LocalDate.now());
        ItemEntity found = item(ItemType.FOUND, 20L, "Calculus textbook",
                "Second edition calculus textbook", "Library", LocalDate.now().minusDays(60));

        MatchScore score = engine.score(lost, found,
                new MatchingContext(10L, 20L, 2L, 5L));

        assertTrue(score.score() < 0.2, "Expected a weak match, got " + score.score());
        assertEquals(0.0, score.factors().get("categoryMatch"));
        assertEquals(0.0, score.factors().get("locationMatch"));
    }

    @Test
    void jaccardSimilarityIsCaseInsensitive() {
        assertEquals(1.0, TextSimilarityUtil.jaccard("Black Wallet", "black wallet"));
        assertEquals(0.0, TextSimilarityUtil.jaccard(null, null));
        assertTrue(TextSimilarityUtil.jaccard("black wallet", "black leather wallet") > 0.5);
    }

    private static ItemEntity item(ItemType type, Long categoryId, String title,
                                   String description, String location, LocalDate date) {
        ItemEntity item = new ItemEntity();
        item.setItemType(type);
        item.setCategoryId(categoryId);
        item.setTitle(title);
        item.setDescription(description);
        item.setLocation(location);
        item.setDateReported(date);
        return item;
    }
}
