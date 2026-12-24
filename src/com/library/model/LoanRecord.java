package com.library.model;

import java.time.LocalDate;

public class LoanRecord {
    private final String isbn;
    private final String bookTitle;
    private final String author;
    private final String genre;
    private final String branchId;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public LoanRecord(Book book, String branchId, LocalDate borrowDate, LocalDate dueDate) {
        this.isbn = book.getIsbn();
        this.bookTitle = book.getTitle();
        this.author = book.getAuthor();
        this.genre = book.getGenre();
        this.branchId = branchId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public String getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public String getBranchId() {
        return branchId;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public void markReturned(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    @Override
    public String toString() {
        String status = isReturned() ? "Returned on " + returnDate : "Due " + dueDate;
        return String.format("%s [%s] from %s | Borrowed: %s | %s",
                bookTitle, isbn, branchId, borrowDate, status);
    }
}
