package com.findora.controller;

import com.findora.dto.ClaimResponse;
import com.findora.dto.DashboardStats;
import com.findora.dto.DecisionRequest;
import com.findora.dto.ItemResponse;
import com.findora.dto.StatusRequest;
import com.findora.dto.UndoResult;
import com.findora.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/claims/pending")
    public List<ClaimResponse> pendingClaims() {
        return adminService.pendingClaims();
    }

    @PostMapping("/claims/{id}/decision")
    public ClaimResponse decide(@PathVariable("id") Long id,
                                @Valid @RequestBody DecisionRequest request,
                                Authentication authentication) {
        return adminService.decideClaim(id, request.approved(), request.note(), authentication.getName());
    }

    @GetMapping("/items")
    public List<ItemResponse> items() {
        return adminService.allItems();
    }

    @PatchMapping("/items/{id}/status")
    public ItemResponse updateStatus(@PathVariable("id") Long id,
                                     @Valid @RequestBody StatusRequest request,
                                     Authentication authentication) {
        return adminService.updateItemStatus(id, request.status(), authentication.getName());
    }

    @PostMapping("/undo")
    public UndoResult undo() {
        return adminService.undoLastAction();
    }

    @GetMapping("/undo/available")
    public int availableUndo() {
        return adminService.availableUndoCount();
    }

    @GetMapping("/dashboard")
    public DashboardStats dashboard() {
        return adminService.dashboard();
    }
}
