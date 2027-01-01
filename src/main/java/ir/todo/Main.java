package ir.todo;
import ir.todo.cli.ConsoleUi;
import ir.todo.service.*;
import ir.todo.model.Session;
import ir.todo.repository.*;
import ir.todo.repository.memory.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
public final class Main {
    private Main() {}
    public static Actions application(Clock clock) {
        UserRepository users = new InMemoryUserRepository();
        ListRepository lists = new InMemoryListRepository();
        TaskRepository tasks = new InMemoryTaskRepository();
        Session session = new Session();
        Ownership ownership = new Ownership(session, lists, tasks);
        return new TodoService(new AuthService(users, session, new PasswordHasher()),
            new ListService(lists, tasks, ownership), new TaskService(tasks, lists, ownership, clock));
    }
    public static void main(String[] args) throws IOException {
        new ConsoleUi(application(Clock.systemDefaultZone()), new InputStreamReader(System.in, StandardCharsets.UTF_8),
            new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true)).run();
    }
}
