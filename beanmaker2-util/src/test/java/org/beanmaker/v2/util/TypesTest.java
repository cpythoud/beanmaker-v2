package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TypesTest {

    public static class Thrower {
        public Thrower() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    void createInstanceOf() {
        assertInstanceOf(ArrayList.class, Types.createInstanceOf("java.util.ArrayList", List.class));
        assertThrows(IllegalArgumentException.class, () -> Types.createInstanceOf("no.such.Class", List.class));
        assertThrows(IllegalArgumentException.class, () -> Types.createInstanceOf("java.util.HashMap", List.class));
        // * No no-argument constructor
        assertThrows(IllegalStateException.class, () -> Types.createInstanceOf("java.lang.Integer", Number.class));
        // * Abstract class
        assertThrows(IllegalStateException.class,
                () -> Types.createInstanceOf("java.util.AbstractList", List.class));
        var ex = assertThrows(IllegalStateException.class,
                () -> Types.createInstanceOf(Thrower.class.getName(), Object.class));
        assertEquals("boom", ex.getCause().getCause().getMessage());
    }

    @Test
    void getSubtypeList() {
        List<Integer> integers = List.of(1, 2);
        List<Number> numbers = Types.getSubtypeList(integers);
        numbers.add(3.5);
        assertEquals(3, numbers.size());
    }

}
