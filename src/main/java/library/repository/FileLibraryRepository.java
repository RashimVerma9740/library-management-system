package library.repository;

import library.model.Book;
import library.model.DVD;
import library.model.LibraryItem;
import library.model.Loan;
import library.model.Magazine;
import library.model.Member;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores everything in one human-readable text file, one record per line:
 * <pre>
 * ITEM|BOOK|1|Title|Author|ISBN|true
 * ITEM|DVD|2|Title|Director|minutes|true
 * ITEM|MAGAZINE|3|Title|Publisher|Issue|true
 * MEMBER|1|Name
 * LOAN|itemId|memberId|loanDate|dueDate|returnDate-or-dash
 * </pre>
 * The pipe character is replaced in text fields so it can act as a separator.
 */
public class FileLibraryRepository implements LibraryRepository {

    private static final String SEP = "|";
    private final Path file;

    public FileLibraryRepository(Path file) {
        this.file = file;
    }

    @Override
    public LibraryData load() throws IOException {
        List<LibraryItem> items = new ArrayList<>();
        List<Member> members = new ArrayList<>();
        List<Loan> loans = new ArrayList<>();

        if (!Files.exists(file)) {
            return new LibraryData(items, members, loans);
        }

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            try {
                String[] p = line.split("\\|", -1);
                switch (p[0]) {
                    case "ITEM" -> items.add(parseItem(p));
                    case "MEMBER" -> members.add(new Member(Integer.parseInt(p[1]), p[2]));
                    case "LOAN" -> loans.add(new Loan(
                            Integer.parseInt(p[1]), Integer.parseInt(p[2]),
                            LocalDate.parse(p[3]), LocalDate.parse(p[4]),
                            p[5].equals("-") ? null : LocalDate.parse(p[5])));
                    default -> throw new IllegalArgumentException("Unknown record type " + p[0]);
                }
            } catch (RuntimeException e) {
                throw new IOException("Corrupt data file at line " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return new LibraryData(items, members, loans);
    }

    private LibraryItem parseItem(String[] p) {
        int id = Integer.parseInt(p[2]);
        LibraryItem item = switch (p[1]) {
            case "BOOK" -> new Book(id, p[3], p[4], p[5]);
            case "DVD" -> new DVD(id, p[3], p[4], Integer.parseInt(p[5]));
            case "MAGAZINE" -> new Magazine(id, p[3], p[4], p[5]);
            default -> throw new IllegalArgumentException("Unknown item type " + p[1]);
        };
        item.setAvailable(Boolean.parseBoolean(p[6]));
        return item;
    }

    @Override
    public void save(LibraryData data) throws IOException {
        List<String> lines = new ArrayList<>();
        for (LibraryItem item : data.items()) {
            lines.add(serialiseItem(item));
        }
        for (Member m : data.members()) {
            lines.add(String.join(SEP, "MEMBER", String.valueOf(m.getId()), clean(m.getName())));
        }
        for (Loan l : data.loans()) {
            lines.add(String.join(SEP, "LOAN",
                    String.valueOf(l.getItemId()), String.valueOf(l.getMemberId()),
                    l.getLoanDate().toString(), l.getDueDate().toString(),
                    l.getReturnDate() == null ? "-" : l.getReturnDate().toString()));
        }

        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        // Write to a temporary file first, then replace: a crash mid-write cannot corrupt the real file.
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(tmp, lines, StandardCharsets.UTF_8);
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    private String serialiseItem(LibraryItem item) {
        String extra = switch (item) {
            case Book b -> b.getIsbn();
            case DVD d -> String.valueOf(d.getDurationMinutes());
            case Magazine m -> m.getIssue();
            default -> throw new IllegalArgumentException("Unsupported item type: " + item.getType());
        };
        return String.join(SEP, "ITEM", item.getType().name(), String.valueOf(item.getId()),
                clean(item.getTitle()), clean(item.getCreator()), clean(extra),
                String.valueOf(item.isAvailable()));
    }

    private String clean(String text) {
        return text.replace("|", "/").replace("\n", " ").replace("\r", " ").trim();
    }
}
