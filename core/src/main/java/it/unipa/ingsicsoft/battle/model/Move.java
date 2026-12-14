package it.unipa.ingsicsoft.battle.model;

import it.unipa.ingsicsoft.battle.strategy.MoveStrategy;

public class Move {
    private final String name;
    private final MoveType type;
    private final int power;
    private final int defenseBonus;
    private final MoveStrategy strategy;

    public Move(String name, MoveType type, int power, int defenseBonus, MoveStrategy strategy) {
        this.name = name;
        this.type = type;
        this.power = Math.max(0, power);
        this.defenseBonus = Math.max(0, defenseBonus);
        this.strategy = strategy;
    }

    public String execute(Creature user, Creature target) {
        return strategy.execute(user, target, this);
    }

    public String getName() {
        return name;
    }

    public MoveType getType() {
        return type;
    }

    public int getPower() {
        return power;
    }

    public int getDefenseBonus() {
        return defenseBonus;
    }
}
