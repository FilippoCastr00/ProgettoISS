package it.unipa.ingsicsoft.battle;

import it.unipa.ingsicsoft.battle.battle_command.BattleCommand;
import it.unipa.ingsicsoft.battle.model.Creature;
import it.unipa.ingsicsoft.battle.model.Move;
import it.unipa.ingsicsoft.battle.strategy.BasicEnemyAI;
import it.unipa.ingsicsoft.battle.strategy.EnemyAIStrategy;

import java.util.ArrayList;
import java.util.List;

public class BattleController {

    public enum BattleState {
        START_MESSAGE,
        PLAYER_TURN,
        ENEMY_TURN,
        ENEMY_DEFEATED,   // HP nemico == 0: attende l'uso di "Dissolvenza"
        DISSOLVE_ACTION,  // Esecuzione di "Dissolvenza"
        BATTLE_END
    }

    private final Creature playerCreature;
    private final Creature enemyCreature;
    private final Move dissolveMove;
    private final EnemyAIStrategy enemyAI;
    private final List<BattleObserver> observers = new ArrayList<>();

    private BattleState state;
    private float stateTimer = 0f;
    private float dissolveProgress = 0f;
    private boolean playerWon = false;
    private boolean battleFinishedNotified = false;

    public BattleController(Creature playerCreature, Creature enemyCreature, Move dissolveMove) {
        this.playerCreature = playerCreature;
        this.enemyCreature = enemyCreature;
        this.dissolveMove = dissolveMove;
        this.enemyAI = new BasicEnemyAI();
        setState(BattleState.START_MESSAGE);
    }

    public void addObserver(BattleObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void submitCommand(BattleCommand command) {
        if (command == null) return;
        command.execute(this);
    }

    public void startEnemyTurn() {
        setState(BattleState.ENEMY_TURN);
    }

    public void update(float delta) {
        stateTimer += delta;

        switch (state) {
            case START_MESSAGE:
                if (stateTimer >= 1.6f) {
                    setState(BattleState.PLAYER_TURN);
                    notifyMessage("Scegli una mossa per " + playerCreature.getName() + ".");
                }
                break;

            case ENEMY_TURN:
                if (stateTimer >= 1.0f) {
                    executeEnemyTurn();
                }
                break;

            case DISSOLVE_ACTION:
                dissolveProgress = Math.min(1f, stateTimer / 1.0f);
                if (stateTimer >= 1.2f) {
                    playerWon = true;
                    setState(BattleState.BATTLE_END);
                    notifyMessage(enemyCreature.getName() + " è stato dissolto. Vittoria!");
                }
                break;

            case BATTLE_END:
                if (stateTimer >= 1.4f && !battleFinishedNotified) {
                    battleFinishedNotified = true;
                    for (BattleObserver obs : observers) {
                        obs.onBattleFinished(playerWon);
                    }
                }
                break;

            default:
                break;
        }
    }

    public void performPlayerMove(Move move) {
        if (state != BattleState.PLAYER_TURN || move == null) return;

        playerCreature.resetTurnModifiers();
        String resultMessage = move.execute(playerCreature, enemyCreature);
        notifyMessage(resultMessage);
        notifyHpChanged();

        if (enemyCreature.isDefeated()) {
            setState(BattleState.ENEMY_DEFEATED);
            notifyDissolveAvailable(true);
            notifyMessage(enemyCreature.getName() + " è a 0 HP! Usa DISSOLVENZA per chiudere lo scontro.");
        } else {
            setState(BattleState.ENEMY_TURN);
        }
    }

    private void executeEnemyTurn() {
        enemyCreature.resetTurnModifiers();
        Move chosenMove = enemyAI.chooseMove(enemyCreature, playerCreature);
        if (chosenMove != null) {
            String resultMessage = chosenMove.execute(enemyCreature, playerCreature);
            notifyMessage(resultMessage);
            notifyHpChanged();
        }

        if (playerCreature.isDefeated()) {
            playerWon = false;
            setState(BattleState.BATTLE_END);
            notifyMessage(playerCreature.getName() + " ha esaurito l'energia...");
        } else {
            setState(BattleState.PLAYER_TURN);
            notifyMessage("È il tuo turno: scegli una mossa.");
        }
    }

    public void performDissolve() {
        if (state != BattleState.ENEMY_DEFEATED || !enemyCreature.isDefeated()) {
            return;
        }

        notifyDissolveAvailable(false);
        dissolveProgress = 0f;
        String msg = dissolveMove.execute(playerCreature, enemyCreature);
        setState(BattleState.DISSOLVE_ACTION);
        notifyMessage(msg);
        for (BattleObserver obs : observers) {
            obs.onDissolveTriggered(enemyCreature);
        }
    }

    private void setState(BattleState newState) {
        this.state = newState;
        this.stateTimer = 0f;
        if (newState != BattleState.BATTLE_END) {
            this.battleFinishedNotified = false;
        }
        for (BattleObserver obs : observers) {
            obs.onStateChanged(newState);
        }
        if (newState == BattleState.START_MESSAGE) {
            notifyMessage("Un selvatico " + enemyCreature.getName() + " appare! " + playerCreature.getName() + " entra in campo.");
        }
    }

    private void notifyMessage(String msg) {
        for (BattleObserver obs : observers) {
            obs.onMessage(msg);
        }
    }

    private void notifyHpChanged() {
        for (BattleObserver obs : observers) {
            obs.onHpChanged(playerCreature, enemyCreature);
        }
    }

    private void notifyDissolveAvailable(boolean available) {
        for (BattleObserver obs : observers) {
            obs.onDissolveAvailable(available);
        }
    }

    public BattleState getState() {
        return state;
    }

    public float getDissolveAlpha() {
        return state == BattleState.DISSOLVE_ACTION ? Math.max(0f, 1f - dissolveProgress) : (enemyCreature.isDissolved() ? 0f : 1f);
    }

    public Creature getPlayerCreature() {
        return playerCreature;
    }

    public Creature getEnemyCreature() {
        return enemyCreature;
    }

    public Move getDissolveMove() {
        return dissolveMove;
    }
}
