from typing import List, Optional

from ._type_checks import require_integer


class _Node:
    def __init__(self, value: int) -> None:
        self.value: int = value
        self.next: Optional["_Node"] = None


class LinkedList:
    def __init__(self) -> None:
        self._head: Optional[_Node] = None
        self._tail: Optional[_Node] = None
        self._size: int = 0

    def append(self, value: int) -> None:
        require_integer(value)
        node = _Node(value)
        if self._tail is None:
            self._head = node
        else:
            self._tail.next = node
        self._tail = node
        self._size += 1

    def prepend(self, value: int) -> None:
        require_integer(value)
        node = _Node(value)
        node.next = self._head
        self._head = node
        if self._tail is None:
            self._tail = node
        self._size += 1

    def get(self, index: int) -> Optional[int]:
        if not self._valid_index(index):
            return None
        current = self._head
        for _ in range(index):
            current = current.next
        return current.value

    def remove_at(self, index: int) -> Optional[int]:
        if not self._valid_index(index):
            return None
        if index == 0:
            removed = self._head
            self._head = removed.next
            self._size -= 1
            if self._size == 0:
                self._tail = None
            return removed.value

        previous = self._head
        for _ in range(index - 1):
            previous = previous.next
        removed = previous.next
        previous.next = removed.next
        if removed is self._tail:
            self._tail = previous
        self._size -= 1
        return removed.value

    def contains(self, value: int) -> bool:
        require_integer(value)
        current = self._head
        while current is not None:
            if current.value == value:
                return True
            current = current.next
        return False

    def size(self) -> int:
        return self._size

    def is_empty(self) -> bool:
        return self._size == 0

    def clear(self) -> None:
        self._head = None
        self._tail = None
        self._size = 0

    def values(self) -> List[int]:
        result: List[int] = []
        current = self._head
        while current is not None:
            result.append(current.value)
            current = current.next
        return result

    def _valid_index(self, index: int) -> bool:
        return isinstance(index, int) and not isinstance(index, bool) and 0 <= index < self._size