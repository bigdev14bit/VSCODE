from typing import Dict, List, Optional, Tuple

from ._type_checks import require_integer, require_string


class SimpleMap:
    def __init__(self) -> None:
        self._elements: Dict[str, int] = {}

    def put(self, key: str, value: int) -> Optional[int]:
        require_string(key)
        require_integer(value)
        previous = self._elements.get(key)
        self._elements[key] = value
        return previous

    def get(self, key: str) -> Optional[int]:
        require_string(key)
        return self._elements.get(key)

    def contains_key(self, key: str) -> bool:
        require_string(key)
        return key in self._elements

    def remove(self, key: str) -> Optional[int]:
        require_string(key)
        return self._elements.pop(key, None)

    def keys(self) -> List[str]:
        return list(self._elements.keys())

    def values(self) -> List[int]:
        return list(self._elements.values())

    def entries(self) -> List[Tuple[str, int]]:
        return list(self._elements.items())

    def size(self) -> int:
        return len(self._elements)

    def is_empty(self) -> bool:
        return len(self._elements) == 0

    def clear(self) -> None:
        self._elements.clear()