package org.beanmaker.v2.util;

import java.security.SecureRandom;

import java.util.Base64;

/**
 * Generates random tokens for security purposes (session or form tokens, password reset links, …).
 */
public final class SecurityTokenGenerator {
    private static final SecureRandom RANDOM = new SecureRandom();

    private SecurityTokenGenerator() { }

    /**
     * Creates a token of 128 random bits from a {@link SecureRandom}, encoded in URL-safe base 64 without padding.
     * @return a 22-character token, made of letters, digits, '-' and '_'.
     */
    public static String create() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

}
