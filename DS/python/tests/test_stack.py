import unittest

from datastructures.stack import Stack


class StackTest(unittest.TestCase):
    def test_starts_empty_and_returns_none_for_empty_operations(self):
        stack = Stack()

        self.assertTrue(stack.is_empty())
        self.assertEqual(stack.size(), 0)
        self.assertIsNone(stack.peek())
        self.assertIsNone(stack.pop())

    def test_pushes_values_and_pops_them_in_last_in_first_out_order(self):
        stack = Stack()
        stack.push(10)
        stack.push(20)
        stack.push(30)

        self.assertFalse(stack.is_empty())
        self.assertEqual(stack.size(), 3)
        self.assertEqual(stack.peek(), 30)
        self.assertEqual(stack.pop(), 30)
        self.assertEqual(stack.pop(), 20)
        self.assertEqual(stack.pop(), 10)
        self.assertEqual(stack.size(), 0)

    def test_clear_removes_all_values(self):
        stack = Stack()
        stack.push(1)
        stack.push(2)

        stack.clear()

        self.assertTrue(stack.is_empty())
        self.assertEqual(stack.size(), 0)
        self.assertEqual(stack.values(), [])

    def test_values_returns_a_copy(self):
        stack = Stack()
        stack.push(1)
        stack.push(2)
        values = stack.values()
        values.pop()

        self.assertEqual(stack.values(), [1, 2])

    def test_accepts_only_integer_values(self):
        stack = Stack()

        for value in ("10", 1.5, True):
            with self.assertRaises(TypeError):
                stack.push(value)

        self.assertEqual(stack.values(), [])


if __name__ == "__main__":
    unittest.main()