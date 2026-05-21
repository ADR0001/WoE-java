package org.centrale.objet.woe.model;

public class Epee extends Objet {
    private int damageBonus;

    public Epee(Point2D position, int damageBonus) {
        super(position);
        this.damageBonus = damageBonus;
    }

    public Epee() {
        this(new Point2D(), 10);
    }

    public boolean applyTo(Personnage personnage) {
        if (getPosition().equals(personnage.getPosition())) {
            personnage.setAttackDamage(personnage.getAttackDamage() + damageBonus);
            return true;
        }
        return false;
    }

    @Override
    public String getDisplayName() {
        return "Épée +" + damageBonus;
    }

    @Override
    public String getType() {
        return "epee";
    }

    public int getDamageBonus() {
        return damageBonus;
    }
}
