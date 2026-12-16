package com.findora.service;

import com.findora.datastructure.SinglyLinkedList;
import com.findora.domain.entity.ItemEntity;
import com.findora.domain.entity.UserEntity;
import com.findora.domain.enums.ItemStatus;
import com.findora.domain.enums.ItemType;
import com.findora.dto.ItemRequest;
import com.findora.dto.ItemResponse;
import com.findora.dto.Mappers;
import com.findora.exception.ApiException;
import com.findora.repository.ItemRepository;
import com.findora.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;

@Service
public class ItemService {

    private static final Pattern SAFE_IMAGE_PATH =
            Pattern.compile("/uploads/[a-f0-9-]{36}\\.(jpg|png|webp)");

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final CategoryService categoryService;

    public ItemService(ItemRepository itemRepository,
                       UserRepository userRepository,
                       CategoryService categoryService) {
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public ItemResponse report(String username, ItemRequest request) {
        UserEntity reporter = userRepository.findByUsername(username)
                .orElseThrow(() -> ApiException.unauthorized("Unknown user: " + username));
        categoryService.require(request.categoryId());

        ItemEntity item = new ItemEntity();
        item.setItemType(request.itemType());
        item.setTitle(request.title().trim());
        item.setDescription(request.description());
        item.setCategoryId(request.categoryId());
        item.setLocation(request.location().trim());
        item.setDateReported(request.dateReported() == null ? LocalDate.now() : request.dateReported());
        item.setImagePath(validateImagePath(request.imagePath()));
        item.setStatus(ItemStatus.ACTIVE);
        item.setReporterId(reporter.getId());
        itemRepository.save(item);

        return toResponse(item);
    }

    /**
     * Search and filter over the manual {@link SinglyLinkedList} working set.
     * SQLite/PostgreSQL remains the source of truth; the list is rebuilt per query.
     */
    public List<ItemResponse> search(String query,
                                     ItemType itemType,
                                     ItemStatus status,
                                     Long categoryId,
                                     String location) {
        SinglyLinkedList<ItemEntity> workingSet = new SinglyLinkedList<>();
        itemRepository.findAll().forEach(workingSet::add);

        Set<Long> allowedCategories = categoryId == null ? Set.of() : categoryService.descendantIds(categoryId);
        String needle = query == null ? null : query.trim().toLowerCase(Locale.ROOT);
        String locationNeedle = location == null ? null : location.trim().toLowerCase(Locale.ROOT);

        Predicate<ItemEntity> predicate = item -> {
            if (itemType != null && item.getItemType() != itemType) {
                return false;
            }
            if (status != null && item.getStatus() != status) {
                return false;
            }
            if (!allowedCategories.isEmpty() && !allowedCategories.contains(item.getCategoryId())) {
                return false;
            }
            if (locationNeedle != null && !locationNeedle.isEmpty()
                    && (item.getLocation() == null
                    || !item.getLocation().toLowerCase(Locale.ROOT).contains(locationNeedle))) {
                return false;
            }
            if (needle != null && !needle.isEmpty()) {
                String haystack = (item.getTitle() + " " + (item.getDescription() == null ? "" : item.getDescription()))
                        .toLowerCase(Locale.ROOT);
                return haystack.contains(needle);
            }
            return true;
        };

        List<ItemEntity> matches = workingSet.filter(predicate).toList();
        matches.sort(Comparator.comparing(ItemEntity::getCreatedAt,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return toResponses(matches);
    }

    public ItemResponse get(Long id) {
        return toResponse(requireItem(id));
    }

    public List<ItemResponse> byReporter(String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> ApiException.unauthorized("Unknown user: " + username));
        return toResponses(itemRepository.findByReporterIdOrderByCreatedAtDesc(user.getId()));
    }

    public ItemEntity requireActiveItem(Long id) {
        ItemEntity item = requireItem(id);
        if (item.getStatus() == ItemStatus.ARCHIVED) {
            throw ApiException.badRequest("Item is archived: " + id);
        }
        return item;
    }

    public ItemEntity requireItem(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Item not found: " + id));
    }

    public List<ItemResponse> toResponses(List<ItemEntity> items) {
        Map<Long, String> categoryNames = categoryService.names();
        Map<Long, String> reporterNames = new java.util.HashMap<>();
        userRepository.findAll().forEach(user -> reporterNames.put(user.getId(), user.getFullName()));
        return items.stream()
                .map(item -> Mappers.toItemResponse(item,
                        categoryNames.get(item.getCategoryId()),
                        reporterNames.get(item.getReporterId())))
                .toList();
    }

    private static String validateImagePath(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) {
            return null;
        }
        if (!SAFE_IMAGE_PATH.matcher(imagePath).matches()) {
            throw ApiException.badRequest("Upload a valid image before submitting the report");
        }
        return imagePath;
    }

    private ItemResponse toResponse(ItemEntity item) {
        Map<Long, String> categoryNames = categoryService.names();
        String reporterName = userRepository.findById(item.getReporterId())
                .map(UserEntity::getFullName)
                .orElse(null);
        return Mappers.toItemResponse(item, categoryNames.get(item.getCategoryId()), reporterName);
    }
}
