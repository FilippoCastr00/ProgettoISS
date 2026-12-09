package it.unipa.ingsicsoft;

public class IdleState implements MovementState {
    @Override
    public void handleMove(Character character, float dirX, float dirY) {
        if (dirX != 0f || dirY != 0f) {
            character.setDirection(dirX, dirY);
            if (character.isSprintActive()) {
                character.setState(new SprintState());
            } else {
                character.setState(new WalkState());
            }
        }
    }

    @Override
    public void handleSprint(Character character, boolean sprinting) {
        character.setSprintActive(sprinting);
    }

    @Override
    public void update(Character character, float delta) {
        // Character is stationary
    }
}
