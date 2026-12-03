package library;

import library.exception.LibraryException;
import library.repository.FileLibraryRepository;
import library.repository.LibraryRepository;
import library.service.LibraryService;
import library.ui.ConsoleMenu;

import java.nio.file.Path;

/** Entry point: wires the layers together (repository -> service -> UI). */
public class Main {
    public static void main(String[] args) {
        LibraryRepository repository = new FileLibraryRepository(Path.of("data", "library.txt"));
        try {
            LibraryService service = new LibraryService(repository);
            new ConsoleMenu(service).run();
        } catch (LibraryException e) {
            System.err.println("Startup failed: " + e.getMessage());
        }
    }
}
