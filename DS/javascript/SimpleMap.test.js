const createMap = require("./SimpleMap");

test("stores values by key and replaces existing keys", () => {
    const map = createMap();

    expect(map.put("name", 1)).toBeNull();
    expect(map.put("name", 2)).toBe(1);
    map.put("age", 36);
    expect(map.get("name")).toBe(2);
    expect(map.containsKey("age")).toBe(true);
    expect(map.size()).toBe(2);
});

test("returns copies of keys, values, and entries", () => {
    const map = createMap();
    map.put("a", 1);
    map.put("b", 2);

    expect(map.keys()).toEqual(["a", "b"]);
    expect(map.values()).toEqual([1, 2]);
    expect(map.entries()).toEqual([["a", 1], ["b", 2]]);
});

test("removes values and clears the map", () => {
    const map = createMap();
    map.put("a", 1);

    expect(map.remove("missing")).toBeNull();
    expect(map.remove("a")).toBe(1);
    expect(map.get("a")).toBeNull();
    map.put("b", 2);
    map.clear();
    expect(map.isEmpty()).toBe(true);
});

test("requires string keys and integer values", () => {
    const map = createMap();

    expect(() => map.put(1, 1)).toThrow(TypeError);
    expect(() => map.put("age", "36")).toThrow(TypeError);
    expect(() => map.get(1)).toThrow(TypeError);
    expect(map.size()).toBe(0);
});