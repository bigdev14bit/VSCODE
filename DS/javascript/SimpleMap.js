const { assertInteger, assertString } = require("./TypeChecks");

function SimpleMap() {
    /** @type {Map<string, number>} */
    const elements = new Map();

    /**
     * @param {string} key
     * @param {number} value
     */
    function put(key, value) {
        assertString(key);
        assertInteger(value);
        const previous = elements.has(key) ? elements.get(key) : null;
        elements.set(key, value);
        return previous;
    }

    /** @param {string} key */
    function get(key) {
        assertString(key);
        return elements.has(key) ? elements.get(key) : null;
    }

    /** @param {string} key */
    function containsKey(key) {
        assertString(key);
        return elements.has(key);
    }

    /** @param {string} key */
    function remove(key) {
        assertString(key);
        if (!elements.has(key)) {
            return null;
        }
        const previous = elements.get(key);
        elements.delete(key);
        return previous;
    }

    return {
        put,
        get,
        containsKey,
        remove,
        keys: () => [...elements.keys()],
        values: () => [...elements.values()],
        entries: () => [...elements.entries()],
        size: () => elements.size,
        isEmpty: () => elements.size === 0,
        clear: () => elements.clear()
    };
}

module.exports = SimpleMap;