import unittest

from datastructures.queue import Queue


class QueueTest(unittest.TestCase):
    def test_starts_empty_and_returns_none_for_empty_operations(self):
        queue = Queue()

        self.assertTrue(queue.is_empty())
        self.assertEqual(queue.size(), 0)
        self.assertIsNone(queue.front())
        self.assertIsNone(queue.rear())
        self.assertIsNone(queue.dequeue())

    def test_enqueues_values_and_dequeues_them_in_first_in_first_out_order(self):
        queue = Queue()
        queue.enqueue(10)
        queue.enqueue(20)
        queue.enqueue(30)

        self.assertFalse(queue.is_empty())
        self.assertEqual(queue.size(), 3)
        self.assertEqual(queue.front(), 10)
        self.assertEqual(queue.rear(), 30)
        self.assertEqual(queue.dequeue(), 10)
        self.assertEqual(queue.dequeue(), 20)
        self.assertEqual(queue.dequeue(), 30)
        self.assertEqual(queue.size(), 0)

    def test_clear_removes_all_values(self):
        queue = Queue()
        queue.enqueue(1)
        queue.enqueue(2)

        queue.clear()

        self.assertTrue(queue.is_empty())
        self.assertEqual(queue.size(), 0)
        self.assertEqual(queue.values(), [])

    def test_values_returns_a_copy(self):
        queue = Queue()
        queue.enqueue(1)
        queue.enqueue(2)
        values = queue.values()
        values.pop()

        self.assertEqual(queue.values(), [1, 2])

    def test_accepts_only_integer_values(self):
        queue = Queue()

        for value in ("10", 1.5, True):
            with self.assertRaises(TypeError):
                queue.enqueue(value)

        self.assertEqual(queue.values(), [])


if __name__ == "__main__":
    unittest.main()