package org.centrale.objet.woe.model;

public class Lapin extends Monstre {
    public Lapin(int healthPoints, int attackDamage, int parryPoints,
                 int attackProbability, int parryProbability, Point2D position) {
        super(healthPoints, attackDamage, parryPoints, attackProbability, parryProbability, position);
    }

    public Lapin() {
        this(35, 4, 1, 45, 5, new Point2D());
    }

    @Override
    public String getDisplayName() {
        return "Lapin";
    }

    @Override
    public String getType() {
        return "lapin";
    }
}
