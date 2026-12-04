package com.findora.service;

import com.findora.domain.entity.ClaimEntity;
import com.findora.domain.entity.ItemEntity;
import com.findora.domain.entity.UndoLogEntity;
import com.findora.domain.entity.UserEntity;
import com.findora.domain.enums.ClaimStatus;
import com.findora.domain.enums.ItemStatus;
import com.findora.domain.enums.OperationType;
import com.findora.domain.enums.Role;
import com.findora.dto.ClaimResponse;
import com.findora.dto.DashboardStats;
import com.findora.dto.ItemResponse;
import com.findora.dto.UndoResult;
import com.findora.exception.ApiException;
import com.findora.repository.ClaimRepository;
import com.findora.repository.ItemRepository;
import com.findora.repository.UndoLogRepository;
import com.findora.repository.UserRepository;
import com.findora.service.command.ClaimDecisionCommand;
import com.findora.service.command.ItemStatusChangeCommand;
import com.findora.service.command.UndoCommand;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class AdminService {

    private final ClaimRepository claimRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final UndoLogRepository undoLogRepository;
    private final ClaimService claimService;
    private final ItemService itemService;
    private final UndoService undoService;
    private final TransactionTemplate transactionTemplate;

    public AdminService(ClaimRepository claimRepository,
                        ItemRepository itemRepository,
                        UserRepository userRepository,
                        UndoLogRepository undoLogRepository,
                        ClaimService claimService,
                        ItemService itemService,
                        UndoService undoService,
                        TransactionTemplate transactionTemplate) {
        this.claimRepository = claimRepository;
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.undoLogRepository = undoLogRepository;
        this.claimService = claimService;
        this.itemService = itemService;
        this.undoService = undoService;
        this.transactionTemplate = transactionTemplate;
    }

    public List<ClaimResponse> pendingClaims() {
        return claimService.pendingClaims();
    }

    public List<ItemResponse> allItems() {
        return itemService.toResponses(itemRepository.findAll());
    }

    public DashboardStats dashboard() {
        return new DashboardStats(
                itemRepository.count(),
                itemRepository.countByStatus(ItemStatus.ACTIVE),
                itemRepository.countByItemType(com.findora.domain.enums.ItemType.LOST),
                itemRepository.countByItemType(com.findora.domain.enums.ItemType.FOUND),
                claimRepository.countByStatus(ClaimStatus.PENDING),
                claimRepository.countByStatus(ClaimStatus.APPROVED),
                claimRepository.countByStatus(ClaimStatus.REJECTED),
                itemRepository.countByStatus(ItemStatus.RETURNED),
                userRepository.count());
    }

    public ClaimResponse decideClaim(Long claimId, boolean approved, String note, String adminUsername) {
        UserEntity admin = requireAdmin(adminUsername);

        DecisionResult result = Objects.requireNonNull(transactionTemplate.execute(status -> {
            ClaimEntity pending = claimRepository.findById(claimId)
                    .orElseThrow(() -> ApiException.notFound("Claim not found: " + claimId));
            if (pending.getStatus() != ClaimStatus.PENDING) {
                throw ApiException.conflict("Claim has already been decided");
            }
            ItemEntity item = itemRepository.findById(pending.getFoundItemId())
                    .orElseThrow(() -> ApiException.notFound("Item not found: " + pending.getFoundItemId()));
            if (approved && claimRepository.existsByFoundItemIdAndStatus(
                    pending.getFoundItemId(), ClaimStatus.APPROVED)) {
                throw ApiException.conflict("This item was already returned to another claimant");
            }

            ClaimStatus previousClaimStatus = pending.getStatus();
            ItemStatus previousItemStatus = item.getStatus();
            ClaimStatus nextClaimStatus = approved ? ClaimStatus.APPROVED : ClaimStatus.REJECTED;
            ItemStatus nextItemStatus = approved ? ItemStatus.RETURNED : ItemStatus.ACTIVE;

            pending.setStatus(nextClaimStatus);
            pending.setDecidedAt(LocalDateTime.now());
            pending.setDecidedBy(admin.getId());
            pending.setDecisionNote(note);
            claimRepository.save(pending);

            item.setStatus(nextItemStatus);
            itemRepository.save(item);

            UndoLogEntity log = new UndoLogEntity();
            log.setOperationType(approved ? OperationType.CLAIM_APPROVE : OperationType.CLAIM_REJECT);
            log.setEntityType("CLAIM");
            log.setEntityId(claimId);
            log.setBeforeState("status=" + previousClaimStatus + ";itemStatus=" + previousItemStatus);
            log.setAfterState("status=" + nextClaimStatus + ";itemStatus=" + nextItemStatus);
            log.setPerformedBy(admin.getId());
            log.setUndone(false);
            undoLogRepository.save(log);

            UndoCommand command = new ClaimDecisionCommand(
                    claimId, previousClaimStatus, item.getId(), previousItemStatus,
                    log.getId(), claimRepository, itemRepository, undoLogRepository);
            return new DecisionResult(pending, command);
        }));

        undoService.push(result.command());
        return claimService.toResponse(result.claim());
    }

    public ItemResponse updateItemStatus(Long itemId, ItemStatus status, String adminUsername) {
        UserEntity admin = requireAdmin(adminUsername);

        UndoCommand command = Objects.requireNonNull(transactionTemplate.execute(transactionStatus -> {
            ItemEntity item = itemRepository.findById(itemId)
                    .orElseThrow(() -> ApiException.notFound("Item not found: " + itemId));
            ItemStatus previousStatus = item.getStatus();
            if (previousStatus == status) {
                throw ApiException.badRequest("Item already has status " + status);
            }
            item.setStatus(status);
            itemRepository.save(item);

            UndoLogEntity log = new UndoLogEntity();
            log.setOperationType(status == ItemStatus.ARCHIVED
                    ? OperationType.ITEM_ARCHIVE : OperationType.ITEM_STATUS_CHANGE);
            log.setEntityType("ITEM");
            log.setEntityId(itemId);
            log.setBeforeState("status=" + previousStatus);
            log.setAfterState("status=" + status);
            log.setPerformedBy(admin.getId());
            log.setUndone(false);
            undoLogRepository.save(log);

            return new ItemStatusChangeCommand(
                    itemId, previousStatus, log.getId(), itemRepository, undoLogRepository);
        }));

        undoService.push(command);
        return itemService.get(itemId);
    }

    public UndoResult undoLastAction() {
        return undoService.undoLast();
    }

    public int availableUndoCount() {
        return undoService.available();
    }

    private UserEntity requireAdmin(String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> ApiException.unauthorized("Unknown user: " + username));
        if (user.getRole() != Role.ADMIN) {
            throw ApiException.forbidden("Administrator role required");
        }
        return user;
    }

    private record DecisionResult(ClaimEntity claim, UndoCommand command) {
    }
}
