package it.unipa.ingsicsoft.battle.strategy;

import it.unipa.ingsicsoft.battle.model.Creature;
import it.unipa.ingsicsoft.battle.model.Move;

public class DefenseMoveStrategy implements MoveStrategy {
    @Override
    public String execute(Creature user, Creature target, Move move) {
        user.setDefending(true);
        if (move.getDefenseBonus() > 0) {
            user.addTemporaryDefense(move.getDefenseBonus());
        }
        return user.getName() + " usa " + move.getName() + " e rafforza la propria difesa!";
    }
}
