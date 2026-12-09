package it.unipa.ingsicsoft;

public class SprintState implements MovementState {
    private static final float SPRINT_SPEED = 320f;

    @Override
    public void handleMove(Character character, float dirX, float dirY) {
        if (dirX == 0f && dirY == 0f) {
            character.setDirection(0f, 0f);
            character.setState(new IdleState());
        } else {
            character.setDirection(dirX, dirY);
        }
    }

    @Override
    public void handleSprint(Character character, boolean sprinting) {
        character.setSprintActive(sprinting);
        if (!sprinting) {
            character.setState(new WalkState());
        }
    }

    @Override
    public void update(Character character, float delta) {
        character.applyMovement(SPRINT_SPEED, delta);
    }
}
