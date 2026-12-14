package it.unipa.ingsicsoft.battle.strategy;

import it.unipa.ingsicsoft.battle.model.Creature;
import it.unipa.ingsicsoft.battle.model.Move;

public interface EnemyAIStrategy {
    Move chooseMove(Creature self, Creature playerCreature);
}
