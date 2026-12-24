package com.library.observer;

import com.library.model.Patron;

public interface NotificationObserver {
    void update(Patron patron, String message);
}
