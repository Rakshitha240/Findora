package com.findora.exception;

/** Thrown when an operation requires an element but the structure is empty. */
public final class EmptyStructureException extends RuntimeException {

    public EmptyStructureException(String message) {
        super(message);
    }
}
