package com.findora.service;

import com.findora.datastructure.Stack;
import com.findora.dto.UndoResult;
import com.findora.exception.ApiException;
import com.findora.service.command.UndoCommand;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class UndoService {

    /** LIFO history of reversible admin operations (manual data structure). */
    private final Stack<UndoCommand> history = new Stack<>();

    private final TransactionTemplate transactionTemplate;

    public UndoService(TransactionTemplate transactionTemplate) {
        this.transactionTemplate = transactionTemplate;
    }

    public void push(UndoCommand command) {
        synchronized (history) {
            history.push(command);
        }
    }

    public int available() {
        synchronized (history) {
            return history.size();
        }
    }

    public UndoResult undoLast() {
        UndoCommand command;
        synchronized (history) {
            if (history.isEmpty()) {
                throw ApiException.badRequest("There is no administrative action to undo");
            }
            command = history.pop();
        }

        try {
            transactionTemplate.executeWithoutResult(status -> command.undo());
        } catch (RuntimeException exception) {
            synchronized (history) {
                history.push(command);
            }
            throw exception;
        }
        return new UndoResult(true, command.description());
    }
}
