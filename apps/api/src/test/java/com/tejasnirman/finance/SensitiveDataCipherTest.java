package com.tejasnirman.finance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SensitiveDataCipherTest {

    @Test
    void rejectsMissingOrWeakEncryptionKey() {
        assertThrows(IllegalStateException.class, () -> new SensitiveDataCipher(null));
        assertThrows(IllegalStateException.class, () -> new SensitiveDataCipher("too-short-key"));
    }

    @Test
    void encryptsWithV1EnvelopeForStrongKey() {
        SensitiveDataCipher cipher = new SensitiveDataCipher("0123456789abcdef0123456789abcdef0123456789abcdef");
        String ciphertext = cipher.encrypt("{\"pan\":\"ABCDE1234F\"}");
        assertNotNull(ciphertext);
        assertTrue(ciphertext.startsWith("v1:"));
        assertFalse(ciphertext.contains("ABCDE1234F"));
    }
}
