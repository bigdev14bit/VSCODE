package datastructures;

public class Queue {
    private Integer[] elements = new Integer[10];
    private int size;

    public void enqueue(Integer value) {
        ensureCapacity(size + 1);
        elements[size] = value;
        size++;
    }

    public Integer dequeue() {
        if (isEmpty()) {
            return null;
        }
        Integer value = elements[0];
        for (int i = 1; i < size; i++) {
            elements[i - 1] = elements[i];
        }
        size--;
        elements[size] = null;
        return value;
    }

    public Integer front() {
        if (isEmpty()) {
            return null;
        }
        return elements[0];
    }

    public Integer rear() {
        if (isEmpty()) {
            return null;
        }
        return elements[size - 1];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        size = 0;
    }

    public Integer[] values() {
        Integer[] result = new Integer[size];
        for (int i = 0; i < size; i++) {
            result[i] = elements[i];
        }
        return result;
    }

    private void ensureCapacity(int requiredCapacity) {
        if (requiredCapacity <= elements.length) {
            return;
        }
        Integer[] expanded = new Integer[elements.length * 2];
        for (int i = 0; i < size; i++) {
            expanded[i] = elements[i];
        }
        elements = expanded;
    }
}