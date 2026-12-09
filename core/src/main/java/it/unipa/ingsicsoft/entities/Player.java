package it.unipa.ingsicsoft.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import it.unipa.ingsicsoft.collision.BoxCollision;
import it.unipa.ingsicsoft.collision.Collision;
import it.unipa.ingsicsoft.screens.DepthRenderable;

import java.util.List;

public class Player implements DepthRenderable {
    private static final float DEFAULT_SIZE = 32f;
    private static final float DEFAULT_SPEED = 240f;

    private final Vector2 position;
    private final Texture texture;
    private float speed = DEFAULT_SPEED;

    // --- Collision ---
    private final Rectangle bounds;
    private final Collision collisionStrategy;
    private final List<Rectangle> obstacles; // Only these boxes are solid

    public Player(float x, float y, List<Rectangle> obstacles) {
        this.position = new Vector2(x, y);
        this.obstacles = obstacles;
        this.bounds = new Rectangle(x, y, DEFAULT_SIZE, DEFAULT_SIZE);
        this.collisionStrategy = new BoxCollision();

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.CYAN);
        pm.fill();
        this.texture = new Texture(pm);
        pm.dispose();
    }

    public Vector2 getPosition() { return position; }
    public Rectangle getBounds() { return bounds; }
    public float getCenterX() { return position.x + DEFAULT_SIZE / 2f; }
    public float getCenterY() { return position.y + DEFAULT_SIZE / 2f; }

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = Math.max(0f, speed); }

    /**
     * Moves the player, resolving collisions only against the registered obstacles.
     * There are no world limits: the world is unbounded.
     */
    public void move(float dx, float dy) {
        float nextX = position.x + dx;
        float nextY = position.y + dy;

        Rectangle nextBounds = new Rectangle(nextX, nextY, bounds.width, bounds.height);
        Vector2 resolvedPosition = new Vector2(nextX, nextY);

        for (Rectangle obstacle : obstacles) {
            if (nextBounds.overlaps(obstacle)) {
                // Fresh velocity for each obstacle: the strategy modifies it
                Vector2 velocity = new Vector2(dx, dy);
                resolvedPosition = collisionStrategy.resolve(bounds, nextBounds, obstacle, velocity);
                nextBounds.setPosition(resolvedPosition);
            }
        }

        position.set(resolvedPosition);
        bounds.setPosition(position);
    }

    public void update(float delta) { }

    @Override
    public float getDepthY() { return position.y; }

    @Override
    public void render(SpriteBatch batch) {
        batch.draw(texture, position.x, position.y, DEFAULT_SIZE, DEFAULT_SIZE);
    }

    public void dispose() { texture.dispose(); }
}
