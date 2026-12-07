package it.unipa.ingsicsoft.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import it.unipa.ingsicsoft.Main;
import it.unipa.ingsicsoft.entities.Player;
import it.unipa.ingsicsoft.input.InputHandler;

public class GameScreen extends ScreenAdapter {
    private final Main main;
    private SpriteBatch batch;
    private Player player;
    private InputHandler inputHandler;

    public GameScreen(Main main, boolean loadFromSave) {
        this.main = main;
        float startX = 140f;
        float startY = 210f;
        if (loadFromSave) {
            startX = main.getSaveData().getFloat("playerX", 140f);
            startY = main.getSaveData().getFloat("playerY", 210f);
        }
        this.player = new Player(startX, startY);
        this.inputHandler = new InputHandler(player);
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.1f, 0.14f, 0.12f, 1f);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            saveAndReturnToMenu();
            return;
        }

        inputHandler.handleInput(delta);
        player.update(delta);

        batch.begin();
        player.render(batch);
        batch.end();
    }

    private void saveAndReturnToMenu() {
        main.getSaveData().putBoolean("hasSave", true);
        main.getSaveData().putFloat("playerX", player.getPosition().x);
        main.getSaveData().putFloat("playerY", player.getPosition().y);
        main.getSaveData().flush();
        main.returnToMenu();
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (player != null) player.dispose();
    }
}
