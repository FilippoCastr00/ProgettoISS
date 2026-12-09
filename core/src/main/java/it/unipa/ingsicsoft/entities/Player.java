package it.unipa.ingsicsoft.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import it.unipa.ingsicsoft.collision.Collision;
import it.unipa.ingsicsoft.collision.BoxCollision;
import it.unipa.ingsicsoft.screens.DepthRenderable;

import java.util.List;

public class Player implements DepthRenderable {
    private static final float DEFAULT_SIZE = 32f;
    private static final float DEFAULT_SPEED = 240f;

    private final Vector2 position;
    private final Texture texture;
    private float speed = DEFAULT_SPEED;

    // --- Collision variables ---
    private final Rectangle bounds;
    private final Collision collisionStrategy;
    private final List<Rectangle> obstacles; // Reference to map obstacles

    public Player(float x, float y, List<Rectangle> obstacles) {
        this.position = new Vector2(x, y);
        this.obstacles = obstacles;
        
        // Initialize the hitbox (using the entity's size)
        this.bounds = new Rectangle(x, y, DEFAULT_SIZE, DEFAULT_SIZE);
        
        // Inject the Collision Strategy
        this.collisionStrategy = new BoxCollision();

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.CYAN);
        pm.fill();
        this.texture = new Texture(pm);
        pm.dispose();
    }

    public Vector2 getPosition() { return position; }
    public float getCenterX() { return position.x + DEFAULT_SIZE / 2f; }
    public float getCenterY() { return position.y + DEFAULT_SIZE / 2f; }

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = Math.max(0f, speed); }

    /**
     * Moves the player applying collision resolution.
     * 
     * @param dx The desired movement on the X axis.
     * @param dy The desired movement on the Y axis.
     */
    public void move(float dx, float dy) {
        // 1. Calculate the desired next position
        float nextX = position.x + dx;
        float nextY = position.y + dy;
        
        // 2. Create the next bounding box
        Rectangle nextBounds = new Rectangle(nextX, nextY, bounds.width, bounds.height);
        
        // 3. Create a velocity vector for the Strategy
        Vector2 velocity = new Vector2(dx, dy);
        
        Vector2 resolvedPosition = new Vector2(nextX, nextY);

        // 4. Resolve collisions with all obstacles
        for (Rectangle obstacle : obstacles) {
            if (nextBounds.overlaps(obstacle)) {
                resolvedPosition = collisionStrategy.resolve(
                    bounds, nextBounds, obstacle, velocity
                );
                // Update nextBounds to reflect the resolved position for the next iteration
                nextBounds.setPosition(resolvedPosition);
            }
        }

        // 5. Apply world boundaries (clamping to map size)
        // Assuming a 1280x720 map, adjust these values if your map is different
        resolvedPosition.x = MathUtils.clamp(resolvedPosition.x, 0f, 1280f - DEFAULT_SIZE);
        resolvedPosition.y = MathUtils.clamp(resolvedPosition.y, 0f, 720f - DEFAULT_SIZE);

        // 6. Apply the final resolved position
        position.set(resolvedPosition);
        bounds.setPosition(position); // Update the hitbox position
    }

    public void update(float delta) { }

    @Override
    public float getDepthY() { return position.y; }

    @Override
    public void render(SpriteBatch batch) {
        batch.draw(texture, position.x, position.y, DEFAULT_SIZE, DEFAULT_SIZE);
        
        // (Optional) Debug: Draw the hitbox to see it visually
        // You'll need a ShapeRenderer for this, usually managed in the Screen class.
    }

    public void dispose() { texture.dispose(); }
}
