package com.vanguardtech.storepulse.platform.iam.domain.model.valueobjects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EdgeApiKeyTest {

    private static final String KEY = "c3RvcmVwdWxzZS1lZGdlLWtleS0wMQ==";

    @Test
    void theSameKeyAlwaysHasTheSameHash() {
        assertEquals(new EdgeApiKey(KEY).hash(), new EdgeApiKey(" " + KEY + " ").hash());
        assertEquals(64, new EdgeApiKey(KEY).hash().length());
    }

    @Test
    void aShortKeyIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new EdgeApiKey("short-key"));
    }
}
