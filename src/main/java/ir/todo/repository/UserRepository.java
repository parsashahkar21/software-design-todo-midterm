package ir.todo.repository;
import ir.todo.model.*;
import java.util.Optional;

/** Storage contract; failures throw ir.todo.error.DataAccessException. */
public interface UserRepository {
    /** Empty only if there is no matching user (case-sensitive normalized name). */
    Optional<User> findByUsername(Username username);
    /** Atomically stores a new user with a positive unique ID; returns the saved user. */
    User insert(Username username, PasswordDigest password);
}
