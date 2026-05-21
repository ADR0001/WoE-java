package org.centrale.objet.woe.model;

import java.util.Random;

public class Archer extends Personnage {
    private int arrows;

    public Archer(String name, int healthPoints, int attackDamage, int parryPoints,
                  int attackProbability, int parryProbability, int maxAttackDistance,
                  Point2D position, int arrows) {
        super(name, healthPoints, attackDamage, parryPoints, attackProbability, parryProbability, maxAttackDistance, position);
        this.arrows = arrows;
    }

    public Archer() {
        this("Archer", 120, 12, 3, 80, 20, 4, new Point2D(), 10);
    }

    @Override
    public CombatResult attack(Creature target, Random random) {
        if (getPosition().chebyshevDistance(target.getPosition()) > 1) {
            if (arrows <= 0) {
                return CombatResult.failed("L'archer n'a plus de flèches.");
            }
            arrows--;
        }
        return super.attack(target, random);
    }

    @Override
    public String getType() {
        return "archer";
    }

    public int getArrows() {
        return arrows;
    }

    public void setArrows(int arrows) {
        this.arrows = Math.max(0, arrows);
    }
}
