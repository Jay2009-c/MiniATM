package atm.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** PBKDF2-based PIN hashing. PINs are never written to the customer database in plain text. */
public final class PinSecurity {

    private static final int ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PinSecurity() { }

    static String newSalt() {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    static String hash(char[] pin, String saltText) throws GeneralSecurityException {
        byte[] salt = Base64.getDecoder().decode(saltText);
        PBEKeySpec spec = new PBEKeySpec(pin, salt, ITERATIONS, KEY_BITS);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } finally {
            spec.clearPassword();
        }
    }

    static boolean verify(char[] pin, String saltText, String expectedHash)
            throws GeneralSecurityException {
        byte[] actual = Base64.getDecoder().decode(hash(pin, saltText));
        byte[] expected = Base64.getDecoder().decode(expectedHash);
        return MessageDigest.isEqual(actual, expected);
    }

    public static boolean isValidPin(char[] pin) {
        if (pin == null || pin.length < 4 || pin.length > 6) {
            return false;
        }
        for (char c : pin) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }
}
