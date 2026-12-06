package datastructures;

import java.util.Objects;

public class SimpleSet {
    private Integer[] elements = new Integer[10];
    private int size;

    public boolean add(Integer value) {
        if (contains(value)) {
            return false;
        }
        ensureCapacity(size + 1);
        elements[size] = value;
        size++;
        return true;
    }

    public boolean remove(Integer value) {
        int index = indexOf(value);
        if (index == -1) {
            return false;
        }
        for (int i = index; i < size - 1; i++) {
            elements[i] = elements[i + 1];
        }
        size--;
        elements[size] = null;
        return true;
    }

    public boolean contains(Integer value) {
        return indexOf(value) != -1;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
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

    private int indexOf(Integer value) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(elements[i], value)) {
                return i;
            }
        }
        return -1;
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