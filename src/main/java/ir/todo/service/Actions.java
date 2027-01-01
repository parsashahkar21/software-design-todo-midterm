package ir.todo.service;
import ir.todo.model.*;
import java.time.LocalDate;
import java.util.List;

/** The presentation layer sees only user operations, never stored credentials. */
public interface Actions {
    void register(String username, String password);
    void login(String username, String password);
    void logout();
    boolean loggedIn();
    void requireLogin();
    long createList(String name);
    List<ListSummary> lists();
    void deleteList(long id);
    long addTask(long listId, String title, Priority priority, LocalDate deadline);
    List<Task> tasks(long listId);
    void editTask(long id, String titleOrNull, Priority priorityOrNull, boolean replaceDeadline, LocalDate deadline);
    void changeStatus(long id, TaskStatus target);
    void checkTask(long id);
    boolean deleteTask(long id, boolean confirmed);
    List<OverdueTask> overdue();
}
