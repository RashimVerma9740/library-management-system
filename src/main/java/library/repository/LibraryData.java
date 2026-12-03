package library.repository;

import library.model.LibraryItem;
import library.model.Loan;
import library.model.Member;

import java.util.List;

/** A simple bundle of everything that gets saved and loaded together. */
public record LibraryData(List<LibraryItem> items, List<Member> members, List<Loan> loans) {
}
