package com.findora.datastructure;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Manually implemented singly linked list.
 *
 * <p>Planned use: in-memory working set of item records for browsing,
 * searching and filtering.</p>
 */
public class SinglyLinkedList<T> implements Iterable<T> {

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void add(T item) {
        Node<T> node = new Node<>(Objects.requireNonNull(item, "item must not be null"));
        if (isEmpty()) {
            head = node;
        } else {
            tail.setNext(node);
        }
        tail = node;
        size++;
    }

    public void addFirst(T item) {
        Node<T> node = new Node<>(Objects.requireNonNull(item, "item must not be null"));
        node.setNext(head);
        head = node;
        if (isEmpty()) {
            tail = node;
        }
        size++;
    }

    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        }
        Node<T> current = head;
        for (int position = 0; position < index; position++) {
            current = current.getNext();
        }
        return current.getData();
    }

    /** Removes the first element equal to {@code item}. */
    public boolean remove(T item) {
        return remove(value -> Objects.equals(value, item));
    }

    /** Removes the first element matching {@code predicate}. */
    public boolean remove(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "predicate must not be null");
        Node<T> previous = null;
        Node<T> current = head;
        while (current != null) {
            if (predicate.test(current.getData())) {
                if (previous == null) {
                    head = current.getNext();
                } else {
                    previous.setNext(current.getNext());
                }
                if (current == tail) {
                    tail = previous;
                }
                size--;
                return true;
            }
            previous = current;
            current = current.getNext();
        }
        return false;
    }

    /** Returns the first matching element, or {@code null} when none matches. */
    public T find(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "predicate must not be null");
        Node<T> current = head;
        while (current != null) {
            if (predicate.test(current.getData())) {
                return current.getData();
            }
            current = current.getNext();
        }
        return null;
    }

    /** Returns a new list containing all matching elements. */
    public SinglyLinkedList<T> filter(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "predicate must not be null");
        SinglyLinkedList<T> result = new SinglyLinkedList<>();
        Node<T> current = head;
        while (current != null) {
            if (predicate.test(current.getData())) {
                result.add(current.getData());
            }
            current = current.getNext();
        }
        return result;
    }

    @Override
    public void forEach(Consumer<? super T> action) {
        Objects.requireNonNull(action, "action must not be null");
        Node<T> current = head;
        while (current != null) {
            action.accept(current.getData());
            current = current.getNext();
        }
    }

    public boolean contains(T item) {
        return find(value -> Objects.equals(value, item)) != null;
    }

    public Object[] toArray() {
        Object[] values = new Object[size];
        Node<T> current = head;
        int index = 0;
        while (current != null) {
            values[index++] = current.getData();
            current = current.getNext();
        }
        return values;
    }

    public List<T> toList() {
        List<T> values = new ArrayList<>(size);
        for (T value : this) {
            values.add(value);
        }
        return values;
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

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Node<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                if (current == null) {
                    throw new NoSuchElementException();
                }
                T value = current.getData();
                current = current.getNext();
                return value;
            }
        };
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("[");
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
