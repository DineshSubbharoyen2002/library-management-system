package com.library.service;

import com.library.model.Book;
import com.library.model.BookStatus;
import com.library.model.Branch;
import com.library.model.LoanRecord;
import com.library.model.Patron;
import com.library.strategy.SearchStrategy;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class LibrarySystem {
    private static final Logger logger = Logger.getLogger(LibrarySystem.class.getName());

    private final Map<String, Branch> branches = new HashMap<>();
    private final Map<String, Patron> patrons = new HashMap<>();
    private final ReservationService reservationService;

    public LibrarySystem(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    public void addBranch(Branch branch) {
        if (branch == null) {
            throw new IllegalArgumentException("Branch cannot be null");
        }
        String key = branch.getId().toLowerCase();
        if (branches.containsKey(key)) {
            logger.warning(() -> "Branch already exists: " + branch.getId());
            return;
        }
        branches.put(key, branch);
        logger.info(() -> "Added branch: " + branch.getName() + " (" + branch.getId() + ")");
    }

    public Branch getBranch(String branchId) {
        if (branchId == null) {
            return null;
        }
        return branches.get(branchId.toLowerCase());
    }

    public Collection<Branch> getAllBranches() {
        return Collections.unmodifiableCollection(branches.values());
    }

    public boolean addBook(String branchId, Book book) {
        Branch branch = getBranch(branchId);
        if (branch == null) {
            logger.warning(() -> "Cannot add book, branch not found: " + branchId);
            return false;
        }
        boolean added = branch.addBook(book);
        if (added) {
            logger.info(() -> String.format("Added book '%s' to branch %s", book.getTitle(), branch.getName()));
        } else {
            logger.warning(() -> String.format("Book with ISBN %s already exists in branch %s",
                    book.getIsbn(), branch.getName()));
        }
        return added;
    }

    public boolean removeBook(String branchId, String isbn) {
        Branch branch = getBranch(branchId);
        if (branch == null) {
            logger.warning(() -> "Cannot remove book, branch not found: " + branchId);
            return false;
        }
        Book existing = branch.getBook(isbn);
        if (existing == null) {
            logger.warning(() -> String.format("Book %s not found in branch %s", isbn, branchId));
            return false;
        }
        if (!existing.isAvailable()) {
            logger.warning(() -> String.format("Cannot remove borrowed book %s from branch %s", isbn, branchId));
            return false;
        }
        branch.removeBook(isbn);
        logger.info(() -> String.format("Removed book '%s' from branch %s", existing.getTitle(), branch.getName()));
        return true;
    }

    public boolean updateBook(String branchId, String isbn, String title, String author, int year, String genre) {
        Branch branch = getBranch(branchId);
        if (branch == null) {
            logger.warning(() -> "Cannot update book, branch not found: " + branchId);
            return false;
        }
        Book book = branch.getBook(isbn);
        if (book == null) {
            logger.warning(() -> String.format("Cannot update, book %s not found in branch %s", isbn, branchId));
            return false;
        }
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublicationYear(year);
        book.setGenre(genre);
        logger.info(() -> String.format("Updated book %s in branch %s", isbn, branch.getName()));
        return true;
    }

    public List<Book> getAllBooks() {
        List<Book> all = new ArrayList<>();
        for (Branch branch : branches.values()) {
            all.addAll(branch.getAllBooks());
        }
        return all;
    }

    public List<Book> getAvailableBooks(String branchId) {
        Branch branch = getBranch(branchId);
        return branch == null ? List.of() : branch.getAvailableBooks();
    }

    public List<Book> getBorrowedBooks(String branchId) {
        Branch branch = getBranch(branchId);
        return branch == null ? List.of() : branch.getBorrowedBooks();
    }

    public List<Book> searchBooks(SearchStrategy strategy, String query) {
        return strategy.search(getAllBooks(), query);
    }

    public List<Book> searchBooksInBranch(String branchId, SearchStrategy strategy, String query) {
        Branch branch = getBranch(branchId);
        if (branch == null) {
            logger.warning(() -> "Branch not found for search: " + branchId);
            return List.of();
        }
        return strategy.search(branch.getAllBooks(), query);
    }

    public boolean addPatron(Patron patron) {
        if (patron == null) {
            return false;
        }
        String key = patron.getId().toLowerCase();
        if (patrons.containsKey(key)) {
            logger.warning(() -> "Patron already exists: " + patron.getId());
            return false;
        }
        patrons.put(key, patron);
        logger.info(() -> String.format("Registered %s patron: %s (%s)",
                patron.getMembershipType(), patron.getName(), patron.getId()));
        return true;
    }

    public Patron getPatron(String patronId) {
        if (patronId == null) {
            return null;
        }
        return patrons.get(patronId.toLowerCase());
    }

    public boolean updatePatron(String patronId, String name, String email, String phone) {
        Patron patron = getPatron(patronId);
        if (patron == null) {
            logger.warning(() -> "Cannot update, patron not found: " + patronId);
            return false;
        }
        patron.setName(name);
        patron.setEmail(email);
        patron.setPhone(phone);
        logger.info(() -> "Updated patron info: " + patron.getId());
        return true;
    }

    public List<LoanRecord> getBorrowingHistory(String patronId) {
        Patron patron = getPatron(patronId);
        return patron == null ? List.of() : patron.getBorrowingHistory();
    }

    public boolean checkoutBook(String patronId, String branchId, String isbn) {
        Patron patron = getPatron(patronId);
        Branch branch = getBranch(branchId);
        if (patron == null || branch == null) {
            logger.warning(() -> String.format("Checkout failed, invalid patron (%s) or branch (%s)", patronId, branchId));
            return false;
        }
        Book book = branch.getBook(isbn);
        if (book == null) {
            logger.warning(() -> String.format("Checkout failed, book %s not found in branch %s", isbn, branchId));
            return false;
        }
        if (!book.isAvailable()) {
            logger.warning(() -> String.format("Checkout failed, '%s' is currently borrowed", book.getTitle()));
            return false;
        }
        if (!patron.canBorrow()) {
            logger.warning(() -> String.format("Checkout failed, %s reached borrow limit (%d)",
                    patron.getName(), patron.getMaxBorrowLimit()));
            return false;
        }

        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(patron.getLoanDays());
        book.setStatus(BookStatus.BORROWED);
        patron.addLoan(new LoanRecord(book, branch.getId(), today, dueDate));
        logger.info(() -> String.format("%s checked out '%s' from %s (due %s)",
                patron.getName(), book.getTitle(), branch.getName(), dueDate));
        return true;
    }

    public boolean returnBook(String patronId, String branchId, String isbn) {
        Patron patron = getPatron(patronId);
        Branch branch = getBranch(branchId);
        if (patron == null || branch == null) {
            logger.warning(() -> String.format("Return failed, invalid patron (%s) or branch (%s)", patronId, branchId));
            return false;
        }
        Book book = branch.getBook(isbn);
        if (book == null) {
            logger.warning(() -> String.format("Return failed, book %s not found in branch %s", isbn, branchId));
            return false;
        }
        LoanRecord closed = patron.closeLoan(isbn, branch.getId(), LocalDate.now());
        if (closed == null) {
            logger.warning(() -> String.format("Return failed, no active loan for %s on book %s at %s",
                    patron.getName(), isbn, branch.getId()));
            return false;
        }

        book.setStatus(BookStatus.AVAILABLE);
        logger.info(() -> String.format("%s returned '%s' to %s",
                patron.getName(), book.getTitle(), branch.getName()));
        reservationService.notifyNextPatron(book, branch.getName());
        return true;
    }

    public boolean reserveBook(String patronId, String isbn) {
        Patron patron = getPatron(patronId);
        if (patron == null) {
            logger.warning(() -> "Reservation failed, patron not found: " + patronId);
            return false;
        }
        boolean found = false;
        boolean anyAvailable = false;
        for (Branch branch : branches.values()) {
            Book book = branch.getBook(isbn);
            if (book != null) {
                found = true;
                if (book.isAvailable()) {
                    anyAvailable = true;
                    break;
                }
            }
        }
        if (!found) {
            logger.warning(() -> "Reservation failed, book not found: " + isbn);
            return false;
        }
        if (anyAvailable) {
            logger.warning(() -> "Book " + isbn + " is currently available; no reservation needed");
            return false;
        }
        return reservationService.reserveBook(isbn, patron);
    }

    public boolean transferBook(String isbn, String fromBranchId, String toBranchId) {
        Branch from = getBranch(fromBranchId);
        Branch to = getBranch(toBranchId);
        if (from == null || to == null) {
            logger.warning(() -> String.format("Transfer failed, invalid branch: %s -> %s", fromBranchId, toBranchId));
            return false;
        }
        Book book = from.getBook(isbn);
        if (book == null) {
            logger.warning(() -> String.format("Transfer failed, book %s not found in %s", isbn, from.getName()));
            return false;
        }
        if (!book.isAvailable()) {
            logger.warning(() -> String.format("Transfer failed, book %s is currently borrowed", isbn));
            return false;
        }
        if (to.containsBook(isbn)) {
            logger.warning(() -> String.format("Transfer failed, branch %s already has ISBN %s", to.getName(), isbn));
            return false;
        }
        from.removeBook(isbn);
        to.addBook(book);
        logger.info(() -> String.format("Transferred '%s' from %s to %s",
                book.getTitle(), from.getName(), to.getName()));
        return true;
    }
}
