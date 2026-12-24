package com.library.strategy;

import com.library.model.Book;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class IsbnSearchStrategy implements SearchStrategy {
    @Override
    public List<Book> search(Collection<Book> books, String query) {
        List<Book> results = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return results;
        }
        String target = query.trim().toLowerCase();
        for (Book book : books) {
            if (book.getIsbn().toLowerCase().equals(target)) {
                results.add(book);
            }
        }
        return results;
    }
}
