package it.unipa.ingsicsoft.battle.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Creature {
    private final String name;
    private final int maxHp;
    private int currentHp;
    private final int baseAttack;
    private final int baseDefense;
    private int tempDefenseBonus;
    private boolean defending;
    private boolean dissolved;
    private final List<Move> moves = new ArrayList<>();

    public Creature(String name, int maxHp, int baseAttack, int baseDefense, List<Move> moves) {
        this.name = name;
        this.maxHp = Math.max(1, maxHp);
        this.currentHp = this.maxHp;
        this.baseAttack = Math.max(1, baseAttack);
        this.baseDefense = Math.max(0, baseDefense);
        if (moves != null) {
            this.moves.addAll(moves);
        }
    }

    public void takeDamage(int amount) {
        this.currentHp = Math.max(0, this.currentHp - Math.max(0, amount));
    }

    public boolean isDefeated() {
        return currentHp <= 0;
    }

    public int getAttack() {
        return baseAttack;
    }

    public int getDefense() {
        return baseDefense + tempDefenseBonus;
    }

    public void addTemporaryDefense(int bonus) {
        this.tempDefenseBonus += Math.max(0, bonus);
    }

    public void resetTurnModifiers() {
        this.defending = false;
        this.tempDefenseBonus = 0;
    }

    public void consumeDefense() {
        this.defending = false;
    }

    public boolean isDefending() {
        return defending;
    }

    public void setDefending(boolean defending) {
        this.defending = defending;
    }

    public boolean isDissolved() {
        return dissolved;
    }

    public void markDissolved() {
        this.dissolved = true;
    }

    public String getName() {
        return name;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public void setCurrentHp(int hp) {
        this.currentHp = Math.max(0, Math.min(this.maxHp, hp));
    }

    public List<Move> getMoves() {
        return Collections.unmodifiableList(moves);
    }

    public int cureHp(int amount) {
        if (amount <= 0 || currentHp <= 0 || currentHp >= maxHp) {
            return 0;
        }
        int before = this.currentHp;
        this.currentHp = Math.min(this.maxHp, this.currentHp + amount);
        return this.currentHp - before;
    }
}
