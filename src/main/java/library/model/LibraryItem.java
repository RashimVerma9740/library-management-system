package library.model;

/**
 * ABSTRACTION + INHERITANCE: common state and behaviour of every item lives
 * here once. Subclasses (Book, DVD, Magazine) only add what is different.
 * The class is abstract because a generic "item" never exists on its own.
 *
 * ENCAPSULATION: all fields are private; the title is validated in one place
 * (setTitle) and availability can only change through checkOut()/checkIn().
 */
public abstract class LibraryItem implements Borrowable {

    private final int id;
    private String title;
    private boolean available = true;

    protected LibraryItem(int id, String title) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive.");
        }
        this.id = id;
        setTitle(title);
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = requireText(title, "Title");
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    /** Used only when restoring saved data from storage. */
    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public void checkOut() {
        if (!available) {
            throw new IllegalStateException("Item " + id + " is already checked out.");
        }
        available = false;
    }

    @Override
    public void checkIn() {
        if (available) {
            throw new IllegalStateException("Item " + id + " is not checked out.");
        }
        available = true;
    }

    /** Each subclass says what kind of item it is. */
    public abstract ItemType getType();

    /** Author / director / publisher - the "creator" differs per type. */
    public abstract String getCreator();

    /** One-line description; each subclass formats its own details. */
    public abstract String describe();

    public boolean matches(String keyword) {
        String k = keyword.toLowerCase();
        return title.toLowerCase().contains(k) || getCreator().toLowerCase().contains(k);
    }

    /** Shared validation helper for subclasses. */
    protected static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be empty.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return String.format("[%d] %-8s %s - %s", id, getType(), describe(),
                available ? "Available" : "ON LOAN");
    }
}
