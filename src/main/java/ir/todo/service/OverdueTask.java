package ir.todo.service;
import ir.todo.model.Task;
public record OverdueTask(Task task, String listName) {}
