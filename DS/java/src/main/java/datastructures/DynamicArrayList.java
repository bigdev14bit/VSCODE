package datastructures;

import java.util.Objects;

public class DynamicArrayList {
    private Integer[] elements = new Integer[10];
    private int size;

    public void append(Integer value) {
        ensureCapacity(size + 1);
        elements[size] = value;
        size++;
    }

    public Integer get(int index) {
        return isValidIndex(index) ? elements[index] : null;
    }

    public Integer set(int index, Integer value) {
        if (!isValidIndex(index)) {
            return null;
        }
        Integer previous = elements[index];
        elements[index] = value;
        return previous;
    }

    public Integer removeAt(int index) {
        if (!isValidIndex(index)) {
            return null;
        }
        Integer removed = elements[index];
        for (int i = index; i < size - 1; i++) {
            elements[i] = elements[i + 1];
        }
        size--;
        elements[size] = null;
        return removed;
    }

    public boolean contains(Integer value) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(elements[i], value)) {
                return true;
            }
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

    private boolean isValidIndex(int index) {
        return index >= 0 && index < size;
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