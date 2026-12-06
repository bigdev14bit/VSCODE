import unittest

from datastructures import DynamicArrayList


class DynamicArrayListTest(unittest.TestCase):
    def test_appends_reads_and_replaces_indexed_values(self):
        values = DynamicArrayList()
        values.append(10)
        values.append(20)

        self.assertEqual(values.get(0), 10)
        self.assertEqual(values.set(1, 25), 20)
        self.assertEqual(values.values(), [10, 25])
        self.assertTrue(values.contains(25))
        self.assertIsNone(values.set(5, 0))

    def test_removes_indexed_values_and_handles_invalid_indexes(self):
        values = DynamicArrayList()
        for value in (1, 2, 3):
            values.append(value)

        self.assertEqual(values.remove_at(1), 2)
        self.assertIsNone(values.remove_at(-1))
        self.assertEqual(values.values(), [1, 3])
        self.assertEqual(values.size(), 2)

    def test_clears_values_and_returns_a_copy(self):
        values = DynamicArrayList()
        values.append(1)
        copied_values = values.values()
        copied_values.append(2)
        self.assertEqual(values.size(), 1)

        values.clear()
        self.assertTrue(values.is_empty())
        self.assertIsNone(values.get(0))

    def test_accepts_only_integer_values(self):
        values = DynamicArrayList()
        values.append(1)

        with self.assertRaises(TypeError):
            values.append("1")
        with self.assertRaises(TypeError):
            values.set(0, 1.5)
        with self.assertRaises(TypeError):
            values.contains(True)

        self.assertEqual(values.values(), [1])


if __name__ == "__main__":
    unittest.main()