package it.unipa.ingsicsoft.battle.battle_command;

import it.unipa.ingsicsoft.battle.BattleController;
import it.unipa.ingsicsoft.battle.model.Move;

public class UseMoveCommand implements BattleCommand {
    private final Move move;

    public UseMoveCommand(Move move) {
        this.move = move;
    }

    @Override
    public void execute(BattleController controller) {
        controller.performPlayerMove(move);
    }
}
