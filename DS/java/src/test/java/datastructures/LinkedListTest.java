package datastructures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LinkedListTest {
    @Test
    void appendsAndPrependsValuesInOrder() {
        LinkedList list = new LinkedList();
        list.append(2);
        list.prepend(1);
        list.append(3);

        assertArrayEquals(new Integer[]{1, 2, 3}, list.values());
        assertEquals(2, list.get(1));
        assertTrue(list.contains(3));
        assertEquals(3, list.size());
    }

    @Test
    void removesHeadMiddleAndTailAndHandlesInvalidIndexes() {
        LinkedList list = new LinkedList();
        list.append(1);
        list.append(2);
        list.append(3);

        assertEquals(1, list.removeAt(0));
        assertEquals(3, list.removeAt(1));
        assertEquals(2, list.removeAt(0));
        assertNull(list.removeAt(0));
        assertTrue(list.isEmpty());
        list.append(4);
        assertArrayEquals(new Integer[]{4}, list.values());
        assertFalse(list.contains(2));
    }

    @Test
    void clearsValuesAndReturnsACopy() {
        LinkedList list = new LinkedList();
        list.append(1);
        Integer[] values = list.values();
        values[0] = 2;
        assertEquals(1, list.size());
        assertEquals(1, list.get(0));

        list.clear();
        assertArrayEquals(new Integer[0], list.values());
        assertTrue(list.isEmpty());
        assertNull(list.get(-1));
    }
}