package ir.todo.model;
public record Title(String value) {
    public Title { value = Rules.normalized(value, 80, "عنوان"); }
}
