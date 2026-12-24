package com.library.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Branch {
    private final String id;
    private final String name;
    private final String location;
    private final Map<String, Book> inventory = new HashMap<>();

    public Branch(String id, String name, String location) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Branch ID cannot be empty");
        }
        this.id = id.trim();
        this.name = name == null ? id : name.trim();
        this.location = location == null ? "" : location.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public boolean addBook(Book book) {
        if (book == null || inventory.containsKey(book.getIsbn().toLowerCase())) {
            return false;
        }
        inventory.put(book.getIsbn().toLowerCase(), book);
        return true;
    }

    public Book removeBook(String isbn) {
        if (isbn == null) {
            return null;
        }
        return inventory.remove(isbn.toLowerCase());
    }

    public Book getBook(String isbn) {
        if (isbn == null) {
            return null;
        }
        return inventory.get(isbn.toLowerCase());
    }

    public boolean containsBook(String isbn) {
        return isbn != null && inventory.containsKey(isbn.toLowerCase());
    }

    public Collection<Book> getAllBooks() {
        return Collections.unmodifiableCollection(inventory.values());
    }

    public List<Book> getAvailableBooks() {
        List<Book> result = new ArrayList<>();
        for (Book book : inventory.values()) {
            if (book.isAvailable()) {
                result.add(book);
            }
        }
        return result;
    }

    public List<Book> getBorrowedBooks() {
        List<Book> result = new ArrayList<>();
        for (Book book : inventory.values()) {
            if (!book.isAvailable()) {
                result.add(book);
            }
        }
        return result;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %s [Books: %d]", name, id, location, inventory.size());
    }
}
