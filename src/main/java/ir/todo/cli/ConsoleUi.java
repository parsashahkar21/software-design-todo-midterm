package ir.todo.cli;

import ir.todo.model.*;
import ir.todo.error.DataAccessException;
import ir.todo.service.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Menu, input parsing, confirmation and display only. */
public final class ConsoleUi {
    private final Actions actions;
    private final BufferedReader in;
    private final PrintWriter out;
    public ConsoleUi(Actions actions, Reader in, PrintWriter out) {
        this.actions = actions; this.in = new BufferedReader(in); this.out = out;
    }
    public void run() throws IOException {
        out.println("مدیریت کارهای روزانه — To Do List");
        try {
            while (true) {
                out.println("\n" + (actions.loggedIn() ? "کاربر واردشده" : "مهمان"));
                out.println("1 ثبت‌نام | 2 ورود | 3 خروج از حساب | 4 ایجاد فهرست | 5 مشاهده فهرست‌ها | 6 حذف فهرست");
                out.println("7 افزودن کار | 8 مشاهده کارها | 9 ویرایش کار | 10 تغییر وضعیت | 11 حذف کار | 12 کارهای عقب‌افتاده | 0 پایان");
                String option = ask("انتخاب: ").strip();
                if (option.equals("0")) { out.println("خدانگهدار"); break; }
                try { execute(option); }
                catch (DomainException e) { out.println("خطا: " + e.getMessage()); }
                catch (DataAccessException e) { out.println("خطا: دسترسی به داده‌ها ناموفق بود"); }
            }
        } catch (EOFException e) { out.println("\nپایان ورودی؛ عملیات ناقص ثبت نشد."); }
        out.flush();
    }
    private void execute(String option) throws IOException {
        switch (option) {
            case "1" -> { actions.register(ask("نام کاربری: "), ask("رمز عبور: ")); out.println("ثبت‌نام موفق"); }
            case "2" -> { actions.login(ask("نام کاربری: "), ask("رمز عبور: ")); out.println("ورود موفق"); }
            case "3" -> { actions.logout(); out.println("خروج موفق"); }
            case "4" -> { actions.requireLogin(); out.println("فهرست ساخته شد. شناسه: " + actions.createList(ask("نام فهرست: "))); }
            case "5" -> showLists();
            case "6" -> { actions.requireLogin(); actions.deleteList(id("شناسه فهرست: ")); out.println("فهرست حذف شد"); }
            case "7" -> addTask();
            case "8" -> showTasks();
            case "9" -> editTask();
            case "10" -> { actions.requireLogin(); long id = id("شناسه کار: "); actions.checkTask(id);
                actions.changeStatus(id, status(ask("وضعیت (1 انجام‌نشده، 2 انجام‌شده): "))); out.println("وضعیت تغییر کرد"); }
            case "11" -> deleteTask();
            case "12" -> showOverdue();
            default -> throw new DomainException("گزینه نامعتبر است");
        }
    }
    private void showLists() {
        List<ListSummary> lists = actions.lists();
        if (lists.isEmpty()) out.println("فهرستی وجود ندارد");
        for (ListSummary item : lists)
            out.printf("شناسه: %d | نام: %s | باقی‌مانده: %d%n", item.id(), item.name(), item.remaining());
    }
    private void addTask() throws IOException {
        actions.requireLogin();
        long listId = id("شناسه فهرست: ");
        actions.tasks(listId); // Resolve ownership before reading additional values.
        String title = ask("عنوان: ");
        Priority priority = priority(ask("اولویت (1 کم، 2 متوسط، 3 زیاد): "));
        LocalDate deadline = deadline(ask("مهلت YYYY-MM-DD (خالی: بدون مهلت): "));
        out.println("کار ساخته شد. شناسه: " + actions.addTask(listId, title, priority, deadline));
    }
    private void showTasks() throws IOException {
        actions.requireLogin();
        List<Task> tasks = actions.tasks(id("شناسه فهرست: "));
        if (tasks.isEmpty()) out.println("فهرست خالی است");
        tasks.forEach(t -> out.println(describe(t)));
    }
    private void editTask() throws IOException {
        actions.requireLogin();
        long id = id("شناسه کار: ");
        actions.checkTask(id);
        String title = ask("عنوان جدید (= بدون تغییر): ");
        String p = ask("اولویت (1 کم، 2 متوسط، 3 زیاد، = بدون تغییر): ").strip();
        String due = ask("مهلت YYYY-MM-DD (= بدون تغییر، خالی: حذف): ").strip();
        actions.editTask(id, title.equals("=") ? null : title, p.equals("=") ? null : priority(p),
            !due.equals("="), due.equals("=") ? null : deadline(due));
        out.println("کار ویرایش شد");
    }
    private void deleteTask() throws IOException {
        actions.requireLogin();
        long id = id("شناسه کار: ");
        actions.checkTask(id);
        String answer = ask("حذف قطعی؟ (y/n): ").strip();
        if (!answer.equalsIgnoreCase("y") && !answer.equalsIgnoreCase("n"))
            throw new DomainException("تأیید نامعتبر است؛ حذف انجام نشد");
        out.println(actions.deleteTask(id, answer.equalsIgnoreCase("y")) ? "کار حذف شد" : "حذف لغو شد");
    }
    private void showOverdue() {
        List<OverdueTask> tasks = actions.overdue();
        if (tasks.isEmpty()) out.println("کار عقب‌افتاده‌ای وجود ندارد");
        tasks.forEach(t -> out.println("فهرست: " + t.listName() + " | " + describe(t.task())));
    }
    private static String describe(Task t) {
        return "شناسه: " + t.id() + " | عنوان: " + t.title().value() + " | اولویت: " + t.priority().label()
            + " | مهلت: " + (t.deadline() == null ? "بدون مهلت" : t.deadline()) + " | وضعیت: " + t.status().label();
    }
    private String ask(String prompt) throws IOException {
        out.print(prompt); out.flush();
        String line = in.readLine();
        if (line == null) throw new EOFException();
        return line;
    }
    private long id(String prompt) throws IOException {
        try { return Long.parseLong(ask(prompt).strip()); }
        catch (NumberFormatException e) { throw new DomainException("شناسه نامعتبر است"); }
    }
    private static Priority priority(String raw) {
        return switch (raw.strip()) {
            case "1", "کم" -> Priority.LOW;
            case "2", "متوسط" -> Priority.MEDIUM;
            case "3", "زیاد" -> Priority.HIGH;
            default -> throw new DomainException("اولویت نامعتبر است");
        };
    }
    private static TaskStatus status(String raw) {
        return switch (raw.strip()) {
            case "1" -> TaskStatus.PENDING;
            case "2" -> TaskStatus.DONE;
            default -> throw new DomainException("وضعیت نامعتبر است");
        };
    }
    private static LocalDate deadline(String raw) {
        String value = raw.strip();
        if (value.isEmpty()) return null;
        try {
            if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw new DateTimeParseException("format", value, 0);
            LocalDate date = LocalDate.parse(value);
            if (date.getYear() < 1) throw new DateTimeParseException("year", value, 0);
            return date;
        } catch (DateTimeParseException e) { throw new DomainException("تاریخ میلادی نامعتبر است"); }
    }
}
