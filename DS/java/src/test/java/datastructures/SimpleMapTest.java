package datastructures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimpleMapTest {
    @Test
    void storesValuesByKeyAndReplacesExistingKeys() {
        SimpleMap map = new SimpleMap();

        assertNull(map.put("name", 1));
        assertEquals(1, map.put("name", 2));
        map.put("age", 36);
        assertEquals(2, map.get("name"));
        assertTrue(map.containsKey("age"));
        assertEquals(2, map.size());
    }

    @Test
    void returnsCopiesOfKeysValuesAndEntries() {
        SimpleMap map = new SimpleMap();
        map.put("a", 1);
        map.put("b", 2);

        String[] keys = map.keys();
        Integer[] values = map.values();
        SimpleMap.Entry[] entries = map.entries();
        assertArrayEquals(new String[]{"a", "b"}, keys);
        assertArrayEquals(new Integer[]{1, 2}, values);
        assertEquals("a", entries[0].getKey());
        assertEquals(1, entries[0].getValue());
        assertEquals("b", entries[1].getKey());
        assertEquals(2, entries[1].getValue());
    }

    @Test
    void removesValuesAndClearsTheMap() {
        SimpleMap map = new SimpleMap();
        map.put("a", 1);
        map.put("b", 2);

        assertNull(map.remove("missing"));
        assertEquals(1, map.remove("a"));
        assertNull(map.get("a"));
        assertEquals(2, map.get("b"));
        map.clear();
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey("b"));
    }

    @Test
    void growsWhenMoreThanTenEntriesAreAdded() {
        SimpleMap map = new SimpleMap();
        for (int i = 0; i < 11; i++) {
            map.put("key" + i, i * 10);
        }

        assertEquals(11, map.size());
        assertEquals(100, map.get("key10"));
        assertTrue(map.containsKey("key10"));
    }
}