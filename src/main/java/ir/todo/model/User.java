package ir.todo.model;
import java.util.Objects;
public record User(long id, Username username, PasswordDigest password) {
    public User { Objects.requireNonNull(username); Objects.requireNonNull(password); }
}
