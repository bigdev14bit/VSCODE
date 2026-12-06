import unittest

from datastructures import SimpleSet


class SimpleSetTest(unittest.TestCase):
    def test_stores_unique_values_and_reports_whether_an_add_was_new(self):
        values = SimpleSet()

        self.assertTrue(values.add(1))
        self.assertFalse(values.add(1))
        self.assertTrue(values.add(2))
        self.assertEqual(set(values.values()), {1, 2})
        self.assertTrue(values.contains(2))
        self.assertEqual(values.size(), 2)

    def test_removes_values_and_clears_the_set(self):
        values = SimpleSet()
        values.add(1)

        self.assertTrue(values.remove(1))
        self.assertFalse(values.remove(1))
        values.add(2)
        values.clear()
        self.assertEqual(values.values(), [])
        self.assertTrue(values.is_empty())

    def test_accepts_only_integer_values(self):
        values = SimpleSet()
        values.add(1)

        with self.assertRaises(TypeError):
            values.add("1")
        with self.assertRaises(TypeError):
            values.remove(1.5)
        with self.assertRaises(TypeError):
            values.contains(True)

        self.assertEqual(values.values(), [1])


if __name__ == "__main__":
    unittest.main()