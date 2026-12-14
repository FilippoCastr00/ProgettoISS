package it.unipa.ingsicsoft.battle.strategy;

import it.unipa.ingsicsoft.battle.model.Creature;
import it.unipa.ingsicsoft.battle.model.Move;

public class DissolveMoveStrategy implements MoveStrategy {
    @Override
    public String execute(Creature user, Creature target, Move move) {
        if (!target.isDefeated()) {
            return move.getName() + " può essere usata solo quando " + target.getName() + " ha 0 HP!";
        }
        target.markDissolved();
        return user.getName() + " scatena DISSOLVENZA! L'essenza di " + target.getName() + " si dissolve nell'aria.";
    }
}
