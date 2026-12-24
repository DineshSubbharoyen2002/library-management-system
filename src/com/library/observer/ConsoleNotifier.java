package com.library.observer;

import com.library.model.Patron;
import java.util.logging.Logger;

public class ConsoleNotifier implements NotificationObserver {
    private static final Logger logger = Logger.getLogger(ConsoleNotifier.class.getName());

    @Override
    public void update(Patron patron, String message) {
        logger.info(() -> String.format("Notification to %s (%s): %s",
                patron.getName(), patron.getEmail(), message));
    }
}
