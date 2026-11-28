package com.chess.Game;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.Serial;
import java.io.Serializable;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;

record PasswordHash(byte[] salt, byte[] hash, int iterations) implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 32;
    private static final int ITERATIONS = 600_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    PasswordHash {
        if (salt == null || salt.length != SALT_LENGTH || hash == null || hash.length != HASH_LENGTH
                || iterations < ITERATIONS || iterations > 2_000_000) {
            throw new IllegalArgumentException("无效的密码哈希");
        }
    }

    static PasswordHash create(String password) {
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        return new PasswordHash(salt, derive(password, salt, ITERATIONS), ITERATIONS);
    }

    boolean matches(String password) {
        byte[] candidate = derive(password, salt, iterations);
        try {
            return MessageDigest.isEqual(hash, candidate);
        } finally {
            Arrays.fill(candidate, (byte) 0);
        }
    }

    private static byte[] derive(String password, byte[] salt, int iterations) {
        char[] chars = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(chars, salt, iterations, HASH_LENGTH * Byte.SIZE);
        Arrays.fill(chars, '\0');
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("无法处理密码", e);
        } finally {
            spec.clearPassword();
        }
    }
}
