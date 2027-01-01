package ir.todo.model;

/** Expected rejection; user-facing message, no data changes. */
public final class DomainException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public DomainException(String message) { super(message); }
    public static DomainException notFound() { return new DomainException("مورد یافت نشد"); }
}
