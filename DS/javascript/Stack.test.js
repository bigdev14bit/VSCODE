const createStack = require("./Stack");

test("starts empty and returns null for empty operations", () => {
    const stack = createStack();

    expect(stack.isEmpty()).toBe(true);
    expect(stack.size()).toBe(0);
    expect(stack.peek()).toBeNull();
    expect(stack.pop()).toBeNull();
});

test("pushes values and pops them in last-in, first-out order", () => {
    const stack = createStack();
    stack.push(10);
    stack.push(20);
    stack.push(30);

    expect(stack.isEmpty()).toBe(false);
    expect(stack.size()).toBe(3);
    expect(stack.peek()).toBe(30);
    expect(stack.pop()).toBe(30);
    expect(stack.pop()).toBe(20);
    expect(stack.pop()).toBe(10);
    expect(stack.size()).toBe(0);
});

test("clears all values", () => {
    const stack = createStack();
    stack.push(1);
    stack.push(2);

    stack.clear();

    expect(stack.isEmpty()).toBe(true);
    expect(stack.size()).toBe(0);
    expect(stack.values()).toEqual([]);
});

test("accepts only integer values", () => {
    const stack = createStack();

    expect(() => stack.push("10")).toThrow(TypeError);
    expect(() => stack.push(1.5)).toThrow(TypeError);
    expect(stack.values()).toEqual([]);
});

test("returns a copy of the stored values", () => {
    const stack = createStack();
    stack.push(1);
    stack.push(2);
    const values = stack.values();
    values.pop();

    expect(stack.values()).toEqual([1, 2]);
});