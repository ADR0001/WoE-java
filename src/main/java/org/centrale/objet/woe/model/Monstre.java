package org.centrale.objet.woe.model;

public abstract class Monstre extends Creature {
    protected Monstre(int healthPoints, int attackDamage, int parryPoints,
                      int attackProbability, int parryProbability, Point2D position) {
        super(healthPoints, attackDamage, parryPoints, attackProbability, parryProbability, position);
    }

    protected Monstre() {
        super();
    }
}
