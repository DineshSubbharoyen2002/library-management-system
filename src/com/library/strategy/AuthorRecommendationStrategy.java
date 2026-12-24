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

public class AuthorRecommendationStrategy implements RecommendationStrategy {
    @Override
    public List<Book> recommend(Patron patron, Collection<Book> catalog, int limit) {
        if (patron == null || catalog == null || limit <= 0) {
            return List.of();
        }

        Map<String, Integer> authorScores = new HashMap<>();
        Set<String> readIsbns = new HashSet<>();
        for (LoanRecord record : patron.getBorrowingHistory()) {
            readIsbns.add(record.getIsbn().toLowerCase());
            authorScores.merge(record.getAuthor().toLowerCase(), 1, Integer::sum);
        }

        PriorityQueue<Book> ranked = new PriorityQueue<>((a, b) -> {
            int scoreDiff = Integer.compare(
                    authorScores.getOrDefault(b.getAuthor().toLowerCase(), 0),
                    authorScores.getOrDefault(a.getAuthor().toLowerCase(), 0)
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
                    && authorScores.containsKey(book.getAuthor().toLowerCase())) {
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
