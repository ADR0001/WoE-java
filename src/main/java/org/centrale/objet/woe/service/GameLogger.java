package org.centrale.objet.woe.service;

import java.util.ArrayList;
import java.util.List;

public class GameLogger {
    private final List<String> messages = new ArrayList<>();

    public void log(String message) {
        if (message != null && !message.trim().isEmpty()) {
            messages.add(message);
        }
    }

    public void logAll(List<String> messages) {
        for (String message : messages) {
            log(message);
        }
    }

    public List<String> drain() {
        List<String> drained = new ArrayList<>(messages);
        messages.clear();
        return drained;
    }
}
