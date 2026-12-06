import unittest

from datastructures import SimpleMap


class SimpleMapTest(unittest.TestCase):
    def test_stores_values_by_key_and_replaces_existing_keys(self):
        values = SimpleMap()

        self.assertIsNone(values.put("name", 1))
        self.assertEqual(values.put("name", 2), 1)
        values.put("age", 36)
        self.assertEqual(values.get("name"), 2)
        self.assertTrue(values.contains_key("age"))
        self.assertEqual(values.size(), 2)

    def test_returns_copies_of_keys_values_and_entries(self):
        values = SimpleMap()
        values.put("a", 1)
        values.put("b", 2)

        self.assertEqual(values.keys(), ["a", "b"])
        self.assertEqual(values.values(), [1, 2])
        self.assertEqual(values.entries(), [("a", 1), ("b", 2)])

    def test_removes_values_and_clears_the_map(self):
        values = SimpleMap()
        values.put("a", 1)

        self.assertIsNone(values.remove("missing"))
        self.assertEqual(values.remove("a"), 1)
        self.assertIsNone(values.get("a"))
        values.put("b", 2)
        values.clear()
        self.assertTrue(values.is_empty())

    def test_requires_string_keys_and_integer_values(self):
        values = SimpleMap()

        with self.assertRaises(TypeError):
            values.put(1, 1)
        with self.assertRaises(TypeError):
            values.put("age", "36")
        with self.assertRaises(TypeError):
            values.put("age", True)
        with self.assertRaises(TypeError):
            values.get(1)

        self.assertEqual(values.size(), 0)


if __name__ == "__main__":
    unittest.main()