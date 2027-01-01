package ir.todo.service;
import ir.todo.model.*;
import ir.todo.repository.*;
import java.util.Objects;

/** Central authorization rule; missing and foreign IDs are indistinguishable. */
public final class Ownership {
    private final Session session;
    private final ListRepository lists;
    private final TaskRepository tasks;
    public Ownership(Session session, ListRepository lists, TaskRepository tasks) {
        this.session = Objects.requireNonNull(session);
        this.lists = Objects.requireNonNull(lists);
        this.tasks = Objects.requireNonNull(tasks);
    }
    public long userId() { return session.requireUserId(); }
    public TaskList ownList(long id) {
        long owner = userId();
        return lists.findById(id).filter(l -> l.ownerId() == owner).orElseThrow(DomainException::notFound);
    }
    public Task ownTask(long id) {
        userId();
        Task task = tasks.findById(id).orElseThrow(DomainException::notFound);
        ownList(task.listId());
        return task;
    }
}
