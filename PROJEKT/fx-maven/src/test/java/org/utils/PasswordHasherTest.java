package org.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    @Test
    void hashAndVerify() {
        String hash = PasswordHasher.hash("123456", 1000);
        assertTrue(PasswordHasher.isHashed(hash));
        assertTrue(PasswordHasher.verify("123456", hash));
        assertFalse(PasswordHasher.verify("12345", hash));
        assertFalse(PasswordHasher.verify("", hash));
    }

    @Test
    void defaultIterationsRoundTrip() {
        String hash = PasswordHasher.hash("haslo");
        assertTrue(hash.startsWith("pbkdf2_sha256$" + PasswordHasher.DEFAULT_ITERATIONS + "$"));
        assertTrue(PasswordHasher.verify("haslo", hash));
    }

    @Test
    void saltIsRandom() {
        assertNotEquals(PasswordHasher.hash("same", 1000), PasswordHasher.hash("same", 1000));
    }

    @Test
    void verifiesHashesCreatedOutsideJava() {
        // generated with Python: hashlib.pbkdf2_hmac('sha256', pw.encode(), b'0123456789abcdef', 1000, 32)
        // (the same way Skrypty/insert_data.sql was produced)
        assertTrue(PasswordHasher.verify("123456",
                "pbkdf2_sha256$1000$MDEyMzQ1Njc4OWFiY2RlZg==$imjQBxEeE9WAa1HwKi1UL6Lhnt9Un0JiSp0wZ055Jgo="));
        assertTrue(PasswordHasher.verify("zażółć",
                "pbkdf2_sha256$1000$MDEyMzQ1Njc4OWFiY2RlZg==$Gcqn6u6m/hwLXIul+EVbOFPrYukdZdplogqqoM79ndM="));
    }

    @Test
    void legacyPlainTextComparison() {
        assertFalse(PasswordHasher.isHashed("123456"));
        assertTrue(PasswordHasher.verify("123456", "123456"));
        assertFalse(PasswordHasher.verify("123456", "1234567"));
    }

    @Test
    void malformedHashesAreRejected() {
        assertFalse(PasswordHasher.verify("x", "pbkdf2_sha256$abc$def"));
        assertFalse(PasswordHasher.verify("x", "pbkdf2_sha256$notanumber$AAAA$AAAA"));
        assertFalse(PasswordHasher.verify("x", "pbkdf2_sha256$1000$***$***"));
        assertFalse(PasswordHasher.verify("x", "pbkdf2_sha256$0$AAAA$AAAA"));
        assertFalse(PasswordHasher.verify(null, "x"));
        assertFalse(PasswordHasher.verify("x", null));
    }

    @Test
    void nullPasswordCannotBeHashed() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
    }
}
