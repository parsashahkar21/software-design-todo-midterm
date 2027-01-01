package ir.todo.model;
public final class Session {
    private Long userId;
    public void login(long id) {
        if (userId != null) throw new DomainException("ابتدا از حساب جاری خارج شوید");
        userId = id;
    }
    public void logout() { requireUserId(); userId = null; }
    public long requireUserId() {
        if (userId == null) throw new DomainException("ابتدا وارد حساب شوید");
        return userId;
    }
    public boolean loggedIn() { return userId != null; }
}
