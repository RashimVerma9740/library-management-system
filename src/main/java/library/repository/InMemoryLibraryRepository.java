package library.repository;

import java.util.ArrayList;

/** Keeps data in memory only. Used by the unit tests so they never touch the disk. */
public class InMemoryLibraryRepository implements LibraryRepository {

    private LibraryData stored = new LibraryData(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

    @Override
    public LibraryData load() {
        return stored;
    }

    @Override
    public void save(LibraryData data) {
        stored = data;
    }
}
