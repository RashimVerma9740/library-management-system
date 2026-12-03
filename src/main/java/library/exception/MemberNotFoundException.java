package library.exception;

public class MemberNotFoundException extends LibraryException {
    public MemberNotFoundException(int memberId) {
        super("No member found with ID " + memberId + ".");
    }
}
