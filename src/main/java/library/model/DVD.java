package library.model;

public class DVD extends LibraryItem {

    private static final int LOAN_PERIOD_DAYS = 7;
    private static final double DAILY_FEE = 1.00;
    private static final double MAX_FEE = 20.00;

    private final String director;
    private final int durationMinutes;

    public DVD(int id, String title, String director, int durationMinutes) {
        super(id, title);
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be positive.");
        }
        this.director = requireText(director, "Director");
        this.durationMinutes = durationMinutes;
    }

    public String getDirector() {
        return director;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    @Override
    public ItemType getType() {
        return ItemType.DVD;
    }

    @Override
    public String getCreator() {
        return director;
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }

    /** POLYMORPHISM: DVDs charge 1.00 per day late, capped at 20.00. */
    @Override
    public double calculateLateFee(int daysLate) {
        return Math.min(MAX_FEE, Math.max(0, daysLate) * DAILY_FEE);
    }

    @Override
    public String describe() {
        return "\"" + getTitle() + "\" directed by " + director + " (" + durationMinutes + " min)";
    }
}
