package com.findora.service.command;

import com.findora.domain.entity.ClaimEntity;
import com.findora.domain.entity.ItemEntity;
import com.findora.domain.entity.UndoLogEntity;
import com.findora.domain.enums.ClaimStatus;
import com.findora.domain.enums.ItemStatus;
import com.findora.repository.ClaimRepository;
import com.findora.repository.ItemRepository;
import com.findora.repository.UndoLogRepository;

public class ClaimDecisionCommand implements UndoCommand {

    private final Long claimId;
    private final ClaimStatus previousClaimStatus;
    private final Long itemId;
    private final ItemStatus previousItemStatus;
    private final Long undoLogId;
    private final ClaimRepository claimRepository;
    private final ItemRepository itemRepository;
    private final UndoLogRepository undoLogRepository;

    public ClaimDecisionCommand(Long claimId,
                                ClaimStatus previousClaimStatus,
                                Long itemId,
                                ItemStatus previousItemStatus,
                                Long undoLogId,
                                ClaimRepository claimRepository,
                                ItemRepository itemRepository,
                                UndoLogRepository undoLogRepository) {
        this.claimId = claimId;
        this.previousClaimStatus = previousClaimStatus;
        this.itemId = itemId;
        this.previousItemStatus = previousItemStatus;
        this.undoLogId = undoLogId;
        this.claimRepository = claimRepository;
        this.itemRepository = itemRepository;
        this.undoLogRepository = undoLogRepository;
    }

    @Override
    public String description() {
        return "Claim #" + claimId + " decision";
    }

    @Override
    public void undo() {
        ClaimEntity claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new IllegalStateException("Claim missing for undo: " + claimId));
        claim.setStatus(previousClaimStatus);
        claim.setDecidedAt(null);
        claim.setDecidedBy(null);
        claim.setDecisionNote(null);
        claimRepository.save(claim);

        ItemEntity item = itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalStateException("Item missing for undo: " + itemId));
        item.setStatus(previousItemStatus);
        itemRepository.save(item);

        markLogUndone();
    }

    private void markLogUndone() {
        undoLogRepository.findById(undoLogId).ifPresent(log -> {
            log.setUndone(true);
            undoLogRepository.save(log);
        });
    }
}
