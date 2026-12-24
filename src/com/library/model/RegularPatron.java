package com.library.model;

public class RegularPatron extends Patron {
    private static final int MAX_BORROW_LIMIT = 3;
    private static final int LOAN_DAYS = 14;

    public RegularPatron(String id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    @Override
    public int getMaxBorrowLimit() {
        return MAX_BORROW_LIMIT;
    }

    @Override
    public int getLoanDays() {
        return LOAN_DAYS;
    }

    @Override
    public String getMembershipType() {
        return "REGULAR";
    }
}
