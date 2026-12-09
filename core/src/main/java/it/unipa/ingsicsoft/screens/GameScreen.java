package it.unipa.ingsicsoft.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import it.unipa.ingsicsoft.Main;
import it.unipa.ingsicsoft.commands.PauseBackToMainCommand;
import it.unipa.ingsicsoft.commands.PauseSettingsCommand;
import it.unipa.ingsicsoft.commands.ResumeCommand;
import it.unipa.ingsicsoft.commands.SaveCommand;
import it.unipa.ingsicsoft.entities.Player;
import it.unipa.ingsicsoft.input.InputHandler;
import it.unipa.ingsicsoft.screens.ui.PauseMenu;

import java.util.Comparator;

public class GameScreen extends ScreenAdapter {
    private static final float WORLD_WIDTH  = 1280f;
    private static final float WORLD_HEIGHT = 720f;
    private static final float GRID_STEP    = 64f;

    // Gli oggetti con y piu' alta sono "dietro", quindi vanno disegnati prima
    private static final Comparator<DepthRenderable> DEPTH_ORDER =
            (a, b) -> Float.compare(b.getDepthY(), a.getDepthY());

    private final Main main;
    private final Player player;
    private final InputHandler inputHandler;
    private final Array<DepthRenderable> renderables = new Array<>();

    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Texture propTexture;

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
        shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        camera.position.set(player.getCenterX(), player.getCenterY(), 0f);
        camera.update();

        propTexture = solidTexture(Color.CORAL);
        dimOverlay = solidTexture(new Color(0f, 0f, 0f, 0.55f));

        renderables.clear();
        renderables.add(player);
        addStaticProp(220f, 240f, 48f, 48f);
        addStaticProp(80f, 160f, 48f, 48f);

        pauseMenu = new PauseMenu(WORLD_WIDTH, WORLD_HEIGHT);

        paused = false;
        Gdx.input.setInputProcessor(null);
    }

    private Texture solidTexture(Color color) {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(color);
        pm.fill();
        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    private void addStaticProp(final float x, final float y, final float w, final float h) {
        renderables.add(new DepthRenderable() {
            @Override public float getDepthY() { return y; }
            @Override public void render(SpriteBatch sb) { sb.draw(propTexture, x, y, w, h); }
        });
    }

    @Override
    public void resize(int width, int height) {
        if (viewport != null) viewport.update(width, height);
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

        camera.position.set(player.getCenterX(), player.getCenterY(), 0f);
        camera.update();

        ScreenUtils.clear(0.1f, 0.14f, 0.12f, 1f);
        viewport.apply();

        renderWorldGrid();

        renderables.sort(DEPTH_ORDER);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (DepthRenderable item : renderables) {
            item.render(batch);
        }
        if (paused) {
            // l'overlay segue la camera, cosi' copre sempre tutto lo schermo
            float w = viewport.getWorldWidth();
            float h = viewport.getWorldHeight();
            batch.draw(dimOverlay, camera.position.x - w / 2f, camera.position.y - h / 2f, w, h);
        }
        batch.end();

        if (paused) {
            pauseMenu.actAndDraw(delta);
        }
    }

    private void renderWorldGrid() {
        float halfW = (viewport.getWorldWidth() * camera.zoom) / 2f + GRID_STEP;
        float halfH = (viewport.getWorldHeight() * camera.zoom) / 2f + GRID_STEP;

        float minX = (float) (Math.floor((camera.position.x - halfW) / GRID_STEP) * GRID_STEP);
        float maxX = (float) (Math.ceil((camera.position.x + halfW) / GRID_STEP) * GRID_STEP);
        float minY = (float) (Math.floor((camera.position.y - halfH) / GRID_STEP) * GRID_STEP);
        float maxY = (float) (Math.ceil((camera.position.y + halfH) / GRID_STEP) * GRID_STEP);

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0.18f, 0.24f, 0.21f, 1f);

        for (float x = minX; x <= maxX; x += GRID_STEP) {
            shapeRenderer.line(x, minY, x, maxY);
        }
        for (float y = minY; y <= maxY; y += GRID_STEP) {
            shapeRenderer.line(minX, y, maxX, y);
        }

        shapeRenderer.setColor(Color.RED);
        shapeRenderer.line(minX, 0f, maxX, 0f);
        shapeRenderer.setColor(Color.GREEN);
        shapeRenderer.line(0f, minY, 0f, maxY);

        shapeRenderer.end();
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
        pauseMenu.setOnCancel(this::closePauseMenu);
    }

    public void openPauseSettings() {
        pauseMenu.buildSettings(this::rebuildMainPauseMenu);
        pauseMenu.setOnCancel(this::rebuildMainPauseMenu);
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
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (player != null) player.dispose();
        if (propTexture != null) propTexture.dispose();
        if (pauseMenu != null) pauseMenu.dispose();
        if (dimOverlay != null) dimOverlay.dispose();
    }
}
