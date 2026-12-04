package com.findora.repository;

import com.findora.domain.entity.ClaimEntity;
import com.findora.domain.enums.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimRepository extends JpaRepository<ClaimEntity, Long> {

    List<ClaimEntity> findByStatusOrderByCreatedAtAscIdAsc(ClaimStatus status);

    List<ClaimEntity> findByClaimantIdOrderByCreatedAtDesc(Long claimantId);

    long countByStatus(ClaimStatus status);

    boolean existsByFoundItemIdAndStatus(Long foundItemId, ClaimStatus status);

    boolean existsByFoundItemIdAndClaimantIdAndStatus(Long foundItemId, Long claimantId, ClaimStatus status);

    List<ClaimEntity> findByFoundItemIdAndStatus(Long foundItemId, ClaimStatus status);
}
