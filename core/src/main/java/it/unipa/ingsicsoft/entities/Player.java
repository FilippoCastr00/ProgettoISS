package it.unipa.ingsicsoft.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

public class Player {
    private static final float DEFAULT_SIZE = 32f;
    private static final float DEFAULT_SPEED = 240f;

    private final Vector2 position;
    private final Texture texture;
    private float speed = DEFAULT_SPEED;

    public Player(float x, float y) {
        this.position = new Vector2(x, y);
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.CYAN);
        pm.fill();
        this.texture = new Texture(pm);
        pm.dispose();
    }

    public Vector2 getPosition() {
        return position;
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = Math.max(0f, speed);
    }

    public void move(float dx, float dy) {
        position.add(dx, dy);
    }

    public void update(float delta) {
        // Aggiornamenti logici del player per frame
    }

    public void render(SpriteBatch batch) {
        batch.draw(texture, position.x, position.y, DEFAULT_SIZE, DEFAULT_SIZE);
    }

    public void dispose() {
        texture.dispose();
    }
}
