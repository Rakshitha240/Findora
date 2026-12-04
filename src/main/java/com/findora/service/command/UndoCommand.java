package com.findora.service.command;

/**
 * Command pattern contract for reversible administrative actions.
 */
public interface UndoCommand {

    String description();

    void undo();
}
