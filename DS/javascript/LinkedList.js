const { assertInteger } = require("./TypeChecks");

/** @typedef {{ value: number, next: LinkedListNode | null }} LinkedListNode */

function LinkedList() {
    /** @type {LinkedListNode | null} */
    let head = null;
    /** @type {LinkedListNode | null} */
    let tail = null;
    let length = 0;

    /** @param {number} value */
    function append(value) {
        assertInteger(value);
        const node = { value, next: null };
        if (tail === null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        length += 1;
    }

    /** @param {number} value */
    function prepend(value) {
        assertInteger(value);
        const node = { value, next: head };
        head = node;
        if (tail === null) {
            tail = node;
        }
        length += 1;
    }

    function get(index) {
        if (!Number.isInteger(index) || index < 0 || index >= length) {
            return null;
        }
        let current = head;
        for (let position = 0; position < index; position += 1) {
            current = current.next;
        }
        return current.value;
    }

    function removeAt(index) {
        if (!Number.isInteger(index) || index < 0 || index >= length) {
            return null;
        }
        if (index === 0) {
            const value = head.value;
            head = head.next;
            length -= 1;
            if (length === 0) {
                tail = null;
            }
            return value;
        }

        let previous = head;
        for (let position = 0; position < index - 1; position += 1) {
            previous = previous.next;
        }
        const removed = previous.next;
        previous.next = removed.next;
        if (removed === tail) {
            tail = previous;
        }
        length -= 1;
        return removed.value;
    }

    /** @param {number} value */
    function contains(value) {
        assertInteger(value);
        let current = head;
        while (current !== null) {
            if (current.value === value) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    function clear() {
        head = null;
        tail = null;
        length = 0;
    }

    function values() {
        const result = [];
        let current = head;
        while (current !== null) {
            result.push(current.value);
            current = current.next;
        }
        return result;
    }

    return {
        append,
        prepend,
        get,
        removeAt,
        contains,
        size: () => length,
        isEmpty: () => length === 0,
        clear,
        values
    };
}

module.exports = LinkedList;