const createSet = require("./SimpleSet");

test("stores unique values and reports whether an add was new", () => {
    const set = createSet();

    expect(set.add(1)).toBe(true);
    expect(set.add(1)).toBe(false);
    expect(set.add(2)).toBe(true);
    expect(set.values()).toEqual([1, 2]);
    expect(set.contains(2)).toBe(true);
    expect(set.size()).toBe(2);
});

test("removes values and clears the set", () => {
    const set = createSet();
    set.add(1);

    expect(set.remove(1)).toBe(true);
    expect(set.remove(1)).toBe(false);
    set.add(2);
    set.clear();
    expect(set.values()).toEqual([]);
    expect(set.isEmpty()).toBe(true);
});

test("accepts only integer values", () => {
    const set = createSet();

    expect(() => set.add("1")).toThrow(TypeError);
    expect(() => set.remove(1.5)).toThrow(TypeError);
    expect(() => set.contains("1")).toThrow(TypeError);
    expect(set.values()).toEqual([]);
});