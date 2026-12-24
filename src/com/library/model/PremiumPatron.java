package com.library.model;

public class PremiumPatron extends Patron {
    private static final int MAX_BORROW_LIMIT = 10;
    private static final int LOAN_DAYS = 30;

    public PremiumPatron(String id, String name, String email, String phone) {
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
        return "PREMIUM";
    }
}
