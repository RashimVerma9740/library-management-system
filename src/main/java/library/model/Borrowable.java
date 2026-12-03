package library.model;

/**
 * INTERFACE: defines WHAT something that can be lent out must be able to do,
 * without saying HOW. Any future item type (e.g. AudioBook) only has to
 * implement this contract to work with the rest of the system.
 */
public interface Borrowable {
    int getLoanPeriodDays();

    double calculateLateFee(int daysLate);

    boolean isAvailable();

    void checkOut();

    void checkIn();
}
