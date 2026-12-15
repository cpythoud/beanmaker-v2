package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TokenTest {

    @Test
    void tokens() {
        var tokens = new HashSet<String>();
        for (int i = 0; i < 100; ++i) {
            String token = SecurityTokenGenerator.create();
            // * 16 random bytes, URL-safe base 64 without padding
            assertEquals(22, token.length());
            assertTrue(token.matches("[A-Za-z0-9_-]+"));
            tokens.add(token);
        }
        assertEquals(100, tokens.size());
    }

}
