package it.unipa.ingsicsoft.screens;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public interface DepthRenderable {
    float getDepthY();
    void render(SpriteBatch batch);
}
