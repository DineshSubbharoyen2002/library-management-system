package com.library.factory;

import com.library.model.Patron;
import com.library.model.PremiumPatron;
import com.library.model.RegularPatron;

public class PatronFactory {
    private PatronFactory() {
    }

    public static Patron createPatron(String type, String id, String name, String email, String phone) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Patron type cannot be empty");
        }
        return switch (type.trim().toUpperCase()) {
            case "REGULAR" -> new RegularPatron(id, name, email, phone);
            case "PREMIUM" -> new PremiumPatron(id, name, email, phone);
            default -> throw new IllegalArgumentException("Unknown patron type: " + type);
        };
    }
}
