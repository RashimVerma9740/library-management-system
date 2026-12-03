package library.model;

import java.time.LocalDate;

/** Records one borrowing event. returnDate stays null while the loan is active. */
public class Loan {

    private final int itemId;
    private final int memberId;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(int itemId, int memberId, LocalDate loanDate, LocalDate dueDate) {
        this(itemId, memberId, loanDate, dueDate, null);
    }

    public Loan(int itemId, int memberId, LocalDate loanDate, LocalDate dueDate, LocalDate returnDate) {
        this.itemId = itemId;
        this.memberId = memberId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public int getItemId() {
        return itemId;
    }

    public int getMemberId() {
        return memberId;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isActive() {
        return returnDate == null;
    }

    public boolean isOverdue(LocalDate asOf) {
        return isActive() && asOf.isAfter(dueDate);
    }

    public void markReturned(LocalDate date) {
        this.returnDate = date;
    }
}
