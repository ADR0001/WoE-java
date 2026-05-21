package org.centrale.objet.woe.model;

import java.util.Objects;

public final class Point2D {
    private final int x;
    private final int y;

    public Point2D() {
        this(0, 0);
    }

    public Point2D(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Point2D(Point2D other) {
        this(other.x, other.y);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Point2D translate(int dx, int dy) {
        return new Point2D(x + dx, y + dy);
    }

    public double distance(Point2D other) {
        int dx = x - other.x;
        int dy = y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public int chebyshevDistance(Point2D other) {
        return Math.max(Math.abs(x - other.x), Math.abs(y - other.y));
    }

    @Override
    public String toString() {
        return "[" + x + " ; " + y + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Point2D)) {
            return false;
        }
        Point2D other = (Point2D) obj;
        return x == other.x && y == other.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}
