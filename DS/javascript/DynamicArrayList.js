const { assertInteger } = require("./TypeChecks");

function DynamicArrayList() {
    /** @type {number[]} */
    let elements = [];

    /** @param {number} value */
    function append(value) {
        assertInteger(value);
        elements.push(value);
    }

    function get(index) {
        return Number.isInteger(index) && index >= 0 && index < elements.length
            ? elements[index]
            : null;
    }

    /** @param {number} value */
    function set(index, value) {
        if (!Number.isInteger(index) || index < 0 || index >= elements.length) {
            return null;
        }
        assertInteger(value);
        const previous = elements[index];
        elements[index] = value;
        return previous;
    }

    function removeAt(index) {
        if (!Number.isInteger(index) || index < 0 || index >= elements.length) {
            return null;
        }
        return elements.splice(index, 1)[0];
    }

    function clear() {
        elements = [];
    }

    function values() {
        return [...elements];
    }

    function contains(value) {
        assertInteger(value);
        return elements.includes(value);
    }

    return {
        append,
        get,
        set,
        removeAt,
        contains,
        size: () => elements.length,
        isEmpty: () => elements.length === 0,
        clear,
        values
    };
}

module.exports = DynamicArrayList;