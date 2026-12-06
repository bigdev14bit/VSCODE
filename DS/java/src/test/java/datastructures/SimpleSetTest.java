package datastructures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimpleSetTest {
    @Test
    void storesUniqueValuesAndReportsWhetherAnAddWasNew() {
        SimpleSet set = new SimpleSet();

        assertTrue(set.add(1));
        assertFalse(set.add(1));
        assertTrue(set.add(2));
        assertArrayEquals(new Integer[]{1, 2}, set.values());
        assertTrue(set.contains(2));
        assertEquals(2, set.size());
    }

    @Test
    void removesValuesAndClearsTheSet() {
        SimpleSet set = new SimpleSet();
        set.add(1);
        set.add(2);
        set.add(3);

        assertTrue(set.remove(2));
        assertFalse(set.remove(2));
        assertArrayEquals(new Integer[]{1, 3}, set.values());
        set.clear();
        assertArrayEquals(new Integer[0], set.values());
        assertTrue(set.isEmpty());
    }

    @Test
    void growsWhenMoreThanTenValuesAreAdded() {
        SimpleSet set = new SimpleSet();
        for (int i = 0; i < 11; i++) {
            assertTrue(set.add(i));
        }

        assertEquals(11, set.size());
        assertTrue(set.contains(10));
    }
}