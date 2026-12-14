package it.unipa.ingsicsoft.battle.battle_factory;

import com.badlogic.gdx.math.MathUtils;
import it.unipa.ingsicsoft.battle.model.Creature;
import it.unipa.ingsicsoft.battle.model.Move;
import it.unipa.ingsicsoft.battle.model.MoveType;
import it.unipa.ingsicsoft.battle.strategy.AttackMoveStrategy;
import it.unipa.ingsicsoft.battle.strategy.DefenseMoveStrategy;
import it.unipa.ingsicsoft.battle.strategy.DissolveMoveStrategy;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class AlienCreatureFactory {

    public static Creature createProtagonistEmanation() {
        Move attack = new Move(
            "Impulso Eterico",
            MoveType.ATTACK,
            18,
            0,
            new AttackMoveStrategy()
        );
        Move defense = new Move(
            "Egida Cromatica",
            MoveType.DEFENSE,
            0,
            6,
            new DefenseMoveStrategy()
        );
        return new Creature("Emanazione", 100, 14, 8, Arrays.asList(attack, defense));
    }

    public static Move createDissolveMove() {
        return new Move(
            "Dissolvenza",
            MoveType.DISSOLVE,
            0,
            0,
            new DissolveMoveStrategy()
        );
    }

    public static Creature createWildAlien(String biome) {
        int roll = MathUtils.random(1);
        if (roll == 0) {
            Move attack = new Move("Spore Cremisi", MoveType.ATTACK, 14, 0, new AttackMoveStrategy());
            Move defense = new Move("Cuticola Spessa", MoveType.DEFENSE, 0, 5, new DefenseMoveStrategy());
            return new Creature("Sporeling di Kepler", 70, 11, 6, Arrays.asList(attack, defense));
        } else {
            Move attack = new Move("Artiglio Rovente", MoveType.ATTACK, 16, 0, new AttackMoveStrategy());
            Move defense = new Move("Carapace Rame", MoveType.DEFENSE, 0, 7, new DefenseMoveStrategy());
            return new Creature("Vespide Rosso", 80, 12, 7, Arrays.asList(attack, defense));
        }
    }

    public static List<Move> defaultEmptyMoves() {
        return Collections.emptyList();
    }
}
