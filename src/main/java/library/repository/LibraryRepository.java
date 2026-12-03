package library.repository;

import java.io.IOException;

/**
 * ABSTRACTION / DEPENDENCY INVERSION: the service depends on this interface,
 * not on a concrete storage technology. Swapping the text file for SQLite
 * later means writing one new class; the service and UI stay untouched.
 */
public interface LibraryRepository {
    LibraryData load() throws IOException;

    void save(LibraryData data) throws IOException;
}
