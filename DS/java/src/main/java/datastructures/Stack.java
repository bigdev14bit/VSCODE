package datastructures;

public class Stack {
    private Integer[] elements = new Integer[10];
    private int size;

    public void push(Integer value) {
        ensureCapacity(size + 1);
        elements[size] = value;
        size++;
    }

    public Integer pop() {
        if (isEmpty()) {
            return null;
        }
        Integer value = elements[size - 1];
        elements[size - 1] = null;
        size--;
        return value;
    }

    public Integer peek() {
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
        for (int index = 0; index < size; index++) {
            elements[index] = null;
        }
        size = 0;
    }

    public Integer[] values() {
        Integer[] result = new Integer[size];
        for (int index = 0; index < size; index++) {
            result[index] = elements[index];
        }
        return result;
    }

    private void ensureCapacity(int requiredCapacity) {
        if (requiredCapacity <= elements.length) {
            return;
        }
        Integer[] expanded = new Integer[elements.length * 2];
        for (int index = 0; index < size; index++) {
            expanded[index] = elements[index];
        }
        elements = expanded;
    }
}