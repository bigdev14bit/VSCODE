from typing import List, Optional

from ._type_checks import require_integer


class Queue:
    def __init__(self) -> None:
        self._elements: List[int] = []

    def enqueue(self, value: int) -> None:
        require_integer(value)
        self._elements.append(value)

    def dequeue(self) -> Optional[int]:
        if self.is_empty():
            return None
        return self._elements.pop(0)

    def front(self) -> Optional[int]:
        if self.is_empty():
            return None
        return self._elements[0]

    def rear(self) -> Optional[int]:
        if self.is_empty():
            return None
        return self._elements[-1]

    def is_empty(self) -> bool:
        return len(self._elements) == 0

    def size(self) -> int:
        return len(self._elements)

    def clear(self) -> None:
        self._elements.clear()

    def values(self) -> List[int]:
        return list(self._elements)