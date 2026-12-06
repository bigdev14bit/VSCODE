const createQueue = require("./Queue");

test("starts empty and returns null for empty operations", () => {
    const queue = createQueue();

    expect(queue.isEmpty()).toBe(true);
    expect(queue.size()).toBe(0);
    expect(queue.front()).toBeNull();
    expect(queue.rear()).toBeNull();
    expect(queue.dequeue()).toBeNull();
});

test("enqueues values and dequeues them in first-in, first-out order", () => {
    const queue = createQueue();
    queue.enqueue(10);
    queue.enqueue(20);
    queue.enqueue(30);

    expect(queue.isEmpty()).toBe(false);
    expect(queue.size()).toBe(3);
    expect(queue.front()).toBe(10);
    expect(queue.rear()).toBe(30);
    expect(queue.dequeue()).toBe(10);
    expect(queue.dequeue()).toBe(20);
    expect(queue.dequeue()).toBe(30);
    expect(queue.size()).toBe(0);
});

test("clears all values", () => {
    const queue = createQueue();
    queue.enqueue(1);
    queue.enqueue(2);

    queue.clear();

    expect(queue.isEmpty()).toBe(true);
    expect(queue.size()).toBe(0);
    expect(queue.values()).toEqual([]);
});

test("accepts only integer values", () => {
    const queue = createQueue();

    expect(() => queue.enqueue("10")).toThrow(TypeError);
    expect(() => queue.enqueue(1.5)).toThrow(TypeError);
    expect(queue.values()).toEqual([]);
});

test("returns a copy of the stored values", () => {
    const queue = createQueue();
    queue.enqueue(1);
    queue.enqueue(2);
    const values = queue.values();
    values.pop();

    expect(queue.values()).toEqual([1, 2]);
});