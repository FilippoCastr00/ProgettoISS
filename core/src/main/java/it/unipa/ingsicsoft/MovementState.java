package it.unipa.ingsicsoft;

public interface MovementState {
    void handleMove(Character character, float dirX, float dirY);
    void handleSprint(Character character, boolean sprinting);
    void update(Character character, float delta);
}
