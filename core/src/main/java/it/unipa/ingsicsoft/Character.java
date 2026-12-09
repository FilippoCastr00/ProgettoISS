package it.unipa.ingsicsoft;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

public class Character {
    private MovementState currentState;
    private final Vector2 position;
    private final Vector2 direction;
    private boolean sprintActive;
    private final Texture texture;

    public Character(float startX, float startY) {
        this.position = new Vector2(startX, startY);
        this.direction = new Vector2(0f, 0f);
        this.sprintActive = false;
        this.currentState = new IdleState();
        this.texture = new Texture("libgdx.png");
    }

    /**
     * Receiver method called by MoveCommand; delegates to current state.
     */
    public void move(float dirX, float dirY) {
        currentState.handleMove(this, dirX, dirY);
    }

    /**
     * Receiver method called by SprintCommand; delegates to current state.
     */
    public void sprint(boolean active) {
        currentState.handleSprint(this, active);
    }

    public void setState(MovementState newState) {
        this.currentState = newState;
    }

    public MovementState getCurrentState() {
        return currentState;
    }

    public void setDirection(float dirX, float dirY) {
        direction.set(dirX, dirY);
        if (direction.len2() > 1f) {
            direction.nor();
        }
    }

    public void setSprintActive(boolean sprintActive) {
        this.sprintActive = sprintActive;
    }

    public boolean isSprintActive() {
        return sprintActive;
    }

    /**
     * Called by concrete states during update to translate the character on the map.
     */
    public void applyMovement(float speed, float delta) {
        position.x += direction.x * speed * delta;
        position.y += direction.y * speed * delta;

        // Clamp within default map bounds
        position.x = MathUtils.clamp(position.x, 0f, 1280f - texture.getWidth());
        position.y = MathUtils.clamp(position.y, 0f, 720f - texture.getHeight());
    }

    public void update(float delta) {
        currentState.update(this, delta);
    }

    public void render(SpriteBatch batch) {
        batch.draw(texture, position.x, position.y);
    }

    public Vector2 getPosition() {
        return position;
    }

    public void dispose() {
        texture.dispose();
    }
}
