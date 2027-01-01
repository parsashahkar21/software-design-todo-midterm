package ir.todo.repository;
import ir.todo.model.*;
import java.time.LocalDate;
import java.util.*;

/** Storage contract; failures throw ir.todo.error.DataAccessException. */
public interface TaskRepository {
    /** Empty means ID absent, not failure. */
    Optional<Task> findById(long id);
    /** Immutable snapshot of tasks in list; empty means no matches. Order unspecified. */
    List<Task> findByList(long listId);
    /** Atomically stores a new task with positive unique ID and supplied values. */
    Task insert(long listId, Title title, Priority priority, LocalDate deadline, TaskStatus status);
    /** Atomically replaces existing task; missing ID/inconsistent list ID or failure throws DataAccessException. */
    void replace(Task task);
    /** Atomically removes existing task; missing ID/failure throws DataAccessException. */
    void delete(long id);
}
