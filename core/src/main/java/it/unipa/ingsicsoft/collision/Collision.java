package it.unipa.ingsicsoft.collision;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public interface Collision{
    /**
     * Resolves collisions modifying the entity's position and velocity.
     * 
     * @param entityBounds entity's current bounding box before movement.
     * @param nextBounds   entity's bounding box at the desired next position.
     * @param obstacle     obstacle's bounding box.
     * @param velocity     entity's current velocity. 
     * @return The new corrected position.
     */
    Vector2 resolve(Rectangle entityBounds, Rectangle nextBounds, 
                    Rectangle obstacle, Vector2 velocity);
}
