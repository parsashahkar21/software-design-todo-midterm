package ir.todo.service;
import ir.todo.model.PasswordDigest;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** PBKDF2-HMAC-SHA256 with a fresh 128-bit salt per account. */
public final class PasswordHasher {
    private static final int ITERATIONS = 600_000;
    private final SecureRandom random = new SecureRandom();
    public PasswordDigest hash(String password) {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return new PasswordDigest(encode(salt), encode(derive(password, salt, ITERATIONS)), ITERATIONS);
    }
    public boolean matches(String password, PasswordDigest digest) {
        if (password == null) return false;
        byte[] expected = Base64.getDecoder().decode(digest.hash());
        byte[] actual = derive(password, Base64.getDecoder().decode(digest.salt()), digest.iterations());
        try { return MessageDigest.isEqual(expected, actual); }
        finally { Arrays.fill(actual, (byte) 0); }
    }
    private static String encode(byte[] value) { return Base64.getEncoder().encodeToString(value); }
    private static byte[] derive(String password, byte[] salt, int iterations) {
        char[] chars = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(chars, salt, iterations, 256);
        Arrays.fill(chars, '\0');
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException("Password hashing unavailable", e); }
        finally { spec.clearPassword(); }
    }
}
