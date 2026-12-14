package it.unipa.ingsicsoft.battle;

import it.unipa.ingsicsoft.battle.model.Creature;

public interface BattleObserver {
    void onStateChanged(BattleController.BattleState newState);
    void onMessage(String message);
    void onHpChanged(Creature playerCreature, Creature enemyCreature);
    void onDissolveAvailable(boolean available);
    void onDissolveTriggered(Creature enemyCreature);
    void onBattleFinished(boolean playerWon);
}
