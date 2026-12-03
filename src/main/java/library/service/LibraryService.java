package library.service;

import library.exception.ItemNotAvailableException;
import library.exception.ItemNotFoundException;
import library.exception.LibraryException;
import library.exception.LoanLimitExceededException;
import library.exception.MemberNotFoundException;
import library.model.Book;
import library.model.DVD;
import library.model.LibraryItem;
import library.model.Loan;
import library.model.Magazine;
import library.model.Member;
import library.repository.LibraryData;
import library.repository.LibraryRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SERVICE LAYER: all business rules live here (loan limit, availability, fees).
 * The console UI never touches the data directly, and this class never prints
 * anything - that separation keeps each class focused on a single job
 * (Single Responsibility Principle) and makes the rules easy to unit-test.
 */
public class LibraryService {

    public static final int MAX_ACTIVE_LOANS = 3;

    private final LibraryRepository repository;
    private final Map<Integer, LibraryItem> items = new LinkedHashMap<>();
    private final Map<Integer, Member> members = new LinkedHashMap<>();
    private final List<Loan> loans = new ArrayList<>();
    private int nextItemId = 1;
    private int nextMemberId = 1;

    /** The repository is passed in (constructor injection), so tests can use an in-memory one. */
    public LibraryService(LibraryRepository repository) throws LibraryException {
        this.repository = repository;
        try {
            LibraryData data = repository.load();
            data.items().forEach(i -> items.put(i.getId(), i));
            data.members().forEach(m -> members.put(m.getId(), m));
            loans.addAll(data.loans());
        } catch (IOException e) {
            throw new LibraryException("Could not load library data: " + e.getMessage(), e);
        }
        nextItemId = items.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
        nextMemberId = members.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }

    // ---------- adding things ----------

    public Book addBook(String title, String author, String isbn) throws LibraryException {
        return register(new Book(nextItemId, title, author, isbn));
    }

    public DVD addDvd(String title, String director, int minutes) throws LibraryException {
        return register(new DVD(nextItemId, title, director, minutes));
    }

    public Magazine addMagazine(String title, String publisher, String issue) throws LibraryException {
        return register(new Magazine(nextItemId, title, publisher, issue));
    }

    public Member registerMember(String name) throws LibraryException {
        Member member = new Member(nextMemberId, name);
        nextMemberId++;
        members.put(member.getId(), member);
        save();
        return member;
    }

    private <T extends LibraryItem> T register(T item) throws LibraryException {
        nextItemId++;
        items.put(item.getId(), item);
        save();
        return item;
    }

    // ---------- lending ----------

    public Loan borrowItem(int itemId, int memberId, LocalDate today) throws LibraryException {
        LibraryItem item = findItem(itemId);
        Member member = findMember(memberId);

        if (!item.isAvailable()) {
            throw new ItemNotAvailableException(item.getTitle());
        }
        if (countActiveLoans(memberId) >= MAX_ACTIVE_LOANS) {
            throw new LoanLimitExceededException(member.getName(), MAX_ACTIVE_LOANS);
        }

        item.checkOut();
        // POLYMORPHISM in action: the due date depends on the real type of the item.
        Loan loan = new Loan(itemId, memberId, today, today.plusDays(item.getLoanPeriodDays()));
        loans.add(loan);
        save();
        return loan;
    }

    /** Returns the item and gives back the late fee that is owed (0 if on time). */
    public double returnItem(int itemId, LocalDate returnDate) throws LibraryException {
        LibraryItem item = findItem(itemId);
        Loan loan = loans.stream()
                .filter(l -> l.getItemId() == itemId && l.isActive())
                .findFirst()
                .orElseThrow(() -> new LibraryException("\"" + item.getTitle() + "\" is not currently on loan."));

        if (returnDate.isBefore(loan.getLoanDate())) {
            throw new LibraryException("Return date cannot be before the loan date.");
        }

        int daysLate = (int) ChronoUnit.DAYS.between(loan.getDueDate(), returnDate);
        double fee = item.calculateLateFee(daysLate); // POLYMORPHISM: each type has its own fee rule

        loan.markReturned(returnDate);
        item.checkIn();
        save();
        return fee;
    }

    // ---------- queries ----------

    public LibraryItem findItem(int id) throws ItemNotFoundException {
        LibraryItem item = items.get(id);
        if (item == null) {
            throw new ItemNotFoundException(id);
        }
        return item;
    }

    public Member findMember(int id) throws MemberNotFoundException {
        Member member = members.get(id);
        if (member == null) {
            throw new MemberNotFoundException(id);
        }
        return member;
    }

    public List<LibraryItem> getAllItems() {
        return List.copyOf(items.values());
    }

    public List<Member> getAllMembers() {
        return List.copyOf(members.values());
    }

    public List<LibraryItem> searchItems(String keyword) {
        return items.values().stream().filter(i -> i.matches(keyword)).toList();
    }

    public List<Loan> getActiveLoans() {
        return loans.stream().filter(Loan::isActive).toList();
    }

    public List<Loan> getOverdueLoans(LocalDate asOf) {
        return loans.stream().filter(l -> l.isOverdue(asOf)).toList();
    }

    public int countActiveLoans(int memberId) {
        return (int) loans.stream().filter(l -> l.getMemberId() == memberId && l.isActive()).count();
    }

    /** Adds example data so the application can be demonstrated quickly. */
    public void loadSampleData() throws LibraryException {
        addBook("Clean Code", "Robert C. Martin", "9780132350884");
        addBook("Effective Java", "Joshua Bloch", "9780134685991");
        addBook("Design Patterns", "Erich Gamma", "9780201633610");
        addDvd("The Matrix", "The Wachowskis", 136);
        addDvd("Inception", "Christopher Nolan", 148);
        addMagazine("National Geographic", "National Geographic Society", "Issue 12/2026");
        registerMember("Alice Becker");
        registerMember("Ben Okafor");
    }

    private void save() throws LibraryException {
        try {
            repository.save(new LibraryData(
                    new ArrayList<>(items.values()), new ArrayList<>(members.values()), new ArrayList<>(loans)));
        } catch (IOException e) {
            throw new LibraryException("Could not save library data: " + e.getMessage(), e);
        }
    }
}
