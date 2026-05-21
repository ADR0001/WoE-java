package org.centrale.objet.woe.model;

public class PotionSoin extends Objet {
    private int healingPoints;
    private boolean available;

    public PotionSoin(Point2D position, int healingPoints, boolean available) {
        super(position);
        this.healingPoints = healingPoints;
        this.available = available;
    }

    public PotionSoin() {
        this(new Point2D(), 25, true);
    }

    public boolean applyTo(Personnage personnage) {
        if (available && getPosition().equals(personnage.getPosition())) {
            personnage.setHealthPoints(personnage.getHealthPoints() + healingPoints);
            available = false;
            return true;
        }
        return false;
    }

    @Override
    public String getDisplayName() {
        return available ? "Potion +" + healingPoints : "Potion vide";
    }

    @Override
    public String getType() {
        return "potion";
    }

    public int getHealingPoints() {
        return healingPoints;
    }

    public boolean isAvailable() {
        return available;
    }
}
