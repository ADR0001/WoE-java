package org.centrale.objet.woe.ui;

import org.centrale.objet.woe.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class WorldPanel extends JPanel {
    private World world;
    private Point2D selectedCell;

    public WorldPanel(World world) {
        this.world = world;
        setPreferredSize(new Dimension(680, 680));
        setMinimumSize(new Dimension(500, 500));
        setBackground(new Color(250, 250, 247));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    public void setWorld(World world) {
        this.world = world;
        repaint();
    }

    public void setSelectedCell(Point2D selectedCell) {
        this.selectedCell = selectedCell;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (world == null) return;

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int padding = 18;
        int availableW = getWidth() - 2 * padding;
        int availableH = getHeight() - 2 * padding;
        int cell = Math.max(1, Math.min(availableW / world.getWidth(), availableH / world.getHeight()));
        int gridW = cell * world.getWidth();
        int gridH = cell * world.getHeight();
        int offsetX = (getWidth() - gridW) / 2;
        int offsetY = (getHeight() - gridH) / 2;

        drawBackground(g, offsetX, offsetY, gridW, gridH);
        drawGrid(g, offsetX, offsetY, cell);
        drawAttackRange(g, offsetX, offsetY, cell);

        for (Entity entity : world.getAllEntities()) {
            drawEntity(g, entity, offsetX, offsetY, cell);
        }

        if (selectedCell != null) {
            g.setColor(new Color(30, 120, 220));
            g.setStroke(new BasicStroke(3f));
            g.drawRect(offsetX + selectedCell.getX() * cell + 2, offsetY + selectedCell.getY() * cell + 2, cell - 4, cell - 4);
        }

        g.dispose();
    }

    private void drawBackground(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(255, 255, 255));
        g.fill(new RoundRectangle2D.Double(x - 8, y - 8, w + 16, h + 16, 18, 18));
        g.setColor(new Color(218, 218, 214));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new RoundRectangle2D.Double(x - 8, y - 8, w + 16, h + 16, 18, 18));
    }

    private void drawGrid(Graphics2D g, int offsetX, int offsetY, int cell) {
        g.setColor(new Color(236, 236, 232));
        for (int x = 0; x <= world.getWidth(); x++) {
            g.drawLine(offsetX + x * cell, offsetY, offsetX + x * cell, offsetY + world.getHeight() * cell);
        }
        for (int y = 0; y <= world.getHeight(); y++) {
            g.drawLine(offsetX, offsetY + y * cell, offsetX + world.getWidth() * cell, offsetY + y * cell);
        }
    }

    private void drawAttackRange(Graphics2D g, int offsetX, int offsetY, int cell) {
        Personnage player = world.getPlayer();
        if (player == null) return;
        Point2D p = player.getPosition();
        int range = Math.max(1, player.getMaxAttackDistance());
        g.setColor(new Color(76, 132, 255, 25));
        for (int dx = -range; dx <= range; dx++) {
            for (int dy = -range; dy <= range; dy++) {
                Point2D point = new Point2D(p.getX() + dx, p.getY() + dy);
                if (world.isInside(point) && p.chebyshevDistance(point) <= range) {
                    g.fillRect(offsetX + point.getX() * cell + 1, offsetY + point.getY() * cell + 1, cell - 1, cell - 1);
                }
            }
        }
    }

    private void drawEntity(Graphics2D g, Entity entity, int offsetX, int offsetY, int cell) {
        Point2D p = entity.getPosition();
        int x = offsetX + p.getX() * cell;
        int y = offsetY + p.getY() * cell;

        Color color = colorOf(entity);
        String label = labelOf(entity);
        boolean isPlayer = entity == world.getPlayer();
        boolean dead = entity instanceof Creature && ((Creature) entity).isDead();

        if (dead) {
            color = new Color(160, 160, 160);
            label = "×";
        }

        int margin = Math.max(3, cell / 7);
        if (isPlayer) {
            g.setColor(new Color(255, 205, 75));
            g.fillOval(x + 1, y + 1, cell - 2, cell - 2);
        }
        g.setColor(color);
        g.fillOval(x + margin, y + margin, cell - 2 * margin, cell - 2 * margin);
        g.setColor(new Color(255, 255, 255));
        g.setFont(getFont().deriveFont(Font.BOLD, Math.max(12f, cell * 0.38f)));
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (cell - fm.stringWidth(label)) / 2;
        int ty = y + (cell - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(label, tx, ty);
    }

    private Color colorOf(Entity entity) {
        switch (entity.getType()) {
            case "archer":
                return new Color(52, 123, 224);
            case "guerrier":
                return new Color(37, 148, 87);
            case "paysan":
                return new Color(146, 104, 63);
            case "loup":
                return new Color(202, 73, 65);
            case "lapin":
                return new Color(230, 126, 170);
            case "potion":
                return new Color(147, 82, 196);
            case "epee":
                return new Color(72, 79, 89);
            default:
                return new Color(40, 40, 40);
        }
    }

    private String labelOf(Entity entity) {
        switch (entity.getType()) {
            case "archer":
                return "A";
            case "guerrier":
                return "G";
            case "paysan":
                return "P";
            case "loup":
                return "L";
            case "lapin":
                return "R";
            case "potion":
                return "+";
            case "epee":
                return "E";
            default:
                return "?";
        }
    }
}
