package library.exception;

/**
 * Base class for all business-rule errors in the library system.
 * Design choice: a CHECKED exception, so the compiler forces callers
 * (e.g. the console menu) to handle expected failures such as
 * "item already borrowed" instead of letting the program crash.
 */
public class LibraryException extends Exception {
    public LibraryException(String message) {
        super(message);
    }

    public LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}
