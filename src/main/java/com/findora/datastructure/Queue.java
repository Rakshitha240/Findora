package com.findora.datastructure;

import com.findora.exception.EmptyStructureException;

import java.util.Objects;

/**
 * Manually implemented FIFO queue.
 *
 * <p>Planned use: pending claim requests processed in submission order.</p>
 */
public class Queue<T> {

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void enqueue(T item) {
        Node<T> node = new Node<>(Objects.requireNonNull(item, "item must not be null"));
        if (isEmpty()) {
            head = node;
        } else {
            tail.setNext(node);
        }
        tail = node;
        size++;
    }

    public T dequeue() {
        ensureNotEmpty("dequeue");
        T value = head.getData();
        head = head.getNext();
        size--;
        if (isEmpty()) {
            tail = null;
        }
        return value;
    }

    public T peek() {
        ensureNotEmpty("peek");
        return head.getData();
    }

    /** Returns true if an equal element is currently waiting in the queue. */
    public boolean contains(T item) {
        Node<T> current = head;
        while (current != null) {
            if (Objects.equals(current.getData(), item)) {
                return true;
            }
            current = current.getNext();
        }
        return false;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    private void ensureNotEmpty(String operation) {
        if (isEmpty()) {
            throw new EmptyStructureException("Cannot " + operation + " from an empty queue.");
        }
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("Queue(front -> rear): [");
        Node<T> current = head;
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
