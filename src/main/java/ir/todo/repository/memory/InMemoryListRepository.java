package ir.todo.repository.memory;
import ir.todo.model.*;
import ir.todo.repository.ListRepository;
import ir.todo.error.DataAccessException;
import java.util.*;

public final class InMemoryListRepository implements ListRepository {
    private final Map<Long, TaskList> data = new LinkedHashMap<>();
    private long nextId = 1;
    public Optional<TaskList> findById(long id) { return Optional.ofNullable(data.get(id)); }
    public List<TaskList> findByOwner(long ownerId) {
        return data.values().stream().filter(l -> l.ownerId() == ownerId).toList();
    }
    public TaskList insert(long ownerId, ListName name) {
        if (findByOwner(ownerId).stream().anyMatch(l -> l.name().equals(name)))
            throw new DataAccessException("Duplicate list name for owner");
        TaskList list = new TaskList(nextId, ownerId, name);
        data.put(list.id(), list);
        nextId++;
        return list;
    }
    public void delete(long id) {
        if (data.remove(id) == null) throw new DataAccessException("List is absent");
    }
}
