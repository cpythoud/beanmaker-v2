package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmailValidatorTest {

    @Test
    void validAddresses() {
        assertTrue(EmailValidator.validate("john.doe@example.com"));
        assertTrue(EmailValidator.validate("john+tag@mail.example.co.uk"));
        assertTrue(EmailValidator.validate("o'hara@example.photography"));
    }

    @Test
    void invalidAddresses() {
        assertFalse(EmailValidator.validate("john.doe@example"));
        assertFalse(EmailValidator.validate("john..doe@example.com"));
        assertFalse(EmailValidator.validate(".john@example.com"));
        assertFalse(EmailValidator.validate("john@example.com."));
        assertFalse(EmailValidator.validate("john@@example.com"));
        assertFalse(EmailValidator.validate("john@example.com@"));
        assertFalse(EmailValidator.validate("@example.com"));
        assertFalse(EmailValidator.validate("john@"));
        assertFalse(EmailValidator.validate("jo hn@example.com"));
        assertFalse(EmailValidator.validate("john@exa_mple.com"));
    }

    @Test
    void ipDomains() {
        assertTrue(EmailValidator.validate("john@192.168.0.1", true));
        assertFalse(EmailValidator.validate("john@[192.168.0.1]", true));
    }

    @Test
    @SuppressWarnings("deprecation")
    void emailsValidateDelegates() {
        assertTrue(Emails.validate("john@example.photography"));
        assertFalse(Emails.validate("john@example"));
    }

    @Test
    void domains() {
        assertTrue(Domains.validate("example.com"));
        assertTrue(Domains.validate("mail.dept.example.co.uk"));
        assertTrue(Domains.validate("xn--bcher-kva.example"));
        assertTrue(Domains.validate("example.xn--p1ai"));
        assertFalse(Domains.validate("example"));
        assertFalse(Domains.validate("-example.com"));
        assertFalse(Domains.validate("example-.com"));
        assertFalse(Domains.validate("example.c0m"));
        assertFalse(Domains.validate("a".repeat(64) + ".com"));
    }

}
