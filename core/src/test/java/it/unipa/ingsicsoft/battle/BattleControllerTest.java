package it.unipa.ingsicsoft.battle;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import org.junit.Before;
import org.junit.Test;
import it.unipa.ingsicsoft.battle.battle_command.UseDissolveCommand;
import it.unipa.ingsicsoft.battle.battle_command.UseMoveCommand;
import it.unipa.ingsicsoft.battle.battle_factory.AlienCreatureFactory;
import it.unipa.ingsicsoft.battle.model.Creature;
import it.unipa.ingsicsoft.battle.model.Move;
import it.unipa.ingsicsoft.battle.model.MoveType;
import it.unipa.ingsicsoft.battle.strategy.AttackMoveStrategy;
import it.unipa.ingsicsoft.battle.strategy.DefenseMoveStrategy;
import java.util.Collections;

public class BattleControllerTest {

    private Creature player;
    private Creature enemy;
    private Move dissolveMove;
    private BattleController controller;
    private BattleObserver mockObserver;

    @Before
    public void setUp() {
        player = AlienCreatureFactory.createProtagonistEmanation();
        Move enemyAttack = new Move("Morso", MoveType.ATTACK, 10, 0, new AttackMoveStrategy());
        enemy = new Creature("Alieno Test", 30, 12, 5, Collections.singletonList(enemyAttack));
        dissolveMove = AlienCreatureFactory.createDissolveMove();

        controller = new BattleController(player, enemy, dissolveMove);
        mockObserver = mock(BattleObserver.class);
        controller.addObserver(mockObserver);
    }

    // TC-17A: Transizione iniziale START_MESSAGE -> PLAYER_TURN
    @Test
    public void testInitialStateTransitionsToPlayerTurn() {
        assertEquals(BattleController.BattleState.START_MESSAGE, controller.getState());
        controller.update(1.7f);
        assertEquals(BattleController.BattleState.PLAYER_TURN, controller.getState());
        verify(mockObserver).onStateChanged(BattleController.BattleState.PLAYER_TURN);
    }

    // TC-17B: Strategia difesa + dimezzamento danno dell'attacco successivo
    @Test
    public void testDefenseAndAttackStrategies() {
        Move defenseMove = player.getMoves().get(1); // Egida Cromatica (+6 dif)
        Move attackMove = player.getMoves().get(0);  // Impulso Eterico (power 18)

        defenseMove.execute(enemy, player);
        assertTrue(enemy.isDefending());
        assertEquals(11, enemy.getDefense()); // 5 base + 6 bonus

        // Danno grezzo: 14 (atk) + 18 (power) - 11 (def) = 21 -> dimezzato per defending = 10
        attackMove.execute(player, enemy);
        assertFalse(enemy.isDefending());
        assertEquals(20, enemy.getCurrentHp());
    }

    // TC-17C & TC-17D: Mossa giocatore, turno nemico e blocco Dissolvenza se nemico vivo
    @Test
    public void testPlayerMoveEnemyTurnAndDissolveBlockedWhileAlive() {
        controller.update(1.7f); // Entra in PLAYER_TURN

        // Dissolvenza non deve avere effetto finché nemico ha HP > 0
        controller.submitCommand(new UseDissolveCommand());
        assertFalse(enemy.isDissolved());
        assertEquals(BattleController.BattleState.PLAYER_TURN, controller.getState());

        // Attacco: 14 + 18 - 5 = 27 danni -> nemico resta a 3 HP -> passa a ENEMY_TURN
        Move attackMove = player.getMoves().get(0);
        controller.submitCommand(new UseMoveCommand(attackMove));
        assertEquals(3, enemy.getCurrentHp());
        assertEquals(BattleController.BattleState.ENEMY_TURN, controller.getState());

        // Avanzamento timer turno nemico -> torna a PLAYER_TURN
        controller.update(1.1f);
        assertEquals(BattleController.BattleState.PLAYER_TURN, controller.getState());
        assertTrue(player.getCurrentHp() < 100);
    }

    // TC-17E: Nemico a 0 HP -> ENEMY_DEFEATED -> Dissolvenza -> Vittoria
    @Test
    public void testEnemyDefeatedDissolveAndVictory() {
        controller.update(1.7f); // PLAYER_TURN
        enemy.takeDamage(25);    // Porta nemico a 5 HP

        Move attackMove = player.getMoves().get(0);
        controller.submitCommand(new UseMoveCommand(attackMove)); // Porta nemico a 0 HP

        assertTrue(enemy.isDefeated());
        assertEquals(BattleController.BattleState.ENEMY_DEFEATED, controller.getState());
        verify(mockObserver).onDissolveAvailable(true);

        // Esegue Dissolvenza
        controller.submitCommand(new UseDissolveCommand());
        assertTrue(enemy.isDissolved());
        assertEquals(BattleController.BattleState.DISSOLVE_ACTION, controller.getState());

        // Completa animazione dissolvenza e chiusura battaglia
        controller.update(1.3f);
        assertEquals(BattleController.BattleState.BATTLE_END, controller.getState());
        controller.update(1.5f);
        verify(mockObserver).onBattleFinished(true);
    }

    // TC-17F: Sconfitta del giocatore
    @Test
    public void testPlayerDefeatTriggersLoss() {
        controller.update(1.7f); // PLAYER_TURN
        player.takeDamage(99);   // Giocatore a 1 HP

        // Usa mossa difensiva per passare il turno al nemico senza ucciderlo
        Move defenseMove = player.getMoves().get(1);
        controller.submitCommand(new UseMoveCommand(defenseMove));
        assertEquals(BattleController.BattleState.ENEMY_TURN, controller.getState());

        controller.update(1.1f); // Il nemico attacca e azzera gli HP del giocatore
        assertTrue(player.isDefeated());
        assertEquals(BattleController.BattleState.BATTLE_END, controller.getState());

        controller.update(1.5f);
        verify(mockObserver).onBattleFinished(false);
    }

    // TC-17G: Verifica AlienCreatureFactory
    @Test
    public void testAlienCreatureFactory() {
        Creature protagonist = AlienCreatureFactory.createProtagonistEmanation();
        Creature wildAlien = AlienCreatureFactory.createWildAlien("kepler_red_grass");
        Move dissolve = AlienCreatureFactory.createDissolveMove();

        assertEquals(100, protagonist.getMaxHp());
        assertEquals(2, protagonist.getMoves().size());
        assertTrue(wildAlien.getMaxHp() > 0);
        assertEquals(MoveType.DISSOLVE, dissolve.getType());
    }
}
