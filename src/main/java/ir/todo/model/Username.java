package ir.todo.model;
public record Username(String value) {
    public Username { value = Rules.normalized(value, Integer.MAX_VALUE, "نام کاربری"); }
}
