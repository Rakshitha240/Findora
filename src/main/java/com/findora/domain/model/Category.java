package com.findora.domain.model;

import java.util.Objects;

/**
 * Minimal category entity required by {@code CategoryTree}.
 * Additional domain behaviour will be added with the rest of the model in Phase 4.
 */
public class Category {

    private final int id;
    private String name;
    private Integer parentId;

    public Category(int id, String name, Integer parentId) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.parentId = parentId;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "name must not be null");
    }

    /** Returns {@code null} for the root category. */
    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Category)) {
            return false;
        }
        Category category = (Category) other;
        return id == category.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name;
    }
}
