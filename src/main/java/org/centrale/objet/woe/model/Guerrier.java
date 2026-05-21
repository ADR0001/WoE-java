package org.centrale.objet.woe.model;

public class Guerrier extends Personnage {
    public Guerrier(String name, int healthPoints, int attackDamage, int parryPoints,
                    int attackProbability, int parryProbability, int maxAttackDistance, Point2D position) {
        super(name, healthPoints, attackDamage, parryPoints, attackProbability, parryProbability, maxAttackDistance, position);
    }

    public Guerrier() {
        this("Guerrier", 170, 18, 6, 75, 35, 1, new Point2D());
    }

    @Override
    public String getType() {
        return "guerrier";
    }
}
