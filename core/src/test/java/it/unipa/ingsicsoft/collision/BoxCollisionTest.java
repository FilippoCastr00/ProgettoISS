package it.unipa.ingsicsoft.collision;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import it.unipa.ingsicsoft.GdxTestRunner;
import it.unipa.ingsicsoft.entities.Player;
import it.unipa.ingsicsoft.entities.WorldProp;
import java.util.ArrayList;
import java.util.List;

public class BoxCollisionTest {

    private BoxCollision collision;
    private Rectangle entityBounds;

    @Before
    public void setUp() {
        collision = new BoxCollision();
        entityBounds = new Rectangle(0f, 0f, 32f, 32f);
        assertNotNull(collision);
    }

    @After
    public void tearDown() {
        collision = null;
        entityBounds = null;
        assertNull(collision);
    }

    // TC-01: Collisione su X con scorrimento libero su Y
    @Test
    public void testResolveVerticalSliding() {
        Rectangle obstacle = new Rectangle(0f, 40f, 32f, 32f);
        Rectangle nextBounds = new Rectangle(10f, 45f, 32f, 32f);
        Vector2 velocity = new Vector2(10f, 5f);

        Vector2 resolved = collision.resolve(entityBounds, nextBounds, obstacle, velocity);

        assertEquals(10.0f, resolved.x, 0.001f);
        assertEquals(8.0f, resolved.y, 0.001f); // 40f - 32f = 8.0f
        assertEquals(10f, velocity.x, 0.001f);
        assertEquals(0f, velocity.y, 0.001f);
    }
    

    // TC-03: Nessuna collisione
    @Test
    public void testResolveNoCollision() {
        Rectangle obstacle = new Rectangle(200f, 200f, 32f, 32f);
        Rectangle nextBounds = new Rectangle(10f, 10f, 32f, 32f);
        Vector2 velocity = new Vector2(10f, 10f);

        Vector2 resolved = collision.resolve(entityBounds, nextBounds, obstacle, velocity);

        assertEquals(10f, resolved.x, 0.001f);
        assertEquals(10f, resolved.y, 0.001f);
        assertEquals(10f, velocity.x, 0.001f);
        assertEquals(10f, velocity.y, 0.001f);
    }

    // TC-04 & TC-05: Player contro ostacoli e apertura WorldProp (portellone)
    @Test
    public void testPlayerAndDynamicWorldPropObstacle() {
        GdxTestRunner.init();
        List<Rectangle> obstacles = new ArrayList<>();
        Player player = new Player(0f, 0f, obstacles);

        WorldProp door = new WorldProp.Builder(40f, 0f, 32f, 32f, null)
                .solid(obstacles)
                .onInteract((Runnable) () -> {})
                .build();

        assertEquals(1, obstacles.size());

        // Il player tenta di avanzare di 20px verso l'ostacolo a x=40: si ferma a x=8 (8+32=40)
        player.move(20f, 0f);
        assertEquals(8f, player.getPosition().x, 0.001f);

        // Apertura del prop: rimuove l'ostacolo
        door.interact(player);
        door.setSolid(false);
        assertTrue(door.isToggled());
        assertEquals(0, obstacles.size());

        player.move(20f, 0f);
        assertEquals(28f, player.getPosition().x, 0.001f);
        player.dispose();
    }
}
