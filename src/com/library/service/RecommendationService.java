package com.library.service;

import com.library.model.Book;
import com.library.model.Patron;
import com.library.strategy.RecommendationStrategy;
import java.util.Collection;
import java.util.List;

public class RecommendationService {
    private RecommendationStrategy strategy;

    public RecommendationService(RecommendationStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(RecommendationStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Recommendation strategy cannot be null");
        }
        this.strategy = strategy;
    }

    public List<Book> getRecommendations(Patron patron, Collection<Book> catalog, int limit) {
        return strategy.recommend(patron, catalog, limit);
    }
}
