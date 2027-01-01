package ir.todo.service;
import ir.todo.model.*;
import ir.todo.repository.UserRepository;
import java.util.Objects;

public final class AuthService {
    private final UserRepository users;
    private final Session session;
    private final PasswordHasher hasher;
    public AuthService(UserRepository users, Session session, PasswordHasher hasher) {
        this.users = Objects.requireNonNull(users);
        this.session = Objects.requireNonNull(session);
        this.hasher = Objects.requireNonNull(hasher);
    }
    public void register(String username, String password) {
        requireGuest();
        Username name = new Username(username);
        Rules.password(password);
        if (users.findByUsername(name).isPresent()) throw new DomainException("نام کاربری تکراری است");
        users.insert(name, hasher.hash(password));
    }
    public void login(String username, String password) {
        requireGuest();
        if (username == null || username.isBlank() || password == null) throw loginError();
        User user = users.findByUsername(new Username(username)).orElseThrow(AuthService::loginError);
        if (!hasher.matches(password, user.password())) throw loginError();
        session.login(user.id());
    }
    private static DomainException loginError() { return new DomainException("نام کاربری یا رمز عبور نادرست است"); }
    private void requireGuest() {
        if (loggedIn()) throw new DomainException("ابتدا از حساب جاری خارج شوید");
    }
    public boolean loggedIn() { return session.loggedIn(); }
    public void requireLogin() { session.requireUserId(); }
    public void logout() { session.logout(); }
}
