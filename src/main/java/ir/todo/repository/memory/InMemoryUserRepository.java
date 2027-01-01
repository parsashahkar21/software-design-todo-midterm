package ir.todo.repository.memory;
import ir.todo.model.*;
import ir.todo.repository.UserRepository;
import ir.todo.error.DataAccessException;
import java.util.*;

public final class InMemoryUserRepository implements UserRepository {
    private final Map<Long, User> data = new LinkedHashMap<>();
    private long nextId = 1;
    public Optional<User> findByUsername(Username username) {
        return data.values().stream().filter(u -> u.username().equals(username)).findFirst();
    }
    public User insert(Username username, PasswordDigest password) {
        if (findByUsername(username).isPresent()) throw new DataAccessException("Duplicate username");
        User user = new User(nextId, username, password);
        data.put(user.id(), user);
        nextId++;
        return user;
    }
}
