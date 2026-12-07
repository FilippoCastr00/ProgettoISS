package it.unipa.ingsicsoft.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import it.unipa.ingsicsoft.Main;
import it.unipa.ingsicsoft.commands.PauseBackToMainCommand;
import it.unipa.ingsicsoft.commands.PauseSettingsCommand;
import it.unipa.ingsicsoft.commands.ResumeCommand;
import it.unipa.ingsicsoft.commands.SaveCommand;
import it.unipa.ingsicsoft.entities.Player;
import it.unipa.ingsicsoft.input.InputHandler;
import it.unipa.ingsicsoft.screens.ui.PauseMenu;

public class GameScreen extends ScreenAdapter {
    private static final float VIRTUAL_WIDTH  = 1280f;
    private static final float VIRTUAL_HEIGHT = 720f;

    private final Main main;
    private SpriteBatch batch;
    private FitViewport gameViewport;
    private final Player player;
    private final InputHandler inputHandler;

    private PauseMenu pauseMenu;
    private boolean paused = false;
    private Texture dimOverlay;

    public GameScreen(Main main, boolean loadFromSave) {
        this.main = main;
        float startX = 140f, startY = 210f;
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
        gameViewport = new FitViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        pauseMenu = new PauseMenu(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0f, 0f, 0f, 0.55f));
        pm.fill();
        dimOverlay = new Texture(pm);
        pm.dispose();

        paused = false;
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void resize(int width, int height) {
        if (gameViewport != null) gameViewport.update(width, height, true);
        if (pauseMenu != null) pauseMenu.resize(width, height);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (paused) closePauseMenu();
            else        openPauseMenu();
        }

        if (!paused) {
            inputHandler.handleInput(delta);
            player.update(delta);
        }

        ScreenUtils.clear(0.1f, 0.14f, 0.12f, 1f);

        gameViewport.apply();
        batch.setProjectionMatrix(gameViewport.getCamera().combined);
        batch.begin();
        player.render(batch);
        if (paused) {
            batch.draw(dimOverlay, 0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        }
        batch.end();

        if (paused) {
            pauseMenu.actAndDraw(delta);
        }
    }

    // --- Pausa ---

    public void openPauseMenu() {
        paused = true;
        Gdx.input.setInputProcessor(pauseMenu.getStage());
        rebuildMainPauseMenu();
    }

    public void closePauseMenu() {
        paused = false;
        Gdx.input.setInputProcessor(null);
    }

    private void rebuildMainPauseMenu() {
        pauseMenu.buildMain(
            new ResumeCommand(this),
            new SaveCommand(this),
            new PauseSettingsCommand(this),
            new PauseBackToMainCommand(this)
        );
    }

    public void openPauseSettings() {
        pauseMenu.buildSettings(this::rebuildMainPauseMenu);
    }

    // --- Azioni ---

    public void saveCurrentGame() {
        main.getSaveData().putBoolean("hasSave", true);
        main.getSaveData().putFloat("playerX", player.getPosition().x);
        main.getSaveData().putFloat("playerY", player.getPosition().y);
        main.getSaveData().flush();
        Gdx.app.log("Game", "Partita salvata.");
    }

    public void saveAndReturnToMenu() {
        saveCurrentGame();
        main.returnToMenu();
    }

    @Override
    public void hide() { Gdx.input.setInputProcessor(null); }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (player != null) player.dispose();
        if (pauseMenu != null) pauseMenu.dispose();
        if (dimOverlay != null) dimOverlay.dispose();
    }
}
