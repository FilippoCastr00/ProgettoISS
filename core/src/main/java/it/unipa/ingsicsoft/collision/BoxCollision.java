package it.unipa.ingsicsoft.collision;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class BoxCollision implements Collision {

    @Override
    public Vector2 resolve(Rectangle entityBounds, Rectangle nextBounds, Rectangle obstacle, Vector2 velocity) {
        float resolvedX = nextBounds.x;
        float resolvedY = nextBounds.y;

        // Check the X axis first
        Rectangle testX = new Rectangle(nextBounds.x, entityBounds.y, entityBounds.width, entityBounds.height);
        if (testX.overlaps(obstacle)) {
            // Collision on the X axis
            if (velocity.x > 0) {
                // Moving right: stop at the left side of the obstacle
                resolvedX = obstacle.x - entityBounds.width;
            } else if (velocity.x < 0) {
                // Moving left: stop at the right side of the obstacle
                resolvedX = obstacle.x + obstacle.width;
            }
            velocity.x = 0; // Block only X (allows sliding along the Y axis)
        }

        // Now check the Y axis using the already resolved X
        Rectangle testY = new Rectangle(resolvedX, nextBounds.y, entityBounds.width, entityBounds.height);
        if (testY.overlaps(obstacle)) {
            // Collision on the Y axis
            if (velocity.y > 0) {
                // Moving up
                resolvedY = obstacle.y - entityBounds.height;
            } else if (velocity.y < 0) {
                // Moving down
                resolvedY = obstacle.y + obstacle.height;
            }
            velocity.y = 0; // Block only Y
        }

        return new Vector2(resolvedX, resolvedY);
    }
}
