package it.unipa.ingsicsoft.battle.strategy;

import it.unipa.ingsicsoft.battle.model.Creature;
import it.unipa.ingsicsoft.battle.model.Move;

public interface MoveStrategy {
    String execute(Creature user, Creature target, Move move);
}
