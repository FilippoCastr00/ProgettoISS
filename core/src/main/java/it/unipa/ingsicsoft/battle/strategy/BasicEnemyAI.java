package it.unipa.ingsicsoft.battle.strategy;

import com.badlogic.gdx.math.MathUtils;
import it.unipa.ingsicsoft.battle.model.Creature;
import it.unipa.ingsicsoft.battle.model.Move;
import it.unipa.ingsicsoft.battle.model.MoveType;

import java.util.List;

public class BasicEnemyAI implements EnemyAIStrategy {
    @Override
    public Move chooseMove(Creature self, Creature playerCreature) {
        List<Move> moves = self.getMoves();
        if (moves.isEmpty()) {
            return null;
        }

        Move attackMove = null;
        Move defenseMove = null;

        for (Move m : moves) {
            if (m.getType() == MoveType.ATTACK && attackMove == null) {
                attackMove = m;
            } else if (m.getType() == MoveType.DEFENSE && defenseMove == null) {
                defenseMove = m;
            }
        }

        if (attackMove == null) return defenseMove;
        if (defenseMove == null) return attackMove;

        if (self.isDefending()) {
            return attackMove;
        }

        float hpRatio = (float) self.getCurrentHp() / (float) self.getMaxHp();
        float defenseChance = hpRatio <= 0.5f ? 0.5f : 0.25f;
        return MathUtils.random() < defenseChance ? defenseMove : attackMove;
    }
}
