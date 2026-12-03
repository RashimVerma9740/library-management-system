# Library Management System (Java, OOP)

B202 Advanced Programming - Individual Project, Gisma University of Applied Sciences

- **Author:** Rashim Verma  (Student ID: Gh1043798)
- **Video demonstration:** ADD VIDEO LINK HERE

## What it does
A console application that manages a small library: add books, DVDs and magazines, register members,
borrow and return items, calculate late fees and list overdue loans. Data is saved to a text file
and is restored on the next start.

## OOP principles and where to find them

| Principle | Where it is used |
|---|---|
| **Abstraction** | `LibraryItem` (abstract class), `Borrowable` and `LibraryRepository` (interfaces) |
| **Inheritance** | `Book`, `DVD`, `Magazine` extend `LibraryItem` |
| **Polymorphism** | `calculateLateFee()` and `getLoanPeriodDays()` behave differently per item type; the service calls them without knowing the concrete class |
| **Encapsulation** | Private fields, validation in constructors/setters, availability changed only via `checkOut()` / `checkIn()` |
| **Exception handling** | Custom checked exceptions in `library.exception` |
| **Dependency inversion** | `LibraryService` depends on the `LibraryRepository` interface (file-based and in-memory implementations) |

## Architecture (layers)
```
ui/ConsoleMenu  ->  service/LibraryService  ->  repository/LibraryRepository (interface)
                                                   |- FileLibraryRepository   (data/library.txt)
                                                   |- InMemoryLibraryRepository (tests)
model/  Borrowable, LibraryItem, Book, DVD, Magazine, Member, Loan, ItemType
exception/  LibraryException and its subclasses
```

## Business rules
| Item | Loan period | Late fee |
|---|---|---|
| Book | 21 days | 0.50 EUR / day |
| DVD | 7 days | 1.00 EUR / day (max 20.00) |
| Magazine | 7 days | 0.25 EUR / day |

A member can have at most **3** active loans.

## How to run (requires JDK 17 or newer, tested with 21)
From the project folder in Terminal:
```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out library.Main
```
Or open the folder in VS Code (Extension Pack for Java) and run `Main.java`.

Tip for demos: option **12** loads sample data. When returning an item or listing overdue loans you can
enter a number of days to simulate time passing, e.g. return a DVD 10 days from today to see a late fee.

## Tests
No external libraries are needed:
```bash
java -cp out library.LibraryTests
```
Covers fee calculation, validation, borrowing rules, loan limit, overdue detection, search and saving/loading.

## Data file format
`data/library.txt` (created automatically, ignored by Git) holds one pipe-separated record per line
(`ITEM|...`, `MEMBER|...`, `LOAN|...`).

## Possible future work
SQLite repository, GUI (JavaFX), reservations, member fines history, JUnit test suite.
