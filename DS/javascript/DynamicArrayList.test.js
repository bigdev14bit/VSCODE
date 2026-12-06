const createList = require("./DynamicArrayList");

test("appends, reads, and replaces indexed values", () => {
    const list = createList();
    list.append(10);
    list.append(20);

    expect(list.get(0)).toBe(10);
    expect(list.set(1, 25)).toBe(20);
    expect(list.values()).toEqual([10, 25]);
    expect(list.contains(25)).toBe(true);
    expect(list.set(5, 0)).toBeNull();
});

test("removes indexed values and handles invalid indexes", () => {
    const list = createList();
    [1, 2, 3].forEach((value) => list.append(value));

    expect(list.removeAt(1)).toBe(2);
    expect(list.removeAt(-1)).toBeNull();
    expect(list.values()).toEqual([1, 3]);
    expect(list.size()).toBe(2);
});

test("clears values and returns a copy", () => {
    const list = createList();
    list.append(1);
    const values = list.values();
    values.push(2);
    expect(list.size()).toBe(1);

    list.clear();
    expect(list.isEmpty()).toBe(true);
    expect(list.get(0)).toBeNull();
});

test("accepts only integer values", () => {
    const list = createList();
    list.append(1);

    expect(() => list.append("1")).toThrow(TypeError);
    expect(() => list.set(0, 1.5)).toThrow(TypeError);
    expect(list.values()).toEqual([1]);
});