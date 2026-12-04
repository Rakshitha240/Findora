package com.findora.datastructure;

import java.util.Objects;

/** One link in a manually implemented chain. */
public final class Node<T> {

    private final T data;
    private Node<T> next;

    public Node(T data) {
        this.data = Objects.requireNonNull(data, "data must not be null");
    }

    public T getData() {
        return data;
    }

    public Node<T> getNext() {
        return next;
    }

    public void setNext(Node<T> next) {
        this.next = next;
    }

    @Override
    public String toString() {
        return String.valueOf(data);
    }
}
