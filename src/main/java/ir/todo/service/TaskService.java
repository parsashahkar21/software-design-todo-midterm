package ir.todo.service;
import ir.todo.model.*;
import ir.todo.repository.*;
import java.time.*;
import java.util.*;

public final class TaskService {
    private final TaskRepository tasks;
    private final ListRepository lists;
    private final Ownership ownership;
    private final Clock clock;
    public TaskService(TaskRepository tasks, ListRepository lists, Ownership ownership, Clock clock) {
        this.tasks = Objects.requireNonNull(tasks);
        this.lists = Objects.requireNonNull(lists);
        this.ownership = Objects.requireNonNull(ownership);
        this.clock = Objects.requireNonNull(clock);
    }
    public long addTask(long listId, String title, Priority priority, LocalDate deadline) {
        ownership.ownList(listId);
        Title normalized = new Title(title);
        Rules.required(priority, "اولویت");
        Rules.deadline(deadline, LocalDate.now(clock));
        return tasks.insert(listId, normalized, priority, deadline, TaskStatus.PENDING).id();
    }
    public List<Task> tasks(long listId) {
        ownership.ownList(listId);
        return tasks.findByList(listId).stream().sorted(Comparator.comparingLong(Task::id)).toList();
    }
    public void editTask(long id, String titleOrNull, Priority priorityOrNull, boolean replaceDeadline, LocalDate deadline) {
        Task task = ownership.ownTask(id);
        if (task.status() == TaskStatus.DONE) throw new DomainException("کار انجام‌شده قابل ویرایش نیست");
        Title title = titleOrNull == null ? task.title() : new Title(titleOrNull);
        Priority priority = priorityOrNull == null ? task.priority() : priorityOrNull;
        if (replaceDeadline) Rules.deadline(deadline, LocalDate.now(clock));
        Task changed = task.edit(title, priority, replaceDeadline ? deadline : task.deadline());
        tasks.replace(changed);
    }
    public void changeStatus(long id, TaskStatus target) {
        Task task = ownership.ownTask(id);
        tasks.replace(task.changeStatus(target));
    }
    public void checkTask(long id) { ownership.ownTask(id); }
    public boolean deleteTask(long id, boolean confirmed) {
        ownership.ownTask(id);
        if (!confirmed) return false;
        tasks.delete(id);
        return true;
    }
    public List<OverdueTask> overdue() {
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwner(ownership.userId()).stream()
            .flatMap(l -> tasks.findByList(l.id()).stream()
                .filter(t -> t.overdue(today)).map(t -> new OverdueTask(t, l.name().value())))
            .sorted(Comparator.comparing((OverdueTask o) -> o.task().deadline())
                .thenComparingLong(o -> o.task().id())).toList();
    }
}
