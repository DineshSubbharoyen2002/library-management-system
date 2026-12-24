package com.library.service;

import com.library.model.Book;
import com.library.model.Patron;
import com.library.observer.NotificationObserver;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.logging.Logger;

public class ReservationService {
    private static final Logger logger = Logger.getLogger(ReservationService.class.getName());

    private final Map<String, Queue<Patron>> reservations = new HashMap<>();
    private final List<NotificationObserver> observers = new ArrayList<>();

    public void addObserver(NotificationObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(NotificationObserver observer) {
        observers.remove(observer);
    }

    public boolean reserveBook(String isbn, Patron patron) {
        String key = isbn.toLowerCase();
        Queue<Patron> queue = reservations.computeIfAbsent(key, k -> new ArrayDeque<>());
        if (queue.contains(patron)) {
            logger.warning(() -> patron.getName() + " has already reserved ISBN " + isbn);
            return false;
        }
        queue.offer(patron);
        logger.info(() -> String.format("Reserved ISBN %s for %s (queue position: %d)",
                isbn, patron.getName(), queue.size()));
        return true;
    }

    public boolean cancelReservation(String isbn, Patron patron) {
        Queue<Patron> queue = reservations.get(isbn.toLowerCase());
        if (queue == null) {
            return false;
        }
        boolean removed = queue.remove(patron);
        if (removed) {
            logger.info(() -> String.format("Cancelled reservation for ISBN %s by %s", isbn, patron.getName()));
        }
        return removed;
    }

    public boolean hasReservation(String isbn) {
        Queue<Patron> queue = reservations.get(isbn.toLowerCase());
        return queue != null && !queue.isEmpty();
    }

    public void notifyNextPatron(Book book, String branchName) {
        Queue<Patron> queue = reservations.get(book.getIsbn().toLowerCase());
        if (queue == null || queue.isEmpty()) {
            return;
        }
        Patron nextPatron = queue.poll();
        String message = String.format("'%s' (ISBN: %s) is now available at %s.",
                book.getTitle(), book.getIsbn(), branchName);
        for (NotificationObserver observer : observers) {
            observer.update(nextPatron, message);
        }
    }
}
