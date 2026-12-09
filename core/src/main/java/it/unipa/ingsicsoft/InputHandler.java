package it.unipa.ingsicsoft;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class InputHandler {
    private final MoveCommand moveCommand;
    private final SprintCommand sprintCommand;

    public InputHandler(Character character) {
        this.moveCommand = new MoveCommand(character);
        this.sprintCommand = new SprintCommand(character);
    }

    public void handleInput() {
        float dirX = 0f;
        float dirY = 0f;

        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            dirX -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            dirX += 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            dirY += 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            dirY -= 1f;
        }

        boolean sprinting = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)
                || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);

        sprintCommand.setSprinting(sprinting);
        sprintCommand.execute();

        moveCommand.setDirection(dirX, dirY);
        moveCommand.execute();
    }
}
