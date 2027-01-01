package ir.todo.model;
public record ListName(String value) {
    public ListName { value = Rules.normalized(value, 40, "نام فهرست"); }
}
