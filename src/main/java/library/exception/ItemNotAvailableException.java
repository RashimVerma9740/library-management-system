package library.exception;

public class ItemNotAvailableException extends LibraryException {
    public ItemNotAvailableException(String title) {
        super("\"" + title + "\" is currently on loan.");
    }
}
