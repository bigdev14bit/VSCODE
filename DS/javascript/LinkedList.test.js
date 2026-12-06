const createLinkedList = require("./LinkedList");

test("appends and prepends values in order", () => {
    const list = createLinkedList();
    list.append(2);
    list.prepend(1);
    list.append(3);

    expect(list.values()).toEqual([1, 2, 3]);
    expect(list.get(1)).toBe(2);
    expect(list.contains(3)).toBe(true);
    expect(list.size()).toBe(3);
});

test("removes head, middle, and tail and handles invalid indexes", () => {
    const list = createLinkedList();
    [1, 2, 3].forEach((value) => list.append(value));

    expect(list.removeAt(0)).toBe(1);
    expect(list.removeAt(1)).toBe(3);
    expect(list.removeAt(0)).toBe(2);
    expect(list.removeAt(0)).toBeNull();
    expect(list.isEmpty()).toBe(true);
    list.append(4);
    expect(list.values()).toEqual([4]);
});

test("clears values and returns a copy", () => {
    const list = createLinkedList();
    list.append(1);
    const values = list.values();
    values.pop();
    expect(list.size()).toBe(1);

    list.clear();
    expect(list.values()).toEqual([]);
    expect(list.isEmpty()).toBe(true);
    expect(list.get(-1)).toBeNull();
});

test("accepts only integer values", () => {
    const list = createLinkedList();

    expect(() => list.append("1")).toThrow(TypeError);
    expect(() => list.prepend(1.5)).toThrow(TypeError);
    expect(list.values()).toEqual([]);
});