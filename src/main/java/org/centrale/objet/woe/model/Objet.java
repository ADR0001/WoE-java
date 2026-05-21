package org.centrale.objet.woe.model;

public abstract class Objet implements Entity {
    private Point2D position;

    protected Objet(Point2D position) {
        this.position = new Point2D(position);
    }

    protected Objet() {
        this(new Point2D());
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
