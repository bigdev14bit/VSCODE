const { assertInteger } = require("./TypeChecks");

function Queue() {
    /** @type {number[]} */
    let elements = [];

    /** @param {number} value */
    function enqueue(value) {
        assertInteger(value);
        elements.push(value);
    }

    function dequeue() {
        return elements.length === 0 ? null : elements.shift();
    }

    function front() {
        return elements.length === 0 ? null : elements[0];
    }

    function rear() {
        return elements.length === 0 ? null : elements[elements.length - 1];
    }

    function isEmpty() {
        return elements.length === 0;
    }

    function size() {
        return elements.length;
    }

    function clear() {
        elements = [];
    }

    function values() {
        return [...elements];
    }

    return {
        enqueue,
        dequeue,
        front,
        rear,
        size,
        clear,
        values,
        isEmpty
    };
}

module.exports = Queue;
