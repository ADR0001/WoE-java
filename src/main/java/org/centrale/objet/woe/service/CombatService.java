package org.centrale.objet.woe.service;

import org.centrale.objet.woe.model.CombatResult;
import org.centrale.objet.woe.model.Creature;

import java.util.Random;

public class CombatService {
    public CombatResult attack(Creature attacker, Creature target, Random random, GameLogger logger) {
        CombatResult result = attacker.attack(target, random);
        logger.log(result.getMessage());
        return result;
    }

    public CombatResult counterAttack(Creature attacker, Creature target, double damageRatio, GameLogger logger) {
        if (attacker.isDead()) {
            CombatResult result = CombatResult.failed(attacker.getDisplayName() + " est deja mort.");
            logger.log(result.getMessage());
            return result;
        }
        if (target == null || target.isDead()) {
            CombatResult result = CombatResult.failed("Aucune cible valide pour la riposte.");
            logger.log(result.getMessage());
            return result;
        }
        if (!attacker.canAttack(target)) {
            CombatResult result = CombatResult.failed(attacker.getDisplayName() + " est trop loin pour riposter.");
            logger.log(result.getMessage());
            return result;
        }

        int damage = Math.max(1, (int) Math.round(attacker.getAttackDamage() * damageRatio));
        target.receiveDamage(damage);
        String message = "Riposte reussie : " + attacker.getDisplayName() + " inflige "
                + damage + " degats a " + target.getDisplayName();
        if (target.isDead()) {
            message += " - cible eliminee.";
        }
        CombatResult result = CombatResult.success(message, damage);
        logger.log(result.getMessage());
        return result;
    }
}
