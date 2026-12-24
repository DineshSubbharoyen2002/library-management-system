package com.library.strategy;

import com.library.model.Book;
import com.library.model.LoanRecord;
import com.library.model.Patron;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class GenreRecommendationStrategy implements RecommendationStrategy {
    @Override
    public List<Book> recommend(Patron patron, Collection<Book> catalog, int limit) {
        if (patron == null || catalog == null || limit <= 0) {
            return List.of();
        }

        Map<String, Integer> genreScores = new HashMap<>();
        for (String genre : patron.getPreferredGenres()) {
            genreScores.merge(genre.toLowerCase(), 2, Integer::sum);
        }

        Set<String> readIsbns = new HashSet<>();
        for (LoanRecord record : patron.getBorrowingHistory()) {
            readIsbns.add(record.getIsbn().toLowerCase());
            genreScores.merge(record.getGenre().toLowerCase(), 1, Integer::sum);
        }

        PriorityQueue<Book> ranked = new PriorityQueue<>((a, b) -> {
            int scoreDiff = Integer.compare(
                    genreScores.getOrDefault(b.getGenre().toLowerCase(), 0),
                    genreScores.getOrDefault(a.getGenre().toLowerCase(), 0)
            );
            if (scoreDiff != 0) {
                return scoreDiff;
            }
            return Integer.compare(b.getPublicationYear(), a.getPublicationYear());
        });

        Set<String> seenIsbns = new HashSet<>();
        for (Book book : catalog) {
            String key = book.getIsbn().toLowerCase();
            if (!readIsbns.contains(key)
                    && seenIsbns.add(key)
                    && genreScores.containsKey(book.getGenre().toLowerCase())) {
                ranked.offer(book);
            }
        }

        List<Book> result = new ArrayList<>();
        while (!ranked.isEmpty() && result.size() < limit) {
            result.add(ranked.poll());
        }
        return result;
    }
}
