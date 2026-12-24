package com.library.strategy;

import com.library.model.Book;
import com.library.model.Patron;
import java.util.Collection;
import java.util.List;

public interface RecommendationStrategy {
    List<Book> recommend(Patron patron, Collection<Book> catalog, int limit);
}
