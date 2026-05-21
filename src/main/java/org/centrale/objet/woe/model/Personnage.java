package org.centrale.objet.woe.model;

public abstract class Personnage extends Creature {
    private String name;
    private int maxAttackDistance;

    protected Personnage(String name, int healthPoints, int attackDamage, int parryPoints,
                         int attackProbability, int parryProbability, int maxAttackDistance, Point2D position) {
        super(healthPoints, attackDamage, parryPoints, attackProbability, parryProbability, position);
        this.name = name;
        this.maxAttackDistance = maxAttackDistance;
    }

    protected Personnage() {
        this("personnage", 100, 10, 3, 75, 25, 1, new Point2D());
    }

    @Override
    public boolean canAttack(Creature target) {
        return getPosition().chebyshevDistance(target.getPosition()) <= maxAttackDistance;
    }

    @Override
    public String getDisplayName() {
        return name;
    }

    public String getName() {
        return name;
    }

    public int getMaxAttackDistance() {
        return maxAttackDistance;
    }

    public void setMaxAttackDistance(int maxAttackDistance) {
        this.maxAttackDistance = Math.max(1, maxAttackDistance);
    }
}
