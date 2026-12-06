function assertInteger(value) {
    if (!Number.isInteger(value)) {
        throw new TypeError("Value must be an integer");
    }
}

function assertString(value) {
    if (typeof value !== "string") {
        throw new TypeError("Key must be a string");
    }
}

module.exports = { assertInteger, assertString };