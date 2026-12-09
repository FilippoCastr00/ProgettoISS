package it.unipa.ingsicsoft.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
<<<<<<< HEAD
=======
import com.badlogic.gdx.graphics.OrthographicCamera;
>>>>>>> pausa
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
<<<<<<< HEAD
=======
import com.badlogic.gdx.utils.viewport.Viewport;
>>>>>>> pausa
import it.unipa.ingsicsoft.Main;
import it.unipa.ingsicsoft.commands.PauseBackToMainCommand;
import it.unipa.ingsicsoft.commands.PauseSettingsCommand;
import it.unipa.ingsicsoft.commands.ResumeCommand;
import it.unipa.ingsicsoft.commands.SaveCommand;
import it.unipa.ingsicsoft.entities.Player;
import it.unipa.ingsicsoft.input.InputHandler;
import it.unipa.ingsicsoft.screens.ui.PauseMenu;
<<<<<<< HEAD
=======
import java.util.Comparator;
>>>>>>> pausa

public class GameScreen extends ScreenAdapter {
    private static final float VIRTUAL_WIDTH  = 1280f;
    private static final float VIRTUAL_HEIGHT = 720f;
<<<<<<< HEAD
=======
    private static final float WORLD_WIDTH    = 1280f;
    private static final float WORLD_HEIGHT   = 720f;
    private static final float GRID_STEP      = 64f;
>>>>>>> pausa

    private final Main main;
    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
<<<<<<< HEAD
    private FitViewport gameViewport;
    private final Player player;
    private final InputHandler inputHandler;
=======
    private ShapeRenderer shapeRenderer;
    private Player player;
    private InputHandler inputHandler;
    private final Array<DepthRenderable> renderables = new Array<>();
    private Texture propTexture;
>>>>>>> pausa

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
<<<<<<< HEAD
        gameViewport = new FitViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        pauseMenu = new PauseMenu(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0f, 0f, 0f, 0.55f));
        pm.fill();
        dimOverlay = new Texture(pm);
        pm.dispose();

=======
        shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        camera.position.set(player.getCenterX(), player.getCenterY(), 0f);
        camera.update();

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.CORAL);
        pm.fill();
        propTexture = new Texture(pm);
        pm.dispose();

        renderables.clear();
        renderables.add(player);
        addStaticProp(220f, 240f, 48f, 48f);
        addStaticProp(80f, 160f, 48f, 48f);

        pauseMenu = new PauseMenu(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

        Pixmap dimPm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        dimPm.setColor(new Color(0f, 0f, 0f, 0.55f));
        dimPm.fill();
        dimOverlay = new Texture(dimPm);
        dimPm.dispose();

>>>>>>> pausa
        paused = false;
        Gdx.input.setInputProcessor(null);
    }

<<<<<<< HEAD
    @Override
    public void resize(int width, int height) {
        if (gameViewport != null) gameViewport.update(width, height, true);
=======
    private void addStaticProp(float x, float y, float w, float h) {
        renderables.add(new DepthRenderable() {
            @Override public float getDepthY() { return y; }
            @Override public void render(SpriteBatch sb) { sb.draw(propTexture, x, y, w, h); }
        });
    }

    @Override
    public void resize(int width, int height) {
        if (viewport != null) viewport.update(width, height);
>>>>>>> pausa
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

<<<<<<< HEAD
        ScreenUtils.clear(0.1f, 0.14f, 0.12f, 1f);

        gameViewport.apply();
        batch.setProjectionMatrix(gameViewport.getCamera().combined);
        batch.begin();
        player.render(batch);
        if (paused) {
            batch.draw(dimOverlay, 0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
=======
        camera.position.set(player.getCenterX(), player.getCenterY(), 0f);
        camera.update();

        ScreenUtils.clear(0.1f, 0.14f, 0.12f, 1f);

        renderWorldGrid();

        renderables.sort(Comparator.comparingDouble(DepthRenderable::getDepthY).reversed());

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (DepthRenderable item : renderables) {
            item.render(batch);
        }
        if (paused) {
            batch.draw(dimOverlay, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
>>>>>>> pausa
        }
        batch.end();

        if (paused) {
            pauseMenu.actAndDraw(delta);
        }
    }

<<<<<<< HEAD
=======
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

>>>>>>> pausa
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

<<<<<<< HEAD
=======
    public void loadFromSaveSlot() {
        if (main.getSaveData().getBoolean("hasSave", false)) {
            player.getPosition().set(
                main.getSaveData().getFloat("playerX", 140f),
                main.getSaveData().getFloat("playerY", 210f)
            );
            Gdx.app.log("Game", "Partita caricata.");
        } else {
            Gdx.app.log("Game", "Nessun salvataggio disponibile.");
        }
    }

>>>>>>> pausa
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
<<<<<<< HEAD
=======
        if (propTexture != null) propTexture.dispose();
>>>>>>> pausa
        if (pauseMenu != null) pauseMenu.dispose();
        if (dimOverlay != null) dimOverlay.dispose();
    }
}
