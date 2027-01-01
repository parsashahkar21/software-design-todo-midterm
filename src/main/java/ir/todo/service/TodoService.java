package ir.todo.service;
import ir.todo.model.*;
import java.time.LocalDate;
import java.util.*;

/** Application facade keeps the CLI contract stable while delegating to focused services. */
public final class TodoService implements Actions {
    private final AuthService auth;
    private final ListService lists;
    private final TaskService tasks;
    public TodoService(AuthService auth, ListService lists, TaskService tasks) {
        this.auth = Objects.requireNonNull(auth);
        this.lists = Objects.requireNonNull(lists);
        this.tasks = Objects.requireNonNull(tasks);
    }
    public void register(String username, String password) { auth.register(username,password); }
    public void login(String username, String password) { auth.login(username,password); }
    public void logout() { auth.logout(); }
    public boolean loggedIn() { return auth.loggedIn(); }
    public void requireLogin() { auth.requireLogin(); }
    public long createList(String name) { return lists.createList(name); }
    public List<ListSummary> lists() { return lists.lists(); }
    public void deleteList(long id) { lists.deleteList(id); }
    public long addTask(long listId, String title, Priority priority, LocalDate deadline) { return tasks.addTask(listId,title,priority,deadline); }
    public List<Task> tasks(long listId) { return tasks.tasks(listId); }
    public void editTask(long id, String titleOrNull, Priority priorityOrNull, boolean replaceDeadline, LocalDate deadline) {
        tasks.editTask(id,titleOrNull,priorityOrNull,replaceDeadline,deadline);
    }
    public void changeStatus(long id, TaskStatus target) { tasks.changeStatus(id,target); }
    public void checkTask(long id) { tasks.checkTask(id); }
    public boolean deleteTask(long id, boolean confirmed) { return tasks.deleteTask(id,confirmed); }
    public List<OverdueTask> overdue() { return tasks.overdue(); }
}
