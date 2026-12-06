const { assertInteger } = require("./TypeChecks");

function SimpleSet() {
    /** @type {Set<number>} */
    const elements = new Set();

    /** @param {number} value */
    function add(value) {
        assertInteger(value);
        const previousSize = elements.size;
        elements.add(value);
        return elements.size !== previousSize;
    }

    /** @param {number} value */
    function remove(value) {
        assertInteger(value);
        return elements.delete(value);
    }

    /** @param {number} value */
    function contains(value) {
        assertInteger(value);
        return elements.has(value);
    }

    function values() {
        return [...elements];
    }

    return {
        add,
        remove,
        contains,
        size: () => elements.size,
        isEmpty: () => elements.size === 0,
        clear: () => elements.clear(),
        values
    };
}

module.exports = SimpleSet;