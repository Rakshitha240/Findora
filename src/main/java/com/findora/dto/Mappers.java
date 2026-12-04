package com.findora.dto;

import com.findora.domain.entity.ClaimEntity;
import com.findora.domain.entity.ItemEntity;
import com.findora.domain.entity.UserEntity;

public final class Mappers {

    private Mappers() {
    }

    public static UserResponse toUserResponse(UserEntity user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getFullName(),
                user.getEmail(), user.getPhone(), user.getStudentId(), user.getRole());
    }

    public static ItemResponse toItemResponse(ItemEntity item, String categoryName, String reporterName) {
        return new ItemResponse(item.getId(), item.getItemType(), item.getTitle(), item.getDescription(),
                item.getCategoryId(), categoryName, item.getLocation(), item.getDateReported(),
                item.getImagePath(), item.getStatus(), item.getReporterId(), reporterName, item.getCreatedAt());
    }

    public static ClaimResponse toClaimResponse(ClaimEntity claim, String foundItemTitle, String claimantName) {
        return new ClaimResponse(claim.getId(), claim.getFoundItemId(), foundItemTitle,
                claim.getLostItemId(), claim.getClaimantId(), claimantName, claim.getMessage(),
                claim.getStatus(), claim.getCreatedAt(), claim.getDecidedAt(), claim.getDecisionNote());
    }
}
