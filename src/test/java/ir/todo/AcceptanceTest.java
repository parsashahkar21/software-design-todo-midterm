package ir.todo;

import ir.todo.cli.ConsoleUi;
import ir.todo.model.*;
import ir.todo.service.*;
import java.io.*;
import java.time.*;
import java.util.*;
import java.util.function.Supplier;

/** Dependency-free, deterministic executable acceptance suite. */
public final class AcceptanceTest {
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 1);
    private static final String PASSWORD = "password-123";
    private static int checks;
    private static final class TestClock extends Clock {
        private Instant instant = TODAY.atStartOfDay(ZoneOffset.UTC).toInstant();
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return Clock.fixed(instant, zone); }
        public Instant instant() { return instant; }
        void set(LocalDate date) { instant = date.atStartOfDay(ZoneOffset.UTC).toInstant(); }
    }
    private static TestClock clock;
    private static Actions app;
    private static long list, empty, first, second, third, fourth, noDue;
    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
    private static void eq(Object expected, Object actual, String message) {
        check(Objects.equals(expected, actual), message + " expected=" + expected + " actual=" + actual);
    }
    private static void reject(Runnable action, String messageFragment) {
        checks++;
        try { action.run(); }
        catch (DomainException e) {
            if (!e.getMessage().contains(messageFragment)) throw new AssertionError("Unexpected rejection: " + e.getMessage());
            return;
        }
        throw new AssertionError("Expected rejection: " + messageFragment);
    }
    private static void story(int id, Runnable action) {
        action.run();
        System.out.printf("PASS US%02d%n", id);
    }
    private static Task find(long id) {
        return app.tasks(list).stream().filter(t -> t.id() == id).findFirst().orElseThrow();
    }
    private static long remaining(long id) {
        return app.lists().stream().filter(l -> l.id() == id).findFirst().orElseThrow().remaining();
    }
    private static void guestOperations() {
        List<Runnable> ops = List.of(
            () -> app.createList("x"), () -> app.lists(), () -> app.deleteList(1),
            () -> app.addTask(1,"x",Priority.LOW,null), () -> app.tasks(1),
            () -> app.editTask(1,"x",null,false,null), () -> app.changeStatus(1,TaskStatus.DONE),
            () -> app.deleteTask(1,true), () -> app.overdue());
        ops.forEach(op -> reject(op, "ابتدا وارد حساب شوید"));
    }
    public static void main(String[] args) throws IOException {
        clock = new TestClock(); app = Main.application(clock);
        story(1, () -> {
            reject(() -> app.register(" ", PASSWORD), "نام کاربری");
            reject(() -> app.register("alice", "1234567"), "۸");
            reject(() -> app.register("alice", null), "۸");
            app.register("  alice  ", PASSWORD);
            check(!app.loggedIn(), "register stays guest");
            reject(() -> app.register("alice", PASSWORD), "تکراری");
            app.register("bob", PASSWORD);
            PasswordHasher h = new PasswordHasher();
            PasswordDigest a = h.hash(PASSWORD), b = h.hash(PASSWORD);
            check(!a.hash().equals(PASSWORD), "not plaintext");
            check(!a.salt().equals(b.salt()) && !a.hash().equals(b.hash()), "different salt and digest");
            check(h.matches(PASSWORD, a) && !h.matches("wrong", a), "verify digest");
        });
        story(2, () -> {
            reject(() -> app.login("alice","wrong"), "نادرست");
            reject(() -> app.login("nobody",PASSWORD), "نادرست");
            check(!app.loggedIn(), "failed login stays guest");
            app.login(" alice ", PASSWORD); check(app.loggedIn(), "login");
            reject(() -> app.login("bob",PASSWORD), "خارج شوید");
        });
        story(3, () -> {
            app.logout(); check(!app.loggedIn(), "logout");
            guestOperations();
            reject(() -> app.logout(), "ابتدا وارد حساب شوید");
            app.login("alice", PASSWORD);
        });
        story(4, () -> {
            reject(() -> app.createList(" "), "نام فهرست");
            reject(() -> app.createList("x".repeat(41)), "نام فهرست");
            list = app.createList(" Work ");
            reject(() -> app.createList("Work"), "تکراری");
            empty = app.createList("x".repeat(40));
            eq(list + 1, empty, "rejections do not consume IDs");
        });
        story(5, () -> {
            eq(List.of(new ListSummary(list,"Work",0), new ListSummary(empty,"x".repeat(40),0)),
                app.lists(), "trim, id, empty counts");
        });
        story(6, () -> {
            app.deleteList(empty);
            eq(1, app.lists().size(), "empty list deleted");
            reject(() -> app.deleteList(empty), "مورد یافت نشد");
        });
        story(7, () -> {
            reject(() -> app.addTask(list," ",Priority.LOW,null), "عنوان");
            reject(() -> app.addTask(list,"x".repeat(81),Priority.LOW,null), "عنوان");
            reject(() -> app.addTask(list,"a",null,null), "اولویت");
            reject(() -> app.addTask(list,"a",Priority.LOW,TODAY.minusDays(1)), "مهلت");
            reject(() -> app.addTask(empty,"a",Priority.LOW,null), "مورد یافت نشد");
            first = app.addTask(list," Duplicate ",Priority.HIGH,TODAY.plusDays(1));
            second = app.addTask(list,"Duplicate",Priority.MEDIUM,TODAY);
            third = app.addTask(list,"x".repeat(80),Priority.LOW,TODAY.plusDays(1));
            fourth = app.addTask(list,"Another",Priority.LOW,TODAY.plusDays(2));
            noDue = app.addTask(list,"Optional",Priority.LOW,null);
            eq(first+1,second,"unique IDs; duplicate titles allowed");
            eq(5L, remaining(list), "initial statuses");
            eq(TaskStatus.PENDING,find(first).status(),"initial pending");
            eq("Duplicate",find(first).title().value(),"title trim");
            reject(() -> app.deleteList(list), "دارای کار");
        });
        story(8, () -> {
            eq(5,app.tasks(list).size(),"list tasks");
            eq(Priority.HIGH,find(first).priority(),"priority");
            eq(TODAY.plusDays(1),find(first).deadline(),"due");
            eq(null,find(noDue).deadline(),"optional due");
            long blank = app.createList("Blank");
            eq(List.of(),app.tasks(blank),"empty list");
        });
        story(9, () -> {
            Task before = find(first);
            reject(() -> app.editTask(first,"Changed",Priority.LOW,true,TODAY.minusDays(1)), "مهلت");
            eq(before,find(first),"invalid due must be atomic");
            reject(() -> app.editTask(first," ",Priority.LOW,true,null),"عنوان");
            eq(before,find(first),"invalid title atomic");
            app.editTask(first,"Renamed",null,false,null);
            eq("Renamed",find(first).title().value(),"partial title edit");
            eq(before.deadline(),find(first).deadline(),"retain due");
            app.editTask(noDue,null,Priority.HIGH,true,TODAY.plusDays(3));
            app.editTask(noDue,null,null,true,null);
            eq(null,find(noDue).deadline(),"remove due");
            eq(Priority.HIGH,find(noDue).priority(),"partial priority edit");
        });
        story(10, () -> {
            app.changeStatus(fourth,TaskStatus.DONE);
            eq(4L,remaining(list),"remaining decremented");
            reject(() -> app.editTask(fourth,"bad",null,false,null),"انجام‌شده");
            reject(() -> app.changeStatus(fourth,TaskStatus.DONE),"وضعیت فعلی");
            app.changeStatus(fourth,TaskStatus.PENDING);
            eq(5L,remaining(list),"remaining incremented");
            app.changeStatus(fourth,TaskStatus.DONE);
            long onlyDone = app.createList("Only done");
            long done = app.addTask(onlyDone,"Done",Priority.LOW,null);
            app.changeStatus(done,TaskStatus.DONE);
            eq(0L,remaining(onlyDone),"zero pending not empty");
            reject(() -> app.deleteList(onlyDone),"دارای کار");
            check(app.deleteTask(done,true),"delete completed");
            app.deleteList(onlyDone);
        });
        story(11, () -> {
            check(!app.deleteTask(noDue,false),"cancel");
            eq(5,app.tasks(list).size(),"cancel unchanged");
            check(app.deleteTask(noDue,true),"delete pending");
            check(app.deleteTask(fourth,true),"delete done");
            reject(() -> app.deleteTask(noDue,true),"مورد یافت نشد");
            eq(3,app.tasks(list).size(),"two deleted");
        });
        story(12, () -> {
            eq(List.of(),app.overdue(),"due today not overdue");
            long other = app.createList("Other");
            long later = app.addTask(other,"Later",Priority.HIGH,TODAY.plusDays(2));
            long withoutDue = app.addTask(other,"No due",Priority.HIGH,null);
            long completed = app.addTask(other,"Complete",Priority.HIGH,TODAY);
            app.changeStatus(completed,TaskStatus.DONE);
            clock.set(TODAY.plusDays(3));
            List<OverdueTask> matches = app.overdue();
            eq(List.of(second,first,third,later),matches.stream().map(t -> t.task().id()).toList(),
                "sort by date then ID across lists, exclude done and null");
            eq("Other",matches.get(3).listName(),"list name");
            app.editTask(first,"Old due retained",null,false,null);
            eq(TODAY.plusDays(1),find(first).deadline(),"retaining existing overdue deadline is valid");
            app.logout(); app.login("bob",PASSWORD);
            eq(List.of(),app.lists(),"isolated list visibility");
            eq(List.of(),app.overdue(),"isolated overdue");
            long bobList=app.createList("Work"); // same name for different owner
            check(bobList != list,"unique list ID");
            List<Runnable> foreign = List.of(
                () -> app.tasks(list), () -> app.deleteList(list),
                () -> app.addTask(list,"x",Priority.LOW,null),
                () -> app.editTask(first,"x",null,false,null),
                () -> app.changeStatus(first,TaskStatus.DONE), () -> app.checkTask(first),
                () -> app.deleteTask(first,true), () -> app.deleteTask(first,false),
                () -> app.tasks(99999), () -> app.checkTask(99999));
            foreign.forEach(op -> reject(op,"مورد یافت نشد"));
            eq(1,app.lists().size(),"bob unchanged");
            app.logout(); app.login("alice",PASSWORD);
            eq("Old due retained",find(first).title().value(),"foreign mutations rejected");
            eq(TaskStatus.PENDING,find(first).status(),"foreign status rejected");
            eq(4,app.overdue().size(),"foreign delete rejected");
        });
        // CLI integration: both revisions must print the same deterministic transcript.
        String input = String.join("\n", "4","1","guest","12345678","2","guest","wrong","2","guest","12345678",
            "4","Office","5","7","1","A","4","7","1","A","1","2027-02-30","7","1","A","1","","8","1",
            "9","1","=","2","=","10","1","2","5","6","1","11","1","n","8","1","11","1","y","6","1","5","12","3","5","0","") ;
        StringWriter buffer = new StringWriter();
        new ConsoleUi(Main.application(new TestClock()),new StringReader(input),new PrintWriter(buffer,true)).run();
        String transcript = buffer.toString();
        for (String token : List.of("ابتدا وارد حساب شوید","ثبت‌نام موفق","نادرست","ورود موفق","باقی‌مانده: 0",
            "اولویت نامعتبر","تاریخ میلادی نامعتبر","بدون مهلت","کار ویرایش شد","وضعیت تغییر کرد","دارای کار",
            "حذف لغو شد","کار حذف شد","فهرست حذف شد","فهرستی وجود ندارد","کار عقب‌افتاده‌ای وجود ندارد","خروج موفق"))
            check(transcript.contains(token),"CLI token: " + token);
        System.out.println("PASS CLI integration");
        System.out.println("PASS " + checks + " assertions");
        if (args.length > 0) java.nio.file.Files.writeString(java.nio.file.Path.of(args[0]),transcript);
    }
}
