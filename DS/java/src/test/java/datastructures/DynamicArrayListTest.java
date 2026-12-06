package datastructures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DynamicArrayListTest {
    @Test
    void appendsReadsAndReplacesIndexedValues() {
        DynamicArrayList list = new DynamicArrayList();
        list.append(10);
        list.append(20);

        assertEquals(10, list.get(0));
        assertEquals(20, list.set(1, 25));
        assertArrayEquals(new Integer[]{10, 25}, list.values());
        assertTrue(list.contains(25));
        assertNull(list.set(5, 0));
    }

    @Test
    void removesIndexedValuesAndHandlesInvalidIndexes() {
        DynamicArrayList list = new DynamicArrayList();
        list.append(1);
        list.append(2);
        list.append(3);

        assertEquals(2, list.removeAt(1));
        assertNull(list.removeAt(-1));
        assertArrayEquals(new Integer[]{1, 3}, list.values());
        assertEquals(2, list.size());
    }

    @Test
    void clearsValuesAndReturnsACopy() {
        DynamicArrayList list = new DynamicArrayList();
        list.append(1);
        Integer[] values = list.values();
        values[0] = 2;
        assertEquals(1, list.size());
        assertEquals(1, list.get(0));

        list.clear();
        assertTrue(list.isEmpty());
        assertNull(list.get(0));
    }

    @Test
    void growsWhenMoreThanTenValuesAreAdded() {
        DynamicArrayList list = new DynamicArrayList();
        for (int i = 0; i < 11; i++) {
            list.append(i);
        }

        assertEquals(11, list.size());
        assertEquals(10, list.get(10));
    }
}