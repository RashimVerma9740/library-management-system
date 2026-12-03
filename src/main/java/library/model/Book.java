package library.model;

public class Book extends LibraryItem {

    private static final int LOAN_PERIOD_DAYS = 21;
    private static final double DAILY_FEE = 0.50;

    private final String author;
    private final String isbn;

    public Book(int id, String title, String author, String isbn) {
        super(id, title);
        this.author = requireText(author, "Author");
        this.isbn = requireText(isbn, "ISBN");
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    @Override
    public ItemType getType() {
        return ItemType.BOOK;
    }

    @Override
    public String getCreator() {
        return author;
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }

    /** POLYMORPHISM: books charge 0.50 per day late. */
    @Override
    public double calculateLateFee(int daysLate) {
        return Math.max(0, daysLate) * DAILY_FEE;
    }

    @Override
    public String describe() {
        return "\"" + getTitle() + "\" by " + author + " (ISBN " + isbn + ")";
    }
}
