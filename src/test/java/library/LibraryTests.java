package library;

import library.exception.ItemNotAvailableException;
import library.exception.ItemNotFoundException;
import library.exception.LibraryException;
import library.exception.LoanLimitExceededException;
import library.exception.MemberNotFoundException;
import library.model.Book;
import library.model.DVD;
import library.model.Loan;
import library.model.Magazine;
import library.repository.FileLibraryRepository;
import library.repository.InMemoryLibraryRepository;
import library.service.LibraryService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Tiny dependency-free test runner (no JUnit needed).
 * Run with: java -cp out library.LibraryTests
 */
public class LibraryTests {

    private static int passed = 0;
    private static int failed = 0;
    private static final LocalDate DAY = LocalDate.of(2026, 1, 1);

    interface Action {
        void run() throws Exception;
    }

    static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    static void expectThrows(String name, Class<? extends Exception> type, Action action) {
        try {
            action.run();
            check(name + " (no exception thrown)", false);
        } catch (Exception e) {
            check(name, type.isInstance(e));
        }
    }

    static boolean near(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }

    static LibraryService newService() throws LibraryException {
        return new LibraryService(new InMemoryLibraryRepository());
    }

    public static void main(String[] args) throws Exception {
        // --- polymorphic late fees ---
        check("Book fee: 4 days late = 2.00", near(new Book(1, "T", "A", "I").calculateLateFee(4), 2.0));
        check("Magazine fee: 4 days late = 1.00", near(new Magazine(1, "T", "P", "I").calculateLateFee(4), 1.0));
        check("DVD fee: 4 days late = 4.00", near(new DVD(1, "T", "D", 90).calculateLateFee(4), 4.0));
        check("DVD fee is capped at 20.00", near(new DVD(1, "T", "D", 90).calculateLateFee(100), 20.0));
        check("No fee when on time", near(new Book(1, "T", "A", "I").calculateLateFee(0), 0.0));

        // --- validation / encapsulation ---
        expectThrows("Blank title rejected", IllegalArgumentException.class, () -> new Book(1, " ", "A", "I"));
        expectThrows("Negative duration rejected", IllegalArgumentException.class, () -> new DVD(1, "T", "D", -5));

        // --- borrowing rules ---
        LibraryService s = newService();
        Book book = s.addBook("Clean Code", "Robert Martin", "123");
        DVD dvd = s.addDvd("Inception", "Nolan", 148);
        int alice = s.registerMember("Alice").getId();
        int ben = s.registerMember("Ben").getId();

        Loan loan = s.borrowItem(book.getId(), alice, DAY);
        check("Borrow marks item unavailable", !book.isAvailable());
        check("Book due date is 21 days later", loan.getDueDate().equals(DAY.plusDays(21)));
        expectThrows("Borrowing an item on loan fails", ItemNotAvailableException.class,
                () -> s.borrowItem(book.getId(), ben, DAY));
        expectThrows("Unknown member rejected", MemberNotFoundException.class,
                () -> s.borrowItem(dvd.getId(), 999, DAY));
        expectThrows("Unknown item rejected", ItemNotFoundException.class,
                () -> s.borrowItem(999, alice, DAY));

        // --- loan limit ---
        LibraryService limited = newService();
        int member = limited.registerMember("Carla").getId();
        int[] ids = new int[4];
        for (int i = 0; i < 4; i++) {
            ids[i] = limited.addBook("Book " + i, "Author", "ISBN" + i).getId();
        }
        for (int i = 0; i < LibraryService.MAX_ACTIVE_LOANS; i++) {
            limited.borrowItem(ids[i], member, DAY);
        }
        expectThrows("Loan limit enforced", LoanLimitExceededException.class,
                () -> limited.borrowItem(ids[3], member, DAY));

        // --- returning ---
        double fee = s.returnItem(book.getId(), DAY.plusDays(25)); // due day 21 -> 4 days late
        check("Late return fee = 2.00", near(fee, 2.0));
        check("Return makes item available again", book.isAvailable());
        expectThrows("Returning an item not on loan fails", LibraryException.class,
                () -> s.returnItem(book.getId(), DAY.plusDays(30)));

        s.borrowItem(dvd.getId(), ben, DAY);
        check("DVD returned on time: no fee", near(s.returnItem(dvd.getId(), DAY.plusDays(7)), 0.0));

        // --- overdue + search ---
        s.borrowItem(book.getId(), alice, DAY);
        check("Overdue detected after due date", s.getOverdueLoans(DAY.plusDays(22)).size() == 1);
        check("Not overdue before due date", s.getOverdueLoans(DAY.plusDays(10)).isEmpty());
        check("Search is case-insensitive (author)", s.searchItems("MARTIN").size() == 1);

        // --- persistence round trip ---
        Path tmp = Files.createTempFile("library-test", ".txt");
        Files.delete(tmp);
        LibraryService first = new LibraryService(new FileLibraryRepository(tmp));
        Book saved = first.addBook("Saved | Book", "Someone", "999");
        int m = first.registerMember("Dana").getId();
        first.borrowItem(saved.getId(), m, DAY);

        LibraryService second = new LibraryService(new FileLibraryRepository(tmp));
        check("Items survive a restart", second.getAllItems().size() == 1);
        check("Loan survives a restart", second.getActiveLoans().size() == 1);
        check("Availability survives a restart", !second.findItem(saved.getId()).isAvailable());
        check("Pipe character handled in text", second.findItem(saved.getId()).getTitle().equals("Saved / Book"));
        check("New IDs continue after restart", second.addBook("Next", "A", "1").getId() == saved.getId() + 1);
        Files.deleteIfExists(tmp);

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
