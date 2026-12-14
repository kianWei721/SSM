package com.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Password policy and verification; never accepts a stored BCrypt hash as a raw password. */
public final class Passwords {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public boolean validNew(String raw) {
        return raw != null && !raw.isBlank() && raw.codePointCount(0, raw.length()) >= 8 && validLength(raw);
    }

    private boolean validLength(String raw) {
        return raw != null && !raw.isEmpty() && raw.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    public boolean isEncoded(String stored) {
        return stored != null && stored.matches("^\\$2[aby]\\$[0-9]{2}\\$[./A-Za-z0-9]{53}$");
    }

    public String encode(String raw) {
        if (!validLength(raw)) throw new IllegalArgumentException("Invalid password length");
        return encoder.encode(raw);
    }

    public boolean matches(String raw, String stored, boolean allowLegacy) {
        if (!validLength(raw) || stored == null) return false;
        if (isEncoded(stored)) {
            try { return encoder.matches(raw, stored); }
            catch (IllegalArgumentException ex) { return false; }
        }
        if (!allowLegacy || stored.startsWith("$2")) return false;
        return MessageDigest.isEqual(raw.getBytes(StandardCharsets.UTF_8), stored.getBytes(StandardCharsets.UTF_8));
    }
}
