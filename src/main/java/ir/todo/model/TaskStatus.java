package ir.todo.model;
public enum TaskStatus {
    PENDING("انجام‌نشده"), DONE("انجام‌شده");
    private final String label;
    TaskStatus(String label) { this.label = label; }
    public String label() { return label; }
}
