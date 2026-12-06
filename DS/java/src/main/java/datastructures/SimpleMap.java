package datastructures;

import java.util.Objects;

public class SimpleMap {
    private String[] keys = new String[10];
    private Integer[] values = new Integer[10];
    private int size;

    public Integer put(String key, Integer value) {
        int index = indexOfKey(key);
        if (index != -1) {
            Integer previous = values[index];
            values[index] = value;
            return previous;
        }
        ensureCapacity(size + 1);
        keys[size] = key;
        values[size] = value;
        size++;
        return null;
    }

    public Integer get(String key) {
        int index = indexOfKey(key);
        return index == -1 ? null : values[index];
    }

    public boolean containsKey(String key) {
        return indexOfKey(key) != -1;
    }

    public Integer remove(String key) {
        int index = indexOfKey(key);
        if (index == -1) {
            return null;
        }
        Integer removed = values[index];
        for (int i = index; i < size - 1; i++) {
            keys[i] = keys[i + 1];
            values[i] = values[i + 1];
        }
        size--;
        keys[size] = null;
        values[size] = null;
        return removed;
    }

    public String[] keys() {
        String[] result = new String[size];
        for (int i = 0; i < size; i++) {
            result[i] = keys[i];
        }
        return result;
    }

    public Integer[] values() {
        Integer[] result = new Integer[size];
        for (int i = 0; i < size; i++) {
            result[i] = values[i];
        }
        return result;
    }

    public Entry[] entries() {
        Entry[] result = new Entry[size];
        for (int i = 0; i < size; i++) {
            result[i] = new Entry(keys[i], values[i]);
        }
        return result;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            keys[i] = null;
            values[i] = null;
        }
        size = 0;
    }

    private int indexOfKey(String key) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(keys[i], key)) {
                return i;
            }
        }
        return -1;
    }

    private void ensureCapacity(int requiredCapacity) {
        if (requiredCapacity <= keys.length) {
            return;
        }
        String[] expandedKeys = new String[keys.length * 2];
        Integer[] expandedValues = new Integer[values.length * 2];
        for (int i = 0; i < size; i++) {
            expandedKeys[i] = keys[i];
            expandedValues[i] = values[i];
        }
        keys = expandedKeys;
        values = expandedValues;
    }

    public static class Entry {
        private final String key;
        private final Integer value;

        private Entry(String key, Integer value) {
            this.key = key;
            this.value = value;
        }

        public String getKey() {
            return key;
        }

        public Integer getValue() {
            return value;
        }
    }
}