package ir.todo.service;
import ir.todo.model.*;
import ir.todo.repository.*;
import java.util.*;

public final class ListService {
    private final ListRepository lists;
    private final TaskRepository tasks;
    private final Ownership ownership;
    public ListService(ListRepository lists, TaskRepository tasks, Ownership ownership) {
        this.lists = Objects.requireNonNull(lists);
        this.tasks = Objects.requireNonNull(tasks);
        this.ownership = Objects.requireNonNull(ownership);
    }
    public long createList(String name) {
        long owner = ownership.userId();
        ListName normalized = new ListName(name);
        if (lists.findByOwner(owner).stream().anyMatch(l -> l.name().equals(normalized)))
            throw new DomainException("نام فهرست تکراری است");
        return lists.insert(owner, normalized).id();
    }
    public List<ListSummary> lists() {
        return lists.findByOwner(ownership.userId()).stream()
            .map(l -> new ListSummary(l.id(), l.name().value(),
                tasks.findByList(l.id()).stream().filter(t -> t.status() == TaskStatus.PENDING).count()))
            .sorted(Comparator.comparingLong(ListSummary::id)).toList();
    }
    public void deleteList(long id) {
        TaskList list = ownership.ownList(id);
        if (!tasks.findByList(list.id()).isEmpty())
            throw new DomainException("فهرست دارای کار است و قابل حذف نیست");
        lists.delete(id);
    }
}
