package it.unipa.ingsicsoft.battle.battle_command;

import it.unipa.ingsicsoft.battle.BattleController;

public interface BattleCommand {
    void execute(BattleController controller);
}
