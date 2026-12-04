package com.findora.dto;

public record DashboardStats(
        long totalItems,
        long activeItems,
        long lostItems,
        long foundItems,
        long pendingClaims,
        long approvedClaims,
        long rejectedClaims,
        long returnedItems,
        long totalUsers
) {
}
