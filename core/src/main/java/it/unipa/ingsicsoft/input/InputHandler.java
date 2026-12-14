package it.unipa.ingsicsoft.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import it.unipa.ingsicsoft.entities.Player;

public class InputHandler {
    private final Player player;
    private final Runnable onInteract;

    public InputHandler(Player player) {
        this(player, null);
    }

    public InputHandler(Player player, Runnable onInteract) {
        this.player = player;
        this.onInteract = onInteract;
    }

    public void handleInput(float delta) {
        if (player == null) return;

        // Check for Shift key to toggle between walking and running
        boolean isRunning = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);
        player.setSpeedMultiplier(isRunning ? 2.0f : 1.0f);

        float dx = 0f;
        float dy = 0f;

        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            dx -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            dx += 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            dy += 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            dy -= 1f;
        }

        // Check if player is moving
        boolean isMoving = (dx != 0f || dy != 0f);

        if (dx != 0f && dy != 0f) {
            float invSqrt2 = 0.70710678f;
            dx *= invSqrt2;
            dy *= invSqrt2;
        }

        float speed = player.getCurrentSpeed();
        player.move(dx * speed * delta, dy * speed * delta);
        
        // Update animation with movement state - pass dx and dy as moveX and moveY
        player.update(delta, isMoving, dx, dy);

        if (onInteract != null && (Gdx.input.isKeyJustPressed(Input.Keys.E) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE))) {
            onInteract.run();
        }
    }
}
