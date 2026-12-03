package library.exception;

public class ItemNotFoundException extends LibraryException {
    public ItemNotFoundException(int itemId) {
        super("No item found with ID " + itemId + ".");
    }
}
