package datastructures;

import java.util.Objects;

public class LinkedList {
    private Node head;
    private Node tail;
    private int size;

    public void append(Integer value) {
        Node node = new Node(value);
        if (tail == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    public void prepend(Integer value) {
        Node node = new Node(value);
        node.next = head;
        head = node;
        if (tail == null) {
            tail = node;
        }
        size++;
    }

    public Integer get(int index) {
        Node node = nodeAt(index);
        return node == null ? null : node.value;
    }

    public Integer removeAt(int index) {
        if (!isValidIndex(index)) {
            return null;
        }
        if (index == 0) {
            Integer value = head.value;
            head = head.next;
            size--;
            if (size == 0) {
                tail = null;
            }
            return value;
        }

        Node previous = nodeAt(index - 1);
        Node removed = previous.next;
        previous.next = removed.next;
        if (removed == tail) {
            tail = previous;
        }
        size--;
        return removed.value;
    }

    public boolean contains(Integer value) {
        Node current = head;
        while (current != null) {
            if (Objects.equals(current.value, value)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    public Integer[] values() {
        Integer[] result = new Integer[size];
        Node current = head;
        int index = 0;
        while (current != null) {
            result[index] = current.value;
            current = current.next;
            index++;
        }
        return result;
    }

    private Node nodeAt(int index) {
        if (!isValidIndex(index)) {
            return null;
        }
        Node current = head;
        for (int position = 0; position < index; position++) {
            current = current.next;
        }
        return current;
    }

    private boolean isValidIndex(int index) {
        return index >= 0 && index < size;
    }

    private static class Node {
        private final Integer value;
        private Node next;

        private Node(Integer value) {
            this.value = value;
        }
    }
}