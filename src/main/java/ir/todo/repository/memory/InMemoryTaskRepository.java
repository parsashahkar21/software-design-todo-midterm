package ir.todo.repository.memory;
import ir.todo.model.*;
import ir.todo.repository.TaskRepository;
import ir.todo.error.DataAccessException;
import java.time.LocalDate;
import java.util.*;

public final class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> data = new LinkedHashMap<>();
    private long nextId = 1;
    public Optional<Task> findById(long id) { return Optional.ofNullable(data.get(id)); }
    public List<Task> findByList(long listId) {
        return data.values().stream().filter(t -> t.listId() == listId).toList();
    }
    public Task insert(long listId, Title title, Priority priority, LocalDate deadline, TaskStatus status) {
        Task task = new Task(nextId, listId, title, priority, deadline, status);
        data.put(task.id(), task);
        nextId++;
        return task;
    }
    public void replace(Task task) {
        Task previous = data.get(task.id());
        if (previous == null || previous.listId() != task.listId())
            throw new DataAccessException("Task is absent or belongs to a different list");
        data.put(task.id(), task);
    }
    public void delete(long id) {
        if (data.remove(id) == null) throw new DataAccessException("Task is absent");
    }
}
