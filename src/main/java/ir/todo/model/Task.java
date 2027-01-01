package ir.todo.model;
import java.time.LocalDate;
import java.util.Objects;
public record Task(long id, long listId, Title title, Priority priority,
                   LocalDate deadline, TaskStatus status) {
    public Task {
        Objects.requireNonNull(title); Objects.requireNonNull(priority); Objects.requireNonNull(status);
    }
    public Task edit(Title title, Priority priority, LocalDate deadline) {
        if (status == TaskStatus.DONE) throw new DomainException("کار انجام‌شده قابل ویرایش نیست");
        return new Task(id, listId, title, priority, deadline, status);
    }
    public Task changeStatus(TaskStatus target) {
        Rules.required(target, "وضعیت");
        if (target == status) throw new DomainException("وضعیت انتخاب‌شده همان وضعیت فعلی است");
        return new Task(id, listId, title, priority, deadline, target);
    }
    public boolean overdue(LocalDate today) {
        return status == TaskStatus.PENDING && deadline != null && deadline.isBefore(today);
    }
}
