 const { assertInteger } = require("./TypeChecks");

 function Stack() {
     /** @type {number[]} */
     let elements = [];

     /** @param {number} value */
     function push(value) {
         assertInteger(value);
         elements.push(value);
     }

     function pop() {
         return elements.length === 0 ? null : elements.pop();
     }

     function peek() {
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
         push,
         pop,
         peek,
         isEmpty,
         size,
         clear,
         values,
         value: values
     };
 }

 module.exports = Stack;