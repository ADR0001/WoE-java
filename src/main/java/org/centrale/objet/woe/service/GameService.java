package org.centrale.objet.woe.service;

import org.centrale.objet.woe.model.Direction;
import org.centrale.objet.woe.model.Personnage;
import org.centrale.objet.woe.model.World;

import java.util.List;

public class GameService {
    private final GameEngine engine = new GameEngine();

    public World getWorld() {
        return engine.getWorld();
    }

    public void setWorld(World world) {
        engine.setWorld(world);
    }

    public List<String> newGame(String playerType, int difficulty) {
        return engine.newGame(playerType, difficulty);
    }

    public List<String> move(Direction direction) {
        return engine.playerMove(direction);
    }

    public List<String> attackNearest() {
        return engine.playerAttackNearest();
    }

    public boolean isGameFinished() {
        return engine.isFinished();
    }

    public boolean isGameOver() {
        return engine.isGameOver();
    }

    public boolean isVictory() {
        return engine.isVictory();
    }

    public String status() {
        Personnage player = getWorld().getPlayer();
        return String.format("%s | PV=%d | ATK=%d | Position=%s | Monstres vivants=%d",
                player.getDisplayName(), player.getHealthPoints(), player.getAttackDamage(),
                player.getPosition(), getWorld().getLivingMonsters().size());
    }
}
