package org.centrale.objet.woe.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class World {
    private final int width;
    private final int height;
    private Personnage player;
    private final List<Personnage> npcs = new ArrayList<>();
    private final List<Monstre> monsters = new ArrayList<>();
    private final List<Objet> objects = new ArrayList<>();

    public World(int width, int height, Personnage player) {
        this.width = width;
        this.height = height;
        this.player = player;
    }

    public static World randomWorld(int width, int height, String playerType, int difficulty) {
        Random random = new Random();
        Personnage player = "archer".equalsIgnoreCase(playerType) ? new Archer() : new Guerrier();
        World world = new World(width, height, player);
        world.placeRandomly(player, random);

        int npcCount = Math.max(2, difficulty);
        int monsterCount = Math.max(4, difficulty * 2);

        for (int i = 0; i < npcCount; i++) {
            Personnage npc;
            switch (random.nextInt(3)) {
                case 0:
                    npc = new Archer("Archer PNJ", 100, 10, 2, 65, 15, 3, new Point2D(), 6);
                    break;
                case 1:
                    npc = new Guerrier("Guerrier PNJ", 130, 14, 4, 65, 20, 1, new Point2D());
                    break;
                default:
                    npc = new Paysan("Paysan PNJ", 75, 5, 1, 50, 10, 1, new Point2D());
                    break;
            }
            world.placeRandomly(npc, random);
            world.npcs.add(npc);
        }

        for (int i = 0; i < monsterCount; i++) {
            Monstre monster = random.nextBoolean() ? new Loup() : new Lapin();
            world.placeRandomly(monster, random);
            world.monsters.add(monster);
        }

        for (int i = 0; i < 3; i++) {
            Objet object = random.nextBoolean() ? new PotionSoin() : new Epee();
            world.placeRandomly(object, random);
            world.objects.add(object);
        }

        return world;
    }

    public boolean movePlayer(Direction direction) {
        if (player == null || player.isDead()) {
            return false;
        }
        Point2D newPosition = player.getPosition().translate(direction.dx(), direction.dy());
        if (isInside(newPosition) && isFreeForPlayer(newPosition)) {
            player.setPosition(newPosition);
            return true;
        }
        return false;
    }

    public boolean moveMonster(Monstre monster, Direction direction) {
        if (monster == null || monster.isDead() || direction == Direction.NONE) {
            return false;
        }
        Point2D newPosition = monster.getPosition().translate(direction.dx(), direction.dy());
        if (isInside(newPosition) && isFreeForMonster(newPosition, monster)) {
            monster.setPosition(newPosition);
            return true;
        }
        return false;
    }

    public boolean isInside(Point2D point) {
        return point.getX() >= 0 && point.getX() < width && point.getY() >= 0 && point.getY() < height;
    }

    public boolean isFreeForPlayer(Point2D position) {
        for (Monstre monster : monsters) {
            if (!monster.isDead() && monster.getPosition().equals(position)) {
                return false;
            }
        }
        for (Personnage npc : npcs) {
            if (!npc.isDead() && npc.getPosition().equals(position)) {
                return false;
            }
        }
        return true;
    }

    public boolean isFreeForMonster(Point2D position, Monstre movingMonster) {
        if (player != null && !player.isDead() && player.getPosition().equals(position)) {
            return false;
        }
        for (Monstre monster : monsters) {
            if (monster != movingMonster && !monster.isDead() && monster.getPosition().equals(position)) {
                return false;
            }
        }
        for (Personnage npc : npcs) {
            if (!npc.isDead() && npc.getPosition().equals(position)) {
                return false;
            }
        }
        return true;
    }

    private void placeRandomly(Entity entity, Random random) {
        for (int attempts = 0; attempts < 10_000; attempts++) {
            Point2D point = new Point2D(random.nextInt(width), random.nextInt(height));
            if (isPositionUnused(point)) {
                entity.setPosition(point);
                return;
            }
        }
        throw new IllegalStateException("Impossible de placer une entité : monde trop rempli.");
    }

    private boolean isPositionUnused(Point2D point) {
        if (player != null && player.getPosition().equals(point)) {
            return false;
        }
        for (Entity entity : getAllEntities()) {
            if (entity.getPosition().equals(point)) {
                return false;
            }
        }
        return true;
    }

    public List<Entity> getAllEntities() {
        List<Entity> entities = new ArrayList<>();
        if (player != null && !player.isDead()) {
            entities.add(player);
        }
        entities.addAll(npcs);
        for (Monstre monster : monsters) {
            if (!monster.isDead()) {
                entities.add(monster);
            }
        }
        entities.addAll(objects);
        return entities;
    }

    public List<Monstre> getLivingMonsters() {
        List<Monstre> living = new ArrayList<>();
        for (Monstre monster : monsters) {
            if (!monster.isDead()) {
                living.add(monster);
            }
        }
        return living;
    }

    public Monstre findNearestMonster() {
        Monstre nearest = null;
        double bestDistance = Double.MAX_VALUE;
        for (Monstre monster : getLivingMonsters()) {
            double distance = player.getPosition().distance(monster.getPosition());
            if (distance < bestDistance) {
                bestDistance = distance;
                nearest = monster;
            }
        }
        return nearest;
    }

    public void applyObjectsOnPlayer() {
        Iterator<Objet> iterator = objects.iterator();
        while (iterator.hasNext()) {
            Objet object = iterator.next();
            if (object instanceof PotionSoin) {
                PotionSoin potion = (PotionSoin) object;
                if (potion.applyTo(player)) {
                    iterator.remove();
                }
            } else if (object instanceof Epee) {
                Epee epee = (Epee) object;
                if (epee.applyTo(player)) {
                    iterator.remove();
                }
            }
        }
    }

    public List<String> collectObjectsOnPlayer() {
        List<String> messages = new ArrayList<>();
        Iterator<Objet> iterator = objects.iterator();
        while (iterator.hasNext()) {
            Objet object = iterator.next();
            if (object instanceof PotionSoin) {
                PotionSoin potion = (PotionSoin) object;
                if (potion.applyTo(player)) {
                    messages.add(player.getDisplayName() + " boit une potion et recupere "
                            + potion.getHealingPoints() + " PV.");
                    iterator.remove();
                }
            } else if (object instanceof Epee) {
                Epee epee = (Epee) object;
                if (epee.applyTo(player)) {
                    messages.add(player.getDisplayName() + " ramasse une epee et gagne +"
                            + epee.getDamageBonus() + " degats.");
                    iterator.remove();
                }
            }
        }
        return messages;
    }

    public int removeDeadMonsters() {
        int removed = 0;
        Iterator<Monstre> iterator = monsters.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().isDead()) {
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }

    public boolean isGameOver() {
        return player == null || player.isDead();
    }

    public boolean isVictory() {
        return !isGameOver() && getLivingMonsters().isEmpty();
    }

    public Personnage getPlayer() {
        return player;
    }

    public void setPlayer(Personnage player) {
        this.player = player;
    }

    public List<Personnage> getNpcs() {
        return Collections.unmodifiableList(npcs);
    }

    public List<Monstre> getMonsters() {
        return Collections.unmodifiableList(monsters);
    }

    public List<Objet> getObjects() {
        return Collections.unmodifiableList(objects);
    }

    public void addNpc(Personnage npc) {
        npcs.add(npc);
    }

    public void addMonster(Monstre monster) {
        monsters.add(monster);
    }

    public void addObject(Objet object) {
        objects.add(object);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
