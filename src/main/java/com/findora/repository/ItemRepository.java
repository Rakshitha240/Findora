package com.findora.repository;

import com.findora.domain.entity.ItemEntity;
import com.findora.domain.enums.ItemStatus;
import com.findora.domain.enums.ItemType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ItemRepository extends JpaRepository<ItemEntity, Long> {

    List<ItemEntity> findByStatusOrderByCreatedAtDesc(ItemStatus status);

    List<ItemEntity> findByItemTypeAndStatus(ItemType itemType, ItemStatus status);

    List<ItemEntity> findByReporterIdOrderByCreatedAtDesc(Long reporterId);

    List<ItemEntity> findByCategoryIdIn(Collection<Long> categoryIds);

    long countByStatus(ItemStatus status);

    long countByItemType(ItemType itemType);
}
