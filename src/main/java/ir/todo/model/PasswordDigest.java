package ir.todo.model;

/** No plain text password is stored. Immutable Base64-encoded values. */
public record PasswordDigest(String salt, String hash, int iterations) {
    public PasswordDigest {
        if (salt == null || hash == null || iterations <= 0)
            throw new IllegalArgumentException("Invalid digest");
    }
    @Override public String toString() { return "[REDACTED]"; }
}
