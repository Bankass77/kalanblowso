package ml.kalanblowso.identityaccess.application.service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Chiffrement au repos des secrets TOTP (AES-256-GCM, IV aleatoire 96 bits
 * prefixe au ciphertext). La cle vient de la configuration (variable
 * d'environnement en production), jamais de la base de donnees.
 */
public class TotpSecretCipher {

    private static final int IV_LENGTH_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final int KEY_LENGTH_BYTES = 32;

    private final SecretKeySpec key;

    public TotpSecretCipher(byte[] keyBytes) {
        if (keyBytes == null || keyBytes.length != KEY_LENGTH_BYTES) {
            throw new IllegalArgumentException("La cle TOTP doit faire 32 octets (256 bits)");
        }
        this.key = new SecretKeySpec(keyBytes, "AES");
    }

    public static TotpSecretCipher fromBase64Key(String base64Key) {
        if (base64Key == null || base64Key.isBlank()) {
            throw new IllegalStateException(
                    "Cle de chiffrement TOTP absente : definir TOTP_ENCRYPTION_KEY (32 octets en base64)");
        }
        return new TotpSecretCipher(Base64.getDecoder().decode(base64Key.trim()));
    }

    public String encrypt(byte[] secret) {
        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            new SecureRandom().nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            byte[] ciphertext = cipher.doFinal(secret);
            byte[] combined = new byte[iv.length + ciphertext.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(ciphertext, 0, combined, iv.length, ciphertext.length);
            return Base64.getEncoder().encodeToString(combined);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Chiffrement TOTP impossible", e);
        }
    }

    public byte[] decrypt(String stored) {
        try {
            byte[] combined = Base64.getDecoder().decode(stored);
            byte[] iv = java.util.Arrays.copyOf(combined, IV_LENGTH_BYTES);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            return cipher.doFinal(combined, IV_LENGTH_BYTES, combined.length - IV_LENGTH_BYTES);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Dechiffrement TOTP impossible", e);
        }
    }

    public String encryptUtf8(String plaintext) {
        return encrypt(plaintext.getBytes(StandardCharsets.UTF_8));
    }
}
