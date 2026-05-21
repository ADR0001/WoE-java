package org.centrale.objet.woe.service;

import org.centrale.objet.woe.model.CombatResult;
import org.centrale.objet.woe.model.Direction;
import org.centrale.objet.woe.model.Monstre;
import org.centrale.objet.woe.model.Personnage;
import org.centrale.objet.woe.model.World;

import java.util.List;
import java.util.Random;

public class GameEngine {
    private final Random random = new Random();
    private final GameLogger logger = new GameLogger();
    private final CombatService combatService = new CombatService();
    private final EnemyAI enemyAI = new EnemyAI();

    private World world;
    private boolean gameOver;
    private boolean victory;
    private Difficulty difficulty = Difficulty.NORMAL;

    public GameEngine() {
        newGame("archer", 6);
    }

    public World getWorld() {
        return world;
    }

    public void setWorld(World world) {
        this.world = world;
        this.gameOver = false;
        this.victory = false;
        updateOutcome();
    }

    public List<String> newGame(String playerType, int difficulty) {
        this.difficulty = Difficulty.fromLevel(difficulty);
        this.world = World.randomWorld(20, 20, playerType, difficulty);
        this.gameOver = false;
        this.victory = false;
        logger.log("Nouvelle partie lancee en difficulte " + this.difficulty + ".");
        logger.logAll(world.collectObjectsOnPlayer());
        updateOutcome();
        return logger.drain();
    }

    public List<String> playerMove(Direction direction) {
        if (isFinished()) {
            logger.log("La partie est terminee.");
            return logger.drain();
        }
        if (world.movePlayer(direction)) {
            logger.log("Joueur deplace en " + world.getPlayer().getPosition() + ".");
            logger.logAll(world.collectObjectsOnPlayer());
            playEnemyTurn();
        } else {
            logger.log("Deplacement impossible : case occupee ou hors limite.");
        }
        return logger.drain();
    }

    public List<String> playerAttackNearest() {
        if (isFinished()) {
            logger.log("La partie est terminee.");
            return logger.drain();
        }

        Monstre target = world.findNearestMonster();
        if (target == null) {
            logger.log("Aucun monstre vivant.");
            updateOutcome();
            return logger.drain();
        }

        Personnage player = world.getPlayer();
        CombatResult result = combatService.attack(player, target, random, logger);
        handleCounterAttack(target, player);
        if (result.isSuccess()) {
            removeDeadMonsters();
        }
        playEnemyTurn();
        return logger.drain();
    }

    public boolean isFinished() {
        return gameOver || victory;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isVictory() {
        return victory;
    }

    private void playEnemyTurn() {
        removeDeadMonsters();
        updateOutcome();
        if (isFinished()) {
            return;
        }
        logger.log("Tour des ennemis.");
        enemyAI.playEnemyTurn(world, combatService, logger, random);
        removeDeadMonsters();
        updateOutcome();
    }

    private void handleCounterAttack(Monstre target, Personnage player) {
        if (target.isDead()) {
            return;
        }
        if (!target.canAttack(player)) {
            logger.log(target.getDisplayName() + " est trop loin pour riposter.");
            return;
        }
        double probability = DifficultyConfig.getCounterAttackProbability(difficulty);
        if (random.nextDouble() < probability) {
            logger.log(target.getDisplayName() + " tente une riposte.");
            double ratio = DifficultyConfig.getCounterAttackDamageRatio(difficulty);
            combatService.counterAttack(target, player, ratio, logger);
        } else {
            logger.log(target.getDisplayName() + " ne riposte pas.");
        }
    }

    private void removeDeadMonsters() {
        int removed = world.removeDeadMonsters();
        if (removed > 0) {
            logger.log(removed + " monstre(s) retire(s) de la grille.");
        }
    }

    private void updateOutcome() {
        if (!gameOver && world.isGameOver()) {
            gameOver = true;
            logger.log("Game Over : le joueur est mort.");
        } else if (!victory && world.isVictory()) {
            victory = true;
            logger.log("Victoire : tous les monstres sont vaincus.");
        }
    }
}
