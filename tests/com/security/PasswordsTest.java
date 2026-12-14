package com.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordsTest {
    private final Passwords passwords = new Passwords();

    @Test void hashesAndVerifiesWithoutAcceptingStoredHash() {
        String raw = "demo password 123";
        String hash = passwords.encode(raw);
        assertTrue(passwords.isEncoded(hash));
        assertNotEquals(raw, hash);
        assertTrue(passwords.matches(raw, hash, false));
        assertFalse(passwords.matches("incorrect", hash, true));
        assertFalse(passwords.matches(hash, hash, true));
    }

    @Test void legacyCompatibilityIsExplicitAndBounded() {
        assertFalse(passwords.matches("old", "old", false));
        assertTrue(passwords.matches("old", "old", true));
        assertFalse(passwords.matches("old", "$2invalid", true));
        assertFalse(passwords.validNew("short"));
        assertFalse(passwords.validNew("中".repeat(25)));
        assertTrue(passwords.validNew("long enough"));
    }
}
