package it.unipa.ingsicsoft.battle.strategy;

import it.unipa.ingsicsoft.battle.model.Creature;
import it.unipa.ingsicsoft.battle.model.Move;

public class AttackMoveStrategy implements MoveStrategy {
    @Override
    public String execute(Creature user, Creature target, Move move) {
        int rawDamage = Math.max(1, user.getAttack() + move.getPower() - target.getDefense());
        int finalDamage = target.isDefending() ? Math.max(1, rawDamage / 2) : rawDamage;
        target.consumeDefense();
        target.takeDamage(finalDamage);
        return user.getName() + " usa " + move.getName() + "! Infligge " + finalDamage + " danni a " + target.getName() + ".";
    }
}
