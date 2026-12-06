package datastructures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueueTest {
    @Test
    void startsEmptyAndReturnsNullForEmptyOperations() {
        Queue queue = new Queue();

        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
        assertNull(queue.front());
        assertNull(queue.rear());
        assertNull(queue.dequeue());
    }

    @Test
    void enqueuesValuesAndDequeuesThemInFirstInFirstOutOrder() {
        Queue queue = new Queue();
        queue.enqueue(10);
        queue.enqueue(20);
        queue.enqueue(30);

        assertFalse(queue.isEmpty());
        assertEquals(3, queue.size());
        assertEquals(10, queue.front());
        assertEquals(30, queue.rear());
        assertEquals(10, queue.dequeue());
        assertEquals(20, queue.dequeue());
        assertEquals(30, queue.dequeue());
        assertEquals(0, queue.size());
    }

    @Test
    void clearsAllValues() {
        Queue queue = new Queue();
        queue.enqueue(1);
        queue.enqueue(2);

        queue.clear();

        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
        assertArrayEquals(new Integer[0], queue.values());
    }

    @Test
    void returnsACopyOfStoredValues() {
        Queue queue = new Queue();
        queue.enqueue(1);
        queue.enqueue(2);
        Integer[] values = queue.values();
        values[1] = 3;

        assertArrayEquals(new Integer[]{1, 2}, queue.values());
    }

    @Test
    void growsWhenMoreThanTenValuesAreAdded() {
        Queue queue = new Queue();
        for (int i = 0; i < 11; i++) {
            queue.enqueue(i);
        }

        assertEquals(11, queue.size());
        assertEquals(0, queue.dequeue());
        assertEquals(10, queue.rear());
    }
}