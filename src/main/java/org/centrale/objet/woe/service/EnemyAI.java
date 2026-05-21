package org.centrale.objet.woe.service;

import org.centrale.objet.woe.model.Direction;
import org.centrale.objet.woe.model.Lapin;
import org.centrale.objet.woe.model.Loup;
import org.centrale.objet.woe.model.Monstre;
import org.centrale.objet.woe.model.Personnage;
import org.centrale.objet.woe.model.Point2D;
import org.centrale.objet.woe.model.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class EnemyAI {
    private static final Direction[] MOVES = new Direction[] {
            Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT,
            Direction.UP_LEFT, Direction.UP_RIGHT, Direction.DOWN_LEFT, Direction.DOWN_RIGHT
    };

    public void playEnemyTurn(World world, CombatService combatService, GameLogger logger, Random random) {
        List<Monstre> monsters = world.getLivingMonsters();
        for (Monstre monster : monsters) {
            if (world.isGameOver() || monster.isDead()) {
                return;
            }
            if (monster instanceof Loup) {
                playWolfTurn(world, monster, combatService, logger, random);
            } else if (monster instanceof Lapin) {
                playRabbitTurn(world, monster, combatService, logger, random);
            } else {
                moveRandomly(world, monster, random, logger);
            }
        }
    }

    private void playWolfTurn(World world, Monstre wolf, CombatService combatService, GameLogger logger,
            Random random) {
        Personnage player = world.getPlayer();
        int distance = wolf.getPosition().chebyshevDistance(player.getPosition());
        if (distance <= 1) {
            combatService.attack(wolf, player, random, logger);
        } else if (distance <= 5) {
            if (moveToward(world, wolf, player.getPosition(), random)) {
                logger.log("Loup se rapproche du joueur.");
            }
        } else {
            moveRandomly(world, wolf, random, logger);
        }
    }

    private void playRabbitTurn(World world, Monstre rabbit, CombatService combatService, GameLogger logger,
            Random random) {
        Personnage player = world.getPlayer();
        int distance = rabbit.getPosition().chebyshevDistance(player.getPosition());
        if (distance <= 1 && random.nextInt(100) < 15) {
            combatService.attack(rabbit, player, random, logger);
        } else if (distance <= 4) {
            if (moveAway(world, rabbit, player.getPosition(), random)) {
                logger.log("Lapin fuit le joueur.");
            }
        } else if (random.nextBoolean()) {
            moveRandomly(world, rabbit, random, logger);
        }
    }

    private boolean moveToward(World world, Monstre monster, Point2D target, Random random) {
        int dx = Integer.compare(target.getX(), monster.getPosition().getX());
        int dy = Integer.compare(target.getY(), monster.getPosition().getY());
        return tryMoveOptions(world, monster, dx, dy, random);
    }

    private boolean moveAway(World world, Monstre monster, Point2D target, Random random) {
        int dx = Integer.compare(monster.getPosition().getX(), target.getX());
        int dy = Integer.compare(monster.getPosition().getY(), target.getY());
        return tryMoveOptions(world, monster, dx, dy, random);
    }

    private boolean tryMoveOptions(World world, Monstre monster, int dx, int dy, Random random) {
        List<Direction> options = new ArrayList<>();
        addDirection(options, dx, dy);
        addDirection(options, dx, 0);
        addDirection(options, 0, dy);
        Collections.shuffle(options, random);
        for (Direction direction : options) {
            if (world.moveMonster(monster, direction)) {
                return true;
            }
        }
        return moveRandomly(world, monster, random, null);
    }

    private boolean moveRandomly(World world, Monstre monster, Random random, GameLogger logger) {
        List<Direction> options = new ArrayList<>();
        Collections.addAll(options, MOVES);
        Collections.shuffle(options, random);
        for (Direction direction : options) {
            if (world.moveMonster(monster, direction)) {
                if (logger != null) {
                    logger.log(monster.getDisplayName() + " se deplace.");
                }
                return true;
            }
        }
        return false;
    }

    private void addDirection(List<Direction> options, int dx, int dy) {
        for (Direction direction : MOVES) {
            if (direction.dx() == dx && direction.dy() == dy) {
                options.add(direction);
                return;
            }
        }
    }
}
