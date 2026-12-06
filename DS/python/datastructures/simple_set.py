from typing import List, Set

from ._type_checks import require_integer


class SimpleSet:
    def __init__(self) -> None:
        self._elements: Set[int] = set()

    def add(self, value: int) -> bool:
        require_integer(value)
        previous_size = len(self._elements)
        self._elements.add(value)
        return len(self._elements) != previous_size

    def remove(self, value: int) -> bool:
        require_integer(value)
        if value not in self._elements:
            return False
        self._elements.remove(value)
        return True

    def contains(self, value: int) -> bool:
        require_integer(value)
        return value in self._elements

    def size(self) -> int:
        return len(self._elements)

    def is_empty(self) -> bool:
        return len(self._elements) == 0

    def clear(self) -> None:
        self._elements.clear()

    def values(self) -> List[int]:
        return list(self._elements)