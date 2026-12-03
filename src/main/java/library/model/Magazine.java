package library.model;

public class Magazine extends LibraryItem {

    private static final int LOAN_PERIOD_DAYS = 7;
    private static final double DAILY_FEE = 0.25;

    private final String publisher;
    private final String issue;

    public Magazine(int id, String title, String publisher, String issue) {
        super(id, title);
        this.publisher = requireText(publisher, "Publisher");
        this.issue = requireText(issue, "Issue");
    }

    public String getPublisher() {
        return publisher;
    }

    public String getIssue() {
        return issue;
    }

    @Override
    public ItemType getType() {
        return ItemType.MAGAZINE;
    }

    @Override
    public String getCreator() {
        return publisher;
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }

    /** POLYMORPHISM: magazines charge 0.25 per day late. */
    @Override
    public double calculateLateFee(int daysLate) {
        return Math.max(0, daysLate) * DAILY_FEE;
    }

    @Override
    public String describe() {
        return "\"" + getTitle() + "\" (" + issue + ", " + publisher + ")";
    }
}
