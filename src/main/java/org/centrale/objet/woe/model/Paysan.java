package org.centrale.objet.woe.model;

public class Paysan extends Personnage {
    public Paysan(String name, int healthPoints, int attackDamage, int parryPoints,
                  int attackProbability, int parryProbability, int maxAttackDistance, Point2D position) {
        super(name, healthPoints, attackDamage, parryPoints, attackProbability, parryProbability, maxAttackDistance, position);
    }

    public Paysan() {
        this("Paysan", 90, 6, 2, 60, 15, 1, new Point2D());
    }

    @Override
    public String getType() {
        return "paysan";
    }
}
