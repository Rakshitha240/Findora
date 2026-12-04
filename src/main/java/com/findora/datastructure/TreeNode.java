package com.findora.datastructure;

import java.util.Objects;

/** A node with a value and manually managed children. */
public final class TreeNode<T> {

    private final T value;
    private final SinglyLinkedList<TreeNode<T>> children = new SinglyLinkedList<>();

    public TreeNode(T value) {
        this.value = Objects.requireNonNull(value, "value must not be null");
    }

    public T getValue() {
        return value;
    }

    public SinglyLinkedList<TreeNode<T>> getChildren() {
        return children;
    }

    /** Adds a child, rejecting self-references and cycles in either direction. */
    public void addChild(TreeNode<T> child) {
        TreeNode<T> node = Objects.requireNonNull(child, "child must not be null");
        if (node == this || contains(node) || node.contains(this)) {
            throw new IllegalArgumentException("A tree node cannot be its own ancestor or descendant.");
        }
        children.add(node);
    }

    public boolean isLeaf() {
        return children.isEmpty();
    }

    /** Returns true if {@code node} is this node or appears anywhere below it. */
    public boolean contains(TreeNode<T> node) {
        Objects.requireNonNull(node, "node must not be null");
        if (this == node) {
            return true;
        }
        for (TreeNode<T> child : children) {
            if (child.contains(node)) {
                return true;
            }
        }
        return false;
    }

    public int countNodes() {
        int count = 1;
        for (TreeNode<T> child : children) {
            count += child.countNodes();
        }
        return count;
    }

    public void appendIndented(StringBuilder builder, String indent) {
        builder.append(indent).append(value).append(System.lineSeparator());
        for (TreeNode<T> child : children) {
            child.appendIndented(builder, indent + "  ");
        }
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        appendIndented(builder, "");
        return builder.toString();
    }
}
