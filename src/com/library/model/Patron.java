package com.library.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class Patron extends Person {
    private final Set<String> preferredGenres = new HashSet<>();
    private final List<LoanRecord> borrowingHistory = new ArrayList<>();
    private final Set<String> activeLoanIsbns = new HashSet<>();

    protected Patron(String id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    public abstract int getMaxBorrowLimit();

    public abstract int getLoanDays();

    public abstract String getMembershipType();

    @Override
    public String getRole() {
        return "PATRON";
    }

    public boolean canBorrow() {
        return activeLoanIsbns.size() < getMaxBorrowLimit();
    }

    public void addPreferredGenre(String genre) {
        if (genre != null && !genre.isBlank()) {
            preferredGenres.add(genre.trim().toLowerCase());
        }
    }

    public Set<String> getPreferredGenres() {
        return Collections.unmodifiableSet(preferredGenres);
    }

    public List<LoanRecord> getBorrowingHistory() {
        return Collections.unmodifiableList(borrowingHistory);
    }

    public Set<String> getActiveLoanIsbns() {
        return Collections.unmodifiableSet(activeLoanIsbns);
    }

    public void addLoan(LoanRecord record) {
        borrowingHistory.add(record);
        activeLoanIsbns.add(record.getIsbn().toLowerCase());
    }

    public LoanRecord closeLoan(String isbn, String branchId, LocalDate returnDate) {
        for (int i = borrowingHistory.size() - 1; i >= 0; i--) {
            LoanRecord record = borrowingHistory.get(i);
            if (!record.isReturned()
                    && record.getIsbn().equalsIgnoreCase(isbn)
                    && record.getBranchId().equalsIgnoreCase(branchId)) {
                record.markReturned(returnDate);
                activeLoanIsbns.remove(isbn.toLowerCase());
                return record;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) [%s, %s, Active loans: %d/%d]",
                getName(), getId(), getMembershipType(), getEmail(), activeLoanIsbns.size(), getMaxBorrowLimit());
    }
}
