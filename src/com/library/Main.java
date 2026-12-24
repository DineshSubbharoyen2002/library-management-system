package com.library;

import com.library.factory.PatronFactory;
import com.library.model.Book;
import com.library.model.Branch;
import com.library.model.LoanRecord;
import com.library.model.Patron;
import com.library.observer.ConsoleNotifier;
import com.library.service.LibrarySystem;
import com.library.service.RecommendationService;
import com.library.service.ReservationService;
import com.library.strategy.AuthorRecommendationStrategy;
import com.library.strategy.AuthorSearchStrategy;
import com.library.strategy.GenreRecommendationStrategy;
import com.library.strategy.IsbnSearchStrategy;
import com.library.strategy.TitleSearchStrategy;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        ReservationService reservationService = new ReservationService();
        reservationService.addObserver(new ConsoleNotifier());

        LibrarySystem library = new LibrarySystem(reservationService);

        library.addBranch(new Branch("B1", "Central Library", "Downtown"));
        library.addBranch(new Branch("B2", "Eastside Branch", "East End"));

        library.addBook("B1", new Book("978-0132350884", "Clean Code", "Robert C. Martin", 2008, "Software"));
        library.addBook("B1", new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2018, "Software"));
        library.addBook("B1", new Book("978-0201633610", "Design Patterns", "Erich Gamma", 1994, "Software"));
        library.addBook("B1", new Book("978-0451524935", "1984", "George Orwell", 1949, "Fiction"));
        library.addBook("B2", new Book("978-0135957059", "The Pragmatic Programmer", "Andrew Hunt", 2019, "Software"));
        library.addBook("B2", new Book("978-0137081073", "The Clean Coder", "Robert C. Martin", 2011, "Software"));
        library.addBook("B2", new Book("978-0451526342", "Animal Farm", "George Orwell", 1945, "Fiction"));
        library.addBook("B2", new Book("978-0000000001", "Temp Draft", "Unknown", 2020, "General"));

        library.updateBook("B1", "978-0201633610", "Design Patterns", "Gang of Four", 1994, "Software");
        library.removeBook("B2", "978-0000000001");

        Patron alice = PatronFactory.createPatron("REGULAR", "P1", "Alice Rao", "alice@example.com", "9876543210");
        alice.addPreferredGenre("Software");
        Patron bob = PatronFactory.createPatron("PREMIUM", "P2", "Bob Verma", "bob@example.com", "9123456780");
        bob.addPreferredGenre("Fiction");

        library.addPatron(alice);
        library.addPatron(bob);
        library.updatePatron("P1", "Alice Rao", "alice.rao@example.com", "9876543211");

        System.out.println("\n--- Search by Title: 'Clean' ---");
        printBooks(library.searchBooks(new TitleSearchStrategy(), "Clean"));

        System.out.println("\n--- Search by Author: 'Orwell' ---");
        printBooks(library.searchBooks(new AuthorSearchStrategy(), "Orwell"));

        System.out.println("\n--- Search by ISBN: '978-0134685991' ---");
        printBooks(library.searchBooks(new IsbnSearchStrategy(), "978-0134685991"));

        System.out.println("\n--- Lending & Reservation ---");
        library.checkoutBook("P1", "B1", "978-0132350884");
        library.checkoutBook("P2", "B1", "978-0132350884");
        library.reserveBook("P2", "978-0132350884");

        System.out.println("\n--- Central Library Inventory ---");
        System.out.println("Available:");
        printBooks(library.getAvailableBooks("B1"));
        System.out.println("Borrowed:");
        printBooks(library.getBorrowedBooks("B1"));

        System.out.println("\n--- Return & Notification ---");
        library.returnBook("P1", "B1", "978-0132350884");

        System.out.println("\n--- Branch Transfer ---");
        library.transferBook("978-0451524935", "B1", "B2");
        System.out.println("Eastside Branch Books:");
        printBooks(List.copyOf(library.getBranch("B2").getAllBooks()));

        System.out.println("\n--- Alice Borrowing History ---");
        for (LoanRecord record : library.getBorrowingHistory("P1")) {
            System.out.println("  " + record);
        }

        RecommendationService recommendationService = new RecommendationService(new GenreRecommendationStrategy());
        System.out.println("\n--- Genre Recommendations for Alice ---");
        printBooks(recommendationService.getRecommendations(alice, library.getAllBooks(), 3));

        recommendationService.setStrategy(new AuthorRecommendationStrategy());
        System.out.println("\n--- Author Recommendations for Alice ---");
        printBooks(recommendationService.getRecommendations(alice, library.getAllBooks(), 3));
    }

    private static void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (Book book : books) {
            System.out.println("  " + book);
        }
    }
}
