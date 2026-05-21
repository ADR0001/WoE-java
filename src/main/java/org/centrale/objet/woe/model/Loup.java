package org.centrale.objet.woe.model;

public class Loup extends Monstre {
    public Loup(int healthPoints, int attackDamage, int parryPoints,
                int attackProbability, int parryProbability, Point2D position) {
        super(healthPoints, attackDamage, parryPoints, attackProbability, parryProbability, position);
    }

    public Loup() {
        this(80, 12, 2, 70, 15, new Point2D());
    }

    @Override
    public String getDisplayName() {
        return "Loup";
    }

    @Override
    public String getType() {
        return "loup";
    }
}
