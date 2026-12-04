package com.findora.datastructure;

import com.findora.exception.EmptyStructureException;

import java.util.Objects;

/**
 * Manually implemented LIFO stack.
 *
 * <p>Planned use: undo history for reversible admin operations.</p>
 */
public class Stack<T> {

    private Node<T> top;
    private int size;

    public void push(T item) {
        Node<T> node = new Node<>(Objects.requireNonNull(item, "item must not be null"));
        node.setNext(top);
        top = node;
        size++;
    }

    public T pop() {
        ensureNotEmpty("pop");
        T value = top.getData();
        top = top.getNext();
        size--;
        return value;
    }

    public T peek() {
        ensureNotEmpty("peek");
        return top.getData();
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void clear() {
        top = null;
        size = 0;
    }

    private void ensureNotEmpty(String operation) {
        if (isEmpty()) {
            throw new EmptyStructureException("Cannot " + operation + " from an empty stack.");
        }
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("Stack(top -> bottom): [");
        Node<T> current = top;
        while (current != null) {
            builder.append(current.getData());
            current = current.getNext();
            if (current != null) {
                builder.append(", ");
            }
        }
        return builder.append(']').toString();
    }
}
