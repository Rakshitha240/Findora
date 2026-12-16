package com.findora.service;

import com.findora.domain.entity.ItemEntity;
import com.findora.domain.enums.ItemStatus;
import com.findora.domain.enums.ItemType;
import com.findora.dto.MatchResponse;
import com.findora.matching.MatchScore;
import com.findora.matching.MatchingContext;
import com.findora.matching.MatchingStrategy;
import com.findora.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class MatchingService {

    private final ItemService itemService;
    private final ItemRepository itemRepository;
    private final CategoryService categoryService;
    private final MatchingStrategy matchingStrategy;
    private final double threshold;
    private final int topN;

    public MatchingService(ItemService itemService,
                           ItemRepository itemRepository,
                           CategoryService categoryService,
                           MatchingStrategy matchingStrategy,
                           @Value("${findora.matching.threshold}") double threshold,
                           @Value("${findora.matching.top-n}") int topN) {
        this.itemService = itemService;
        this.itemRepository = itemRepository;
        this.categoryService = categoryService;
        this.matchingStrategy = matchingStrategy;
        this.threshold = threshold;
        this.topN = topN;
    }

    public List<MatchResponse> matchesFor(Long itemId) {
        ItemEntity source = itemService.requireItem(itemId);
        ItemType targetType = source.getItemType() == ItemType.LOST ? ItemType.FOUND : ItemType.LOST;
        List<ItemEntity> candidates = itemRepository.findByItemTypeAndStatus(targetType, ItemStatus.ACTIVE);

        Map<Long, String> categoryNames = categoryService.names();
        Map<Long, Long> categoryParents = categoryService.parentIds();

        List<MatchResponse> results = new ArrayList<>();
        for (ItemEntity candidate : candidates) {
            MatchingContext context = new MatchingContext(
                    source.getCategoryId(),
                    candidate.getCategoryId(),
                    categoryParents.get(source.getCategoryId()),
                    categoryParents.get(candidate.getCategoryId()));
            MatchScore score = matchingStrategy.score(source, candidate, context);
            if (score.score() < threshold) {
                continue;
            }
            boolean sourceIsLost = source.getItemType() == ItemType.LOST;
            Long lostId = sourceIsLost ? source.getId() : candidate.getId();
            Long foundId = sourceIsLost ? candidate.getId() : source.getId();
            String lostImagePath = sourceIsLost ? source.getImagePath() : candidate.getImagePath();
            String foundImagePath = sourceIsLost ? candidate.getImagePath() : source.getImagePath();
            results.add(new MatchResponse(lostId, foundId, candidate.getTitle(), candidate.getDescription(),
                    categoryNames.get(candidate.getCategoryId()), candidate.getLocation(),
                    candidate.getDateReported(), lostImagePath, foundImagePath, score.score(), score.factors()));
        }

        results.sort(Comparator.comparingDouble(MatchResponse::score).reversed());
        return results.stream().limit(topN).toList();
    }
}
