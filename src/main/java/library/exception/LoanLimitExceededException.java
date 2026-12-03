package library.exception;

public class LoanLimitExceededException extends LibraryException {
    public LoanLimitExceededException(String memberName, int maxLoans) {
        super(memberName + " already has the maximum of " + maxLoans + " active loans.");
    }
}
