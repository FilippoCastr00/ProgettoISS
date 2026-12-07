package it.unipa.ingsicsoft;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;

public class GameScreen extends ScreenAdapter {
    private final Game game;
    private SpriteBatch batch;
    private Character character;
    private InputHandler inputHandler;

    public GameScreen(Game game, boolean loadFromSave) {
        this.game = game;
        float startX = 140f;
        float startY = 210f;
        if (loadFromSave) {
            startX = game.getSaveData().getFloat("playerX", 140f);
            startY = game.getSaveData().getFloat("playerY", 210f);
        }
        this.character = new Character(startX, startY);
        this.inputHandler = new InputHandler(character);
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.1f, 0.14f, 0.12f, 1f);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.getSaveData().putBoolean("hasSave", true);
            game.getSaveData().putFloat("playerX", character.getPosition().x);
            game.getSaveData().putFloat("playerY", character.getPosition().y);
            game.getSaveData().flush();
            game.returnToMenu();
            return;
        }

        inputHandler.handleInput();
        character.update(delta);

        batch.begin();
        character.render(batch);
        batch.end();
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (character != null) character.dispose();
    }
}
