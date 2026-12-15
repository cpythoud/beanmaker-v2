package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IPv4AddressTest {

    @Test
    void validation() {
        assertTrue(IPv4Address.isValid("192.168.0.1"));
        assertTrue(IPv4Address.isValid("0.0.0.0"));
        assertTrue(IPv4Address.isValid("255.255.255.255"));
        assertFalse(IPv4Address.isValid("256.0.0.1"));
        assertFalse(IPv4Address.isValid("1.2.3"));
        assertFalse(IPv4Address.isValid("1.2.3.4."));
        assertFalse(IPv4Address.isValid("1.2.3.4.5"));
        assertFalse(IPv4Address.isValid("1.2.3.a"));
        assertFalse(IPv4Address.isValid("1234.2.3.4"));
    }

    @Test
    void creation() {
        var address = IPv4Address.valueOf("192.168.0.1");
        assertArrayEquals(new int[] { 192, 168, 0, 1 }, address.getBytes());
        assertEquals("192.168.0.1", address.toString());
        assertEquals(address, new IPv4Address(192, 168, 0, 1));
        assertEquals(address, new IPv4Address("192.168.0.1"));
        assertEquals(address, new IPv4Address(address));
        assertEquals(address.hashCode(), new IPv4Address(192, 168, 0, 1).hashCode());
        assertThrows(IllegalArgumentException.class, () -> IPv4Address.valueOf("1.2.3"));
        assertThrows(IllegalArgumentException.class, () -> new IPv4Address(1, 2, 3));
        assertThrows(IllegalArgumentException.class, () -> new IPv4Address(1, 2, 3, 256));
    }

    @Test
    void bytesAreCopied() {
        var address = new IPv4Address(1, 2, 3, 4);
        address.getBytes()[0] = 9;
        assertEquals("1.2.3.4", address.toString());
    }

}
