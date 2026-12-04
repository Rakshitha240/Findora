package com.findora.service.command;

import com.findora.domain.entity.ItemEntity;
import com.findora.domain.enums.ItemStatus;
import com.findora.repository.ItemRepository;
import com.findora.repository.UndoLogRepository;

public class ItemStatusChangeCommand implements UndoCommand {

    private final Long itemId;
    private final ItemStatus previousStatus;
    private final Long undoLogId;
    private final ItemRepository itemRepository;
    private final UndoLogRepository undoLogRepository;

    public ItemStatusChangeCommand(Long itemId,
                                   ItemStatus previousStatus,
                                   Long undoLogId,
                                   ItemRepository itemRepository,
                                   UndoLogRepository undoLogRepository) {
        this.itemId = itemId;
        this.previousStatus = previousStatus;
        this.undoLogId = undoLogId;
        this.itemRepository = itemRepository;
        this.undoLogRepository = undoLogRepository;
    }

    @Override
    public String description() {
        return "Item #" + itemId + " status change";
    }

    @Override
    public void undo() {
        ItemEntity item = itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalStateException("Item missing for undo: " + itemId));
        item.setStatus(previousStatus);
        itemRepository.save(item);

        undoLogRepository.findById(undoLogId).ifPresent(log -> {
            log.setUndone(true);
            undoLogRepository.save(log);
        });
    }
}
