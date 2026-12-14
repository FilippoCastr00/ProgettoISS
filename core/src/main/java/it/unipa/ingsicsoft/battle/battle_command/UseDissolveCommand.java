package it.unipa.ingsicsoft.battle.battle_command;

import it.unipa.ingsicsoft.battle.BattleController;

public class UseDissolveCommand implements BattleCommand {
    @Override
    public void execute(BattleController controller) {
        controller.performDissolve();
    }
}
