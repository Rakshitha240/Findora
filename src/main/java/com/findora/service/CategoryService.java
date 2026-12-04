package com.findora.service;

import com.findora.datastructure.CategoryTree;
import com.findora.domain.entity.CategoryEntity;
import com.findora.dto.CategoryNode;
import com.findora.dto.CategoryResponse;
import com.findora.exception.ApiException;
import com.findora.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryResponse> listFlat() {
        return categoryRepository.findAllByOrderByIdAsc().stream()
                .map(category -> new CategoryResponse(
                        category.getId(), category.getName(),
                        category.getParentId(), category.getDescription()))
                .toList();
    }

    public List<CategoryNode> tree() {
        List<CategoryEntity> all = categoryRepository.findAllByOrderByIdAsc();
        Map<Long, List<CategoryEntity>> byParent = new HashMap<>();
        for (CategoryEntity category : all) {
            byParent.computeIfAbsent(category.getParentId(), key -> new ArrayList<>()).add(category);
        }
        return buildNodes(byParent.get(null), byParent);
    }

    /**
     * Expands a category to itself plus all descendants using the manual
     * {@link CategoryTree}, so filtering by "Electronics" also matches "Mobile".
     */
    public Set<Long> descendantIds(Long categoryId) {
        if (categoryId == null) {
            return Set.of();
        }
        List<CategoryEntity> all = categoryRepository.findAllByOrderByIdAsc();
        if (all.isEmpty()) {
            return Set.of();
        }
        List<com.findora.domain.model.Category> flat = all.stream()
                .map(category -> new com.findora.domain.model.Category(
                        Math.toIntExact(category.getId()),
                        category.getName(),
                        category.getParentId() == null ? null : Math.toIntExact(category.getParentId())))
                .toList();
        CategoryTree tree = CategoryTree.fromCategories(flat);
        return tree.descendantIdsOf(Math.toIntExact(categoryId)).stream()
                .map(Integer::longValue)
                .collect(LinkedHashSet::new, LinkedHashSet::add, LinkedHashSet::addAll);
    }

    public Map<Long, String> names() {
        Map<Long, String> names = new HashMap<>();
        for (CategoryEntity category : categoryRepository.findAllByOrderByIdAsc()) {
            names.put(category.getId(), category.getName());
        }
        return names;
    }

    public Map<Long, Long> parentIds() {
        Map<Long, Long> parents = new HashMap<>();
        for (CategoryEntity category : categoryRepository.findAllByOrderByIdAsc()) {
            parents.put(category.getId(), category.getParentId());
        }
        return parents;
    }

    public CategoryEntity require(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> ApiException.badRequest("Unknown category: " + categoryId));
    }

    private static List<CategoryNode> buildNodes(List<CategoryEntity> nodes,
                                                 Map<Long, List<CategoryEntity>> byParent) {
        if (nodes == null) {
            return List.of();
        }
        return nodes.stream()
                .map(node -> new CategoryNode(node.getId(), node.getName(),
                        buildNodes(byParent.get(node.getId()), byParent)))
                .toList();
    }
}
