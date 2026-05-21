package org.centrale.objet.woe.service;

public final class DifficultyConfig {
    private DifficultyConfig() {
    }

    public static double getCounterAttackProbability(Difficulty difficulty) {
        switch (difficulty) {
            case EASY:
                return 0.15;
            case HARD:
                return 0.60;
            case NORMAL:
            default:
                return 0.35;
        }
    }

    public static double getCounterAttackDamageRatio(Difficulty difficulty) {
        switch (difficulty) {
            case EASY:
                return 0.30;
            case HARD:
                return 0.75;
            case NORMAL:
            default:
                return 0.50;
        }
    }
}
