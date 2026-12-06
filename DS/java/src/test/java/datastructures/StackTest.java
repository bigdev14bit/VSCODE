package datastructures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StackTest {
    @Test
    void startsEmptyAndReturnsNullForEmptyOperations() {
        Stack stack = new Stack();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
        assertNull(stack.peek());
        assertNull(stack.pop());
    }

    @Test
    void pushesValuesAndPopsThemInLastInFirstOutOrder() {
        Stack stack = new Stack();
        stack.push(10);
        stack.push(20);
        stack.push(30);

        assertFalse(stack.isEmpty());
        assertEquals(3, stack.size());
        assertEquals(30, stack.peek());
        assertEquals(30, stack.pop());
        assertEquals(20, stack.pop());
        assertEquals(10, stack.pop());
        assertEquals(0, stack.size());
    }

    @Test
    void clearsAllValues() {
        Stack stack = new Stack();
        stack.push(1);
        stack.push(2);

        stack.clear();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
        assertArrayEquals(new Integer[0], stack.values());
    }

    @Test
    void returnsACopyOfStoredValues() {
        Stack stack = new Stack();
        stack.push(1);
        stack.push(2);
        Integer[] values = stack.values();
        values[1] = 3;

        assertArrayEquals(new Integer[]{1, 2}, stack.values());
    }

    @Test
    void growsWhenMoreThanTenValuesAreAdded() {
        Stack stack = new Stack();
        for (int i = 0; i < 11; i++) {
            stack.push(i);
        }

        assertEquals(11, stack.size());
        assertEquals(10, stack.peek());
        assertEquals(10, stack.pop());
        assertEquals(9, stack.peek());
    }
}
