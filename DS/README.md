# Data Structures

Small, tested implementations of six data structures in JavaScript, Python, and Java:

- `Stack` — last in, first out
- `Queue` — first in, first out
- `LinkedList` — nodes connected in sequence
- `DynamicArrayList` — an indexed, resizable list
- `SimpleSet` — a collection of unique values
- `SimpleMap` — key/value storage

Each language has its own source and test folders:

- `javascript/` — CommonJS modules and Jest tests
- `python/datastructures/` and `python/tests/` — Python modules and `unittest` tests
- `java/src/main/java/` and `java/src/test/java/` — Maven module and JUnit 5 tests

The Python list, set, and map examples use the built-in `list`, `set`, and `dict` as their storage. The linked list is implemented with nodes in all three languages.

The Java examples use fixed types without generics: `Integer` values for `Stack`, `Queue`, `LinkedList`, `DynamicArrayList`, and `SimpleSet`; `SimpleMap` uses `String` keys and `Integer` values. Collection methods return arrays with those matching types, and map entries are returned as typed `SimpleMap.Entry` objects.

The JavaScript examples use integer-valued `number`s for stored values and `string` keys with integer-valued `number` values in `SimpleMap`. Runtime checks reject values of other types; JavaScript has one `number` type rather than a separate `Integer` type.

The Python examples use `int` values for `Stack`, `Queue`, `LinkedList`, `DynamicArrayList`, and `SimpleSet`; `SimpleMap` uses `str` keys and `int` values. Type annotations document these types, and runtime checks reject invalid keys and values (including `bool`, which is a subclass of `int` in Python).

## Run the tests

From the project root:

```sh
npm test
(cd python && python3 -m unittest discover -s tests -v)
(cd java && mvn test)
```

Empty stack/queue removals and peeks, invalid list indices, and missing map keys return `null` (or `None` in Python). Collection `values` methods return copies rather than exposing internal storage.