package it.unipa.ingsicsoft.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import it.unipa.ingsicsoft.entities.Interactable;
import it.unipa.ingsicsoft.entities.WorldProp;
import it.unipa.ingsicsoft.screens.DepthRenderable;

import java.util.List;

public class LabLevelBuilder implements Disposable {
    public static final String MAP_PATH = "maps/test_map.tmx";
    public static final float SPAWN_X   = 620f;
    public static final float SPAWN_Y   = 860f;

    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;

    private Texture transparentTexture;
    private Texture closedDoorTexture;
    private Texture openDoorTexture;

    public Vector2 getSpawnPosition() {
        return new Vector2(SPAWN_X, SPAWN_Y);
    }

    public boolean isLoaded() {
        return map != null && mapRenderer != null;
    }

    public OrthogonalTiledMapRenderer getMapRenderer() {
        return mapRenderer;
    }

    public void build(
        Array<DepthRenderable> renderables,
        List<Rectangle> collisionObstacles,
        List<Interactable> interactables
    ) {
        if (map == null) {
            if (Gdx.files.internal(MAP_PATH).exists()) {
                map = new TmxMapLoader().load(MAP_PATH);
                mapRenderer = new OrthogonalTiledMapRenderer(map);
            } else {
                Gdx.app.error("LabLevelBuilder", "Mappa non trovata in assets/" + MAP_PATH);
                return;
            }
        }

        if (transparentTexture == null) {
            transparentTexture = solidTexture(new Color(0f, 0f, 0f, 0f));
        }
        if (closedDoorTexture == null) {
            closedDoorTexture = solidTexture(new Color(0.85f, 0.50f, 0.15f, 0.75f));
        }
        if (openDoorTexture == null) {
            openDoorTexture = solidTexture(new Color(0.20f, 0.75f, 0.55f, 0.25f));
        }

        loadCollisions(collisionObstacles);
        buildInteractables(renderables, collisionObstacles, interactables);
    }

    private void loadCollisions(List<Rectangle> collisionObstacles) {
        if (map == null) return;

        // 1. Rettangoli da Object Layer chiamato "collisions" (o "Collisions")
        MapLayer collisionLayer = map.getLayers().get("collisions");
        if (collisionLayer == null) {
            collisionLayer = map.getLayers().get("Collisions");
        }
        if (collisionLayer != null) {
            for (MapObject obj : collisionLayer.getObjects()) {
                if (obj instanceof RectangleMapObject) {
                    Rectangle rect = ((RectangleMapObject) obj).getRectangle();
                    collisionObstacles.add(new Rectangle(rect.x, rect.y, rect.width, rect.height));
                }
            }
        }

        // 2. Eventuali collisioni impostate direttamente sui singoli tile del tileset
        float tileWidth  = map.getProperties().get("tilewidth", 32, Integer.class);
        float tileHeight = map.getProperties().get("tileheight", 32, Integer.class);

        for (MapLayer layer : map.getLayers()) {
            if (!(layer instanceof TiledMapTileLayer)) continue;
            TiledMapTileLayer tileLayer = (TiledMapTileLayer) layer;
            for (int x = 0; x < tileLayer.getWidth(); x++) {
                for (int y = 0; y < tileLayer.getHeight(); y++) {
                    TiledMapTileLayer.Cell cell = tileLayer.getCell(x, y);
                    if (cell == null || cell.getTile() == null) continue;
                    TiledMapTile tile = cell.getTile();
                    for (MapObject obj : tile.getObjects()) {
                        if (obj instanceof RectangleMapObject) {
                            Rectangle r = ((RectangleMapObject) obj).getRectangle();
                            collisionObstacles.add(new Rectangle(
                                x * tileWidth + r.x,
                                y * tileHeight + r.y,
                                r.width,
                                r.height
                            ));
                        }
                    }
                }
            }
        }
    }

    private void buildInteractables(
        Array<DepthRenderable> renderables,
        List<Rectangle> collisionObstacles,
        List<Interactable> interactables
    ) {
        final WorldProp[] doorRef = new WorldProp[1];
        WorldProp airlockDoor = new WorldProp.Builder(1320f, 665f, 28f, 150f, closedDoorTexture)
            .solid(collisionObstacles)
            .secondaryTexture(openDoorTexture)
            .interactionMargin(28f)
            .prompt(() -> (doorRef[0] != null && doorRef[0].isToggled())
                ? "[E] Chiudi portellone"
                : "[E] Apri portellone")
            .onInteract((Runnable) () -> {
                if (doorRef[0] != null) {
                    doorRef[0].setSolid(!doorRef[0].isToggled());
                }
            })
            .build();
        doorRef[0] = airlockDoor;
        registerProp(renderables, interactables, airlockDoor, true);

        WorldProp mainTerminal = new WorldProp.Builder(590f, 1110f, 150f, 65f, transparentTexture)
            .solid(collisionObstacles)
            .interactionMargin(24f)
            .prompt(() -> "[E] Controlla terminale")
            .onInteract((Runnable) () -> Gdx.app.log("Lab", "Terminale principale attivato."))
            .build();
        registerProp(renderables, interactables, mainTerminal, true);
    }

    private void registerProp(
        Array<DepthRenderable> renderables,
        List<Interactable> interactables,
        WorldProp prop,
        boolean interactable
    ) {
        renderables.add(prop);
        if (interactable) {
            interactables.add(prop);
        }
    }

    private Texture solidTexture(Color color) {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(color);
        pm.fill();
        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    @Override
    public void dispose() {
        if (mapRenderer != null) mapRenderer.dispose();
        if (map != null) map.dispose();
        if (transparentTexture != null) transparentTexture.dispose();
        if (closedDoorTexture != null) closedDoorTexture.dispose();
        if (openDoorTexture != null) openDoorTexture.dispose();
    }
}
