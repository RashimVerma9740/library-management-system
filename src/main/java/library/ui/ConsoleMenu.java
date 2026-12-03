package library.ui;

import library.exception.LibraryException;
import library.model.LibraryItem;
import library.model.Loan;
import library.model.Member;
import library.service.LibraryService;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Presentation layer: only reads input and prints output. Every rule is
 * delegated to LibraryService. Expected errors (LibraryException) are caught
 * here and shown as friendly messages instead of crashing the program.
 */
public class ConsoleMenu {

    private final LibraryService service;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(LibraryService service) {
        this.service = service;
    }

    public void run() {
        System.out.println("=== Library Management System ===");
        boolean running = true;
        try {
            while (running) {
                printMenu();
                int choice = readInt("Choose an option: ");
                try {
                    running = handle(choice);
                } catch (LibraryException | IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed.");
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("""

                --- MENU ---
                 1) Add book            7) List members
                 2) Add DVD             8) Borrow item
                 3) Add magazine        9) Return item
                 4) List all items     10) Show active loans
                 5) Search items       11) Show overdue loans
                 6) Register member    12) Load sample data
                 0) Exit""");
    }

    private boolean handle(int choice) throws LibraryException {
        switch (choice) {
            case 0 -> {
                return false;
            }
            case 1 -> {
                LibraryItem i = service.addBook(readLine("Title: "), readLine("Author: "), readLine("ISBN: "));
                System.out.println("Added: " + i);
            }
            case 2 -> {
                LibraryItem i = service.addDvd(readLine("Title: "), readLine("Director: "),
                        readInt("Duration (minutes): "));
                System.out.println("Added: " + i);
            }
            case 3 -> {
                LibraryItem i = service.addMagazine(readLine("Title: "), readLine("Publisher: "),
                        readLine("Issue: "));
                System.out.println("Added: " + i);
            }
            case 4 -> printItems(service.getAllItems());
            case 5 -> printItems(service.searchItems(readLine("Search keyword: ")));
            case 6 -> System.out.println("Registered: " + service.registerMember(readLine("Name: ")));
            case 7 -> printMembers();
            case 8 -> borrow();
            case 9 -> giveBack();
            case 10 -> printLoans(service.getActiveLoans(), "No active loans.");
            case 11 -> {
                int days = readInt("Check overdue as of how many days from today? (0 = today): ");
                printLoans(service.getOverdueLoans(LocalDate.now().plusDays(days)), "No overdue loans.");
            }
            case 12 -> {
                service.loadSampleData();
                System.out.println("Sample data loaded.");
            }
            default -> System.out.println("Unknown option, please try again.");
        }
        return true;
    }

    private void borrow() throws LibraryException {
        int itemId = readInt("Item ID: ");
        int memberId = readInt("Member ID: ");
        Loan loan = service.borrowItem(itemId, memberId, LocalDate.now());
        System.out.println("Borrowed. Due date: " + loan.getDueDate());
    }

    private void giveBack() throws LibraryException {
        int itemId = readInt("Item ID: ");
        int days = readInt("Simulate returning how many days from today? (0 = today): ");
        double fee = service.returnItem(itemId, LocalDate.now().plusDays(days));
        System.out.println("Returned. Late fee: " + String.format(Locale.ROOT, "%.2f", fee) + " EUR");
    }

    private void printItems(List<LibraryItem> items) {
        if (items.isEmpty()) {
            System.out.println("No items found.");
            return;
        }
        items.forEach(System.out::println);
    }

    private void printMembers() {
        List<Member> members = service.getAllMembers();
        if (members.isEmpty()) {
            System.out.println("No members registered.");
            return;
        }
        for (Member m : members) {
            System.out.println(m + " (active loans: " + service.countActiveLoans(m.getId()) + ")");
        }
    }

    private void printLoans(List<Loan> loans, String emptyMessage) {
        if (loans.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (Loan l : loans) {
            String title;
            String name;
            try {
                title = service.findItem(l.getItemId()).getTitle();
                name = service.findMember(l.getMemberId()).getName();
            } catch (LibraryException e) {
                title = "item " + l.getItemId();
                name = "member " + l.getMemberId();
            }
            System.out.println("\"" + title + "\" -> " + name + " | borrowed " + l.getLoanDate()
                    + " | due " + l.getDueDate());
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt).trim();
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
}
