package org.centrale.objet.woe.model;

public interface Entity {
    Point2D getPosition();
    void setPosition(Point2D position);
    String getDisplayName();
    String getType();
}
