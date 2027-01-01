package ir.todo.repository;
import ir.todo.model.*;
import java.util.*;

/** Storage contract; failures throw ir.todo.error.DataAccessException. */
public interface ListRepository {
    /** Empty means ID absent, not a storage failure. */
    Optional<TaskList> findById(long id);
    /** Immutable snapshot of owner's lists; empty means no matches. Order unspecified. */
    List<TaskList> findByOwner(long ownerId);
    /** Atomically stores a new list with a positive unique ID. */
    TaskList insert(long ownerId, ListName name);
    /** Atomically removes existing ID; missing ID or storage failure throws DataAccessException. */
    void delete(long id);
}
