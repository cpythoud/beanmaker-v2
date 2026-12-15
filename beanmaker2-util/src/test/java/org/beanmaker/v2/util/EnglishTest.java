package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnglishTest {

    @Test
    void singularize() {
        assertEquals("user", English.singularize("users"));
        assertEquals("category", English.singularize("categories"));
        assertEquals("day", English.singularize("days"));
        // ! Known wrong result, kept on purpose: the code generator derives bean names from table names with this
        // ! function, so fixing it would rename the generated classes of existing applications.
        assertEquals("addresse", English.singularize("addresses"));
        assertEquals("box", English.singularize("boxes"));
        assertEquals("person", English.singularize("people"));
        assertEquals("mouse", English.singularize("mice"));
        assertEquals("index", English.singularize("indices"));
        assertEquals("information", English.singularize("information"));
    }

    @Test
    void pluralize() {
        assertEquals("users", English.pluralize("user"));
        assertEquals("categories", English.pluralize("category"));
        assertEquals("days", English.pluralize("day"));
        assertEquals("addresses", English.pluralize("address"));
        assertEquals("knives", English.pluralize("knife"));
        assertEquals("children", English.pluralize("child"));
        assertEquals("mice", English.pluralize("mouse"));
        assertThrows(IllegalArgumentException.class, () -> English.pluralize(" "));
    }

}
