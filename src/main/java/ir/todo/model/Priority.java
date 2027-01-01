package ir.todo.model;
public enum Priority {
    LOW("کم"), MEDIUM("متوسط"), HIGH("زیاد");
    private final String label;
    Priority(String label) { this.label = label; }
    public String label() { return label; }
}
