package ir.todo;
import ir.todo.cli.ConsoleUi;
import ir.todo.service.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
public final class Main {
    private Main() {}
    public static Actions application(Clock clock) { return new TodoService(clock); }
    public static void main(String[] args) throws IOException {
        new ConsoleUi(application(Clock.systemDefaultZone()), new InputStreamReader(System.in, StandardCharsets.UTF_8),
            new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true)).run();
    }
}
