package com.findora.dto;

public record UndoResult(
        boolean undone,
        String description
) {
}
