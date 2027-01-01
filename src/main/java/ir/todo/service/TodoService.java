package ir.todo.service;

import ir.todo.model.*;
import java.time.Clock;
import java.time.LocalDate;
import java.util.*;

/** Initial implementation: service owns the in-memory maps. */
public final class TodoService implements Actions {
    private final Map<Long, User> users = new LinkedHashMap<>();
    private final Map<Long, TaskList> lists = new LinkedHashMap<>();
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private final Session session = new Session();
    private final PasswordHasher hasher = new PasswordHasher();
    private final Clock clock;
    private long userSeq = 1, listSeq = 1, taskSeq = 1;
    public TodoService(Clock clock) { this.clock = Objects.requireNonNull(clock); }
    public void register(String username, String password) {
        if (loggedIn()) throw new DomainException("ابتدا از حساب جاری خارج شوید");
        Username name = new Username(username);
        Rules.password(password);
        if (users.values().stream().anyMatch(u -> u.username().equals(name)))
            throw new DomainException("نام کاربری تکراری است");
        PasswordDigest digest = hasher.hash(password);
        long id = userSeq++;
        users.put(id, new User(id, name, digest));
    }
    public void login(String username, String password) {
        if (loggedIn()) throw new DomainException("ابتدا از حساب جاری خارج شوید");
        if (username == null || username.isBlank() || password == null) throw loginError();
        Username name = new Username(username);
        User user = users.values().stream().filter(u -> u.username().equals(name)).findFirst().orElse(null);
        if (user == null || !hasher.matches(password, user.password())) throw loginError();
        session.login(user.id());
    }
    private static DomainException loginError() { return new DomainException("نام کاربری یا رمز عبور نادرست است"); }
    public void logout() { session.logout(); }
    public boolean loggedIn() { return session.loggedIn(); }
    public void requireLogin() { session.requireUserId(); }
    public long createList(String name) {
        long owner = session.requireUserId();
        ListName normalized = new ListName(name);
        if (lists.values().stream().anyMatch(l -> l.ownerId() == owner && l.name().equals(normalized)))
            throw new DomainException("نام فهرست تکراری است");
        long id = listSeq++;
        lists.put(id, new TaskList(id, owner, normalized));
        return id;
    }
    public List<ListSummary> lists() {
        long owner = session.requireUserId();
        return lists.values().stream().filter(l -> l.ownerId() == owner)
            .map(l -> new ListSummary(l.id(), l.name().value(), tasks.values().stream()
                .filter(t -> t.listId() == l.id() && t.status() == TaskStatus.PENDING).count()))
            .sorted(Comparator.comparingLong(ListSummary::id)).toList();
    }
    private TaskList ownList(long id) {
        long owner = session.requireUserId();
        TaskList list = lists.get(id);
        if (list == null || list.ownerId() != owner) throw DomainException.notFound();
        return list;
    }
    public void deleteList(long id) {
        TaskList list = ownList(id);
        if (tasks.values().stream().anyMatch(t -> t.listId() == list.id()))
            throw new DomainException("فهرست دارای کار است و قابل حذف نیست");
        lists.remove(id);
    }
    public long addTask(long listId, String title, Priority priority, LocalDate deadline) {
        ownList(listId);
        Title normalized = new Title(title);
        Rules.required(priority, "اولویت");
        Rules.deadline(deadline, LocalDate.now(clock));
        long id = taskSeq++;
        tasks.put(id, new Task(id, listId, normalized, priority, deadline, TaskStatus.PENDING));
        return id;
    }
    public List<Task> tasks(long listId) {
        ownList(listId);
        return tasks.values().stream().filter(t -> t.listId() == listId)
            .sorted(Comparator.comparingLong(Task::id)).toList();
    }
    private Task ownTask(long id) {
        requireLogin();
        Task task = tasks.get(id);
        if (task == null) throw DomainException.notFound();
        ownList(task.listId());
        return task;
    }
    public void editTask(long id, String titleOrNull, Priority priorityOrNull, boolean replaceDeadline, LocalDate deadline) {
        Task task = ownTask(id);
        if (task.status() == TaskStatus.DONE) throw new DomainException("کار انجام‌شده قابل ویرایش نیست");
        Title title = titleOrNull == null ? task.title() : new Title(titleOrNull);
        Priority priority = priorityOrNull == null ? task.priority() : priorityOrNull;
        if (replaceDeadline) Rules.deadline(deadline, LocalDate.now(clock));
        Task changed = task.edit(title, priority, replaceDeadline ? deadline : task.deadline());
        tasks.put(id, changed);
    }
    public void changeStatus(long id, TaskStatus target) {
        Task task = ownTask(id);
        tasks.put(id, task.changeStatus(target));
    }
    public void checkTask(long id) { ownTask(id); }
    public boolean deleteTask(long id, boolean confirmed) {
        ownTask(id);
        if (!confirmed) return false;
        tasks.remove(id);
        return true;
    }
    public List<OverdueTask> overdue() {
        long owner = session.requireUserId();
        LocalDate today = LocalDate.now(clock);
        return tasks.values().stream().filter(t -> t.overdue(today))
            .filter(t -> lists.get(t.listId()).ownerId() == owner)
            .sorted(Comparator.comparing(Task::deadline).thenComparingLong(Task::id))
            .map(t -> new OverdueTask(t, lists.get(t.listId()).name().value())).toList();
    }
}
