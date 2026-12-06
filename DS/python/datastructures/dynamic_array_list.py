from typing import List, Optional

from ._type_checks import require_integer


class DynamicArrayList:
    def __init__(self) -> None:
        self._elements: List[int] = []

    def append(self, value: int) -> None:
        require_integer(value)
        self._elements.append(value)

    def get(self, index: int) -> Optional[int]:
        if not self._valid_index(index):
            return None
        return self._elements[index]

    def set(self, index: int, value: int) -> Optional[int]:
        if not self._valid_index(index):
            return None
        require_integer(value)
        previous = self._elements[index]
        self._elements[index] = value
        return previous

    def remove_at(self, index: int) -> Optional[int]:
        if not self._valid_index(index):
            return None
        return self._elements.pop(index)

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

    def _valid_index(self, index: int) -> bool:
        return isinstance(index, int) and not isinstance(index, bool) and 0 <= index < len(self._elements)