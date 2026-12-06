def require_integer(value: int) -> None:
    if type(value) is not int:
        raise TypeError("Value must be an integer")


def require_string(value: str) -> None:
    if not isinstance(value, str):
        raise TypeError("Key must be a string")