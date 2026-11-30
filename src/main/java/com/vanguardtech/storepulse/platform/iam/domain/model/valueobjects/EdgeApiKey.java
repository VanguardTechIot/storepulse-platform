package com.vanguardtech.storepulse.platform.iam.domain.model.valueobjects;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Plain API key of an edge gateway. Only its SHA-256 hash is stored: the key is long and random,
 * so a fast hash is enough and lets the gateway be found by its key.
 *
 * @param value plain key the edge gateway sends in the {@code X-Edge-Key} header
 */
public record EdgeApiKey(String value) {

    private static final int MINIMUM_LENGTH = 32;

    public EdgeApiKey {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Edge API key is required");
        value = value.trim();
        if (value.length() < MINIMUM_LENGTH)
            throw new IllegalArgumentException("Edge API key must have at least " + MINIMUM_LENGTH + " characters");
    }

    /** @return the hexadecimal SHA-256 hash of the key, the value kept in the database */
    public String hash() {
        try {
            var digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}
