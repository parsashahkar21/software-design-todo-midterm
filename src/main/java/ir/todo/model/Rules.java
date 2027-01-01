package ir.todo.model;

import java.time.LocalDate;

public final class Rules {
    private Rules() {}
    public static String normalized(String raw, int max, String label) {
        String value = raw == null ? "" : raw.strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > max)
            throw new DomainException(label + " نامعتبر است");
        return value;
    }
    public static void password(String raw) {
        if (raw == null || raw.codePointCount(0, raw.length()) < 8)
            throw new DomainException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد");
    }
    public static void deadline(LocalDate value, LocalDate today) {
        if (value != null && value.isBefore(today))
            throw new DomainException("مهلت باید امروز یا پس از آن باشد");
    }
    public static <T> T required(T value, String label) {
        if (value == null) throw new DomainException(label + " الزامی است");
        return value;
    }
}
