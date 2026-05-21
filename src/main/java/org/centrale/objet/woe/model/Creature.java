package org.centrale.objet.woe.model;

import java.util.Random;

public abstract class Creature implements Entity {
    private int healthPoints;
    private int attackDamage;
    private int parryPoints;
    private int attackProbability;
    private int parryProbability;
    private Point2D position;

    protected Creature(int healthPoints, int attackDamage, int parryPoints,
                       int attackProbability, int parryProbability, Point2D position) {
        this.healthPoints = healthPoints;
        this.attackDamage = attackDamage;
        this.parryPoints = parryPoints;
        this.attackProbability = attackProbability;
        this.parryProbability = parryProbability;
        this.position = new Point2D(position);
    }

    protected Creature() {
        this(100, 5, 2, 70, 20, new Point2D());
    }

    public CombatResult attack(Creature target, Random random) {
        if (isDead()) {
            return CombatResult.failed(getDisplayName() + " est déjà mort.");
        }
        if (target == null || target.isDead()) {
            return CombatResult.failed("Aucune cible valide.");
        }
        if (!canAttack(target)) {
            return CombatResult.failed("La cible est trop loin.");
        }
        if (random.nextInt(100) >= attackProbability) {
            return CombatResult.failed(getDisplayName() + " rate son attaque.");
        }

        int damage = attackDamage;
        boolean parried = random.nextInt(100) < target.parryProbability;
        if (parried) {
            damage = Math.max(0, damage - target.parryPoints);
        }

        target.receiveDamage(damage);
        String message = getDisplayName() + " inflige " + damage + " dégâts à " + target.getDisplayName();
        if (target.isDead()) {
            message += " — cible éliminée.";
        }
        return CombatResult.success(message, damage);
    }

    public boolean canAttack(Creature target) {
        return position.chebyshevDistance(target.position) <= 1;
    }

    public void receiveDamage(int damage) {
        healthPoints = Math.max(0, healthPoints - Math.max(0, damage));
    }

    public boolean isDead() {
        return healthPoints <= 0;
    }

    public int getHealthPoints() {
        return healthPoints;
    }

    public void setHealthPoints(int healthPoints) {
        this.healthPoints = Math.max(0, healthPoints);
    }

    public int getAttackDamage() {
        return attackDamage;
    }

    public void setAttackDamage(int attackDamage) {
        this.attackDamage = Math.max(0, attackDamage);
    }

    public int getParryPoints() {
        return parryPoints;
    }

    public void setParryPoints(int parryPoints) {
        this.parryPoints = Math.max(0, parryPoints);
    }

    public int getAttackProbability() {
        return attackProbability;
    }

    public void setAttackProbability(int attackProbability) {
        this.attackProbability = Math.max(0, Math.min(100, attackProbability));
    }

    public int getParryProbability() {
        return parryProbability;
    }

    public void setParryProbability(int parryProbability) {
        this.parryProbability = Math.max(0, Math.min(100, parryProbability));
    }

    @Override
    public Point2D getPosition() {
        return position;
    }

    @Override
    public void setPosition(Point2D position) {
        this.position = new Point2D(position);
    }
}
