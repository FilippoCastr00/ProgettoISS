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
import it.unipa.ingsicsoft.screens.DepthRenderable;
import it.unipa.ingsicsoft.entities.Player;
import it.unipa.ingsicsoft.input.InputHandler;
import java.util.Comparator;

public class GameScreen extends ScreenAdapter {
    private static final float WORLD_WIDTH = 1280f;
    private static final float WORLD_HEIGHT = 720f;
    private static final float GRID_STEP = 64f;

    private final Main main;
    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Player player;
    private InputHandler inputHandler;
    private final Array<DepthRenderable> renderables = new Array<>();
    private Texture propTexture;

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
    }

    private void addStaticProp(float x, float y, float w, float h) {
        renderables.add(new DepthRenderable() {
            @Override
            public float getDepthY() {
                return y;
            }

            @Override
            public void render(SpriteBatch sb) {
                sb.draw(propTexture, x, y, w, h);
            }
        });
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

        camera.position.set(player.getCenterX(), player.getCenterY(), 0f);
        camera.update();

        renderWorldGrid();

        // Ordina per profondità: y maggiore prima (dietro), y minore dopo (davanti)
        renderables.sort(Comparator.comparingDouble(DepthRenderable::getDepthY).reversed());

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (DepthRenderable item : renderables) {
            item.render(batch);
        }
        batch.end();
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

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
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
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (player != null) player.dispose();
        if (propTexture != null) propTexture.dispose();
    }
}
