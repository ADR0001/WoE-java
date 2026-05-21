package org.centrale.objet.woe.service;

public enum Difficulty {
    EASY,
    NORMAL,
    HARD;

    public static Difficulty fromLevel(int level) {
        if (level <= 3) {
            return EASY;
        }
        if (level >= 8) {
            return HARD;
        }
        return NORMAL;
    }
}
