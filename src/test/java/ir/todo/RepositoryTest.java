package ir.todo;

import ir.todo.cli.ConsoleUi;
import ir.todo.error.DataAccessException;
import ir.todo.model.*;
import ir.todo.repository.*;
import ir.todo.repository.memory.*;
import ir.todo.service.*;
import java.io.*;
import java.time.*;

public final class RepositoryTest {
    private static int assertions;
    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }
    private static void failure(Runnable operation) {
        assertions++;
        try { operation.run(); }
        catch (DataAccessException expected) { return; }
        throw new AssertionError("expected data access failure");
    }
    public static void main(String[] args) throws IOException {
        UserRepository users = new InMemoryUserRepository();
        ListRepository lists = new InMemoryListRepository();
        TaskRepository tasks = new InMemoryTaskRepository();
        Username name = new Username("unit");
        check(users.findByUsername(name).isEmpty(),"user absent");
        PasswordDigest digest = new PasswordHasher().hash("test-password");
        User user = users.insert(name,digest);
        check(users.findByUsername(name).orElseThrow().equals(user),"user saved");
        failure(() -> users.insert(name,digest));
        check(users.findByUsername(name).orElseThrow().id()==user.id(),"duplicate unchanged");
        check(lists.findByOwner(user.id()).isEmpty(),"no lists");
        check(lists.findById(999).isEmpty(),"absent list");
        TaskList list = lists.insert(user.id(),new ListName("Work"));
        check(lists.findByOwner(user.id()).size()==1,"list saved");
        failure(() -> lists.insert(user.id(),new ListName("Work")));
        check(lists.findByOwner(user.id()).size()==1,"list duplicate unchanged");
        check(lists.findByOwner(user.id()+1).isEmpty(),"owner query");
        check(tasks.findById(999).isEmpty(),"task absent");
        check(tasks.findByList(list.id()).isEmpty(),"empty tasks");
        Task task = tasks.insert(list.id(),new Title("Test"),Priority.LOW,null,TaskStatus.PENDING);
        var snapshot = tasks.findByList(list.id());
        tasks.replace(task.changeStatus(TaskStatus.DONE));
        check(snapshot.get(0).status()==TaskStatus.PENDING,"immutable snapshot");
        check(tasks.findById(task.id()).orElseThrow().status()==TaskStatus.DONE,"replacement");
        failure(() -> tasks.replace(new Task(task.id(),999,task.title(),task.priority(),null,task.status())));
        check(tasks.findById(task.id()).orElseThrow().listId()==list.id(),"invalid replacement unchanged");
        tasks.delete(task.id());
        check(tasks.findById(task.id()).isEmpty(),"task deleted");
        failure(() -> tasks.delete(task.id()));
        lists.delete(list.id());
        failure(() -> lists.delete(list.id()));
        // Substitute a repository that fails. Service must not turn failure into an empty lookup
        // or invalid-credentials result; presentation must report data access failure distinctly.
        UserRepository offline = new UserRepository() {
            public java.util.Optional<User> findByUsername(Username ignored) { throw new DataAccessException("offline"); }
            public User insert(Username u, PasswordDigest p) { throw new DataAccessException("offline"); }
        };
        Session session = new Session();
        Ownership ownership = new Ownership(session,lists,tasks);
        AuthService auth = new AuthService(offline,session,new PasswordHasher());
        Actions app = new TodoService(auth,new ListService(lists,tasks,ownership),
            new TaskService(tasks,lists,ownership,Clock.systemUTC()));
        failure(() -> app.login("unit","test-password"));
        check(!app.loggedIn(),"failed repository access leaves guest");
        StringWriter out = new StringWriter();
        new ConsoleUi(app,new StringReader("2\nunit\ntest-password\n0\n"),new PrintWriter(out,true)).run();
        check(out.toString().contains("دسترسی به داده‌ها ناموفق بود"),"distinct data error");
        check(!out.toString().contains("نام کاربری یا رمز عبور نادرست است"),"not false credential error");
        System.out.println("PASS repository contracts and substitution ("+assertions+" assertions)");
    }
}
