import unittest

from datastructures import LinkedList


class LinkedListTest(unittest.TestCase):
    def test_appends_and_prepends_values_in_order(self):
        linked_list = LinkedList()
        linked_list.append(2)
        linked_list.prepend(1)
        linked_list.append(3)

        self.assertEqual(linked_list.values(), [1, 2, 3])
        self.assertEqual(linked_list.get(1), 2)
        self.assertTrue(linked_list.contains(3))
        self.assertEqual(linked_list.size(), 3)

    def test_removes_head_middle_and_tail_and_handles_invalid_indexes(self):
        linked_list = LinkedList()
        for value in (1, 2, 3):
            linked_list.append(value)

        self.assertEqual(linked_list.remove_at(0), 1)
        self.assertEqual(linked_list.remove_at(1), 3)
        self.assertEqual(linked_list.remove_at(0), 2)
        self.assertIsNone(linked_list.remove_at(0))
        self.assertTrue(linked_list.is_empty())
        linked_list.append(4)
        self.assertEqual(linked_list.values(), [4])

    def test_clears_values_and_returns_a_copy(self):
        linked_list = LinkedList()
        linked_list.append(1)
        values = linked_list.values()
        values.pop()
        self.assertEqual(linked_list.size(), 1)

        linked_list.clear()
        self.assertEqual(linked_list.values(), [])
        self.assertTrue(linked_list.is_empty())
        self.assertIsNone(linked_list.get(-1))

    def test_accepts_only_integer_values(self):
        linked_list = LinkedList()

        with self.assertRaises(TypeError):
            linked_list.append("1")
        with self.assertRaises(TypeError):
            linked_list.prepend(True)
        with self.assertRaises(TypeError):
            linked_list.contains(1.5)

        self.assertEqual(linked_list.values(), [])


if __name__ == "__main__":
    unittest.main()