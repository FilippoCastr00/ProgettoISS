package it.unipa.ingsicsoft;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;

public class GameScreen extends ScreenAdapter {
    private final Game game;
    private SpriteBatch batch;
    private Texture playerTexture;
    private float playerX = 140f;
    private float playerY = 210f;

    public GameScreen(Game game, boolean loadFromSave) {
        this.game = game;
        if (loadFromSave) {
            playerX = game.getSaveData().getFloat("playerX", 140f);
            playerY = game.getSaveData().getFloat("playerY", 210f);
        }
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        playerTexture = new Texture("libgdx.png");
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.1f, 0.12f, 0.16f, 1f);

        // Quick save and return to menu on ESC
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.getSaveData().putBoolean("hasSave", true);
            game.getSaveData().putFloat("playerX", playerX);
            game.getSaveData().putFloat("playerY", playerY);
            game.getSaveData().flush();
            game.returnToMenu();
            return;
        }

        batch.begin();
        batch.draw(playerTexture, playerX, playerY);
        batch.end();
    }


    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (playerTexture != null) playerTexture.dispose();
    }
}
