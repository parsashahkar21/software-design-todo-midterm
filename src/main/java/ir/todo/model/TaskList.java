package ir.todo.model;
import java.util.Objects;
public record TaskList(long id, long ownerId, ListName name) {
    public TaskList { Objects.requireNonNull(name); }
}
