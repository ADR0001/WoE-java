package org.centrale.objet.woe.model;

public final class CombatResult {
    private final boolean success;
    private final String message;
    private final int damage;

    private CombatResult(boolean success, String message, int damage) {
        this.success = success;
        this.message = message;
        this.damage = damage;
    }

    public static CombatResult success(String message, int damage) {
        return new CombatResult(true, message, damage);
    }

    public static CombatResult failed(String message) {
        return new CombatResult(false, message, 0);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public int getDamage() {
        return damage;
    }
}
