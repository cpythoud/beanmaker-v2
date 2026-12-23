package org.beanmaker.v2.runtime;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SidManagerTest {

    @Test
    void printSid() {
        for (int i = 0; i < 10; ++i)
            System.out.println(SidManager.createSid());
    }

    @Test
    void createdSidsAreSids() {
        for (int i = 0; i < 1000; ++i) {
            String sid = SidManager.createSid();
            assertTrue(SidManager.isSid(sid), sid);
        }
    }

    @Test
    void numbersAndEmptyStringsAreNotSids() {
        assertFalse(SidManager.isSid("0"));
        assertFalse(SidManager.isSid("42"));
        assertFalse(SidManager.isSid(Long.toString(Long.MAX_VALUE)));
        assertFalse(SidManager.isSid(null));
        assertFalse(SidManager.isSid(""));
        assertFalse(SidManager.isSid(" "));
    }

}
