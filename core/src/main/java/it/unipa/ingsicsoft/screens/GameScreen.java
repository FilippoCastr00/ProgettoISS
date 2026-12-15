package it.unipa.ingsicsoft.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import it.unipa.ingsicsoft.Main;
import it.unipa.ingsicsoft.commands.PauseBackToMainCommand;
import it.unipa.ingsicsoft.commands.PauseSettingsCommand;
import it.unipa.ingsicsoft.commands.ResumeCommand;
import it.unipa.ingsicsoft.commands.SaveCommand;
import it.unipa.ingsicsoft.encounter.EncounterSystem;
import it.unipa.ingsicsoft.encounter.EncounterZone;
import it.unipa.ingsicsoft.entities.Interactable;
import it.unipa.ingsicsoft.entities.Player;
import it.unipa.ingsicsoft.entities.WorldProp;
import it.unipa.ingsicsoft.input.InputHandler;
import it.unipa.ingsicsoft.screens.ui.PauseMenu;
import it.unipa.ingsicsoft.battle.battle_ui.BattleScreen;
import it.unipa.ingsicsoft.battle.battle_ui.TransitionOverlay;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GameScreen extends ScreenAdapter {
    private static final float WORLD_WIDTH  = 1280f;
    private static final float WORLD_HEIGHT = 720f;
    private static final float GRID_STEP    = 64f;
    private static final float RPG_ZOOM     = 0.65f;

    private static final String DEFAULT_MAP_PATH     = "maps/test_map.tmx";
    private static final String OUTSIDE_MAP_PATH     = "maps/outside_map.tmx";
    private static final String ENCOUNTERS_LAYER_NAME = "encounters";
    private static final float DEFAULT_ENCOUNTER_CHANCE = 0.10f;
    private static final String KEYCARD_TEXTURE      = "objects/key-card.png";
    private static final String DEFAULT_KEY_ID       = "airlock_key";

    private static final int SPAWN_TILE_X         = 5;
    private static final int SPAWN_TILE_Y         = 14;
    private static final int OUTSIDE_SPAWN_TILE_X = 2;
    private static final int OUTSIDE_SPAWN_TILE_Y = 14;
    private static final float LAB_SPAWN_X        = 620f;
    private static final float LAB_SPAWN_Y        = 860f;

    // Portellone apribile con E: colonna 39, righe da 14 a 18 (coordinate Tiled)
    private static final int DOOR_TILE_X        = 39;
    private static final int DOOR_TILE_Y_TOP    = 14;
    private static final int DOOR_TILE_Y_BOTTOM = 18;

    private static final float FADE_SPEED = 2.4f;

    private enum TransitionPhase {
        NONE,
        FADE_OUT,
        FADE_IN
    }

    // Higher Y objects are "behind", so they are drawn first
    private static final Comparator<DepthRenderable> DEPTH_ORDER =
        (a, b) -> Float.compare(b.getDepthY(), a.getDepthY());

    private final Main main;
    private final boolean loadFromSave;
    private final Player player;
    private final InputHandler inputHandler;
    private final Array<DepthRenderable> renderables = new Array<>();

    // Solid boxes: the player collides ONLY with these
    private final List<Rectangle> collisionObstacles = new ArrayList<>();
    private final List<Interactable> interactables = new ArrayList<>();
    private final Set<String> collectedKeys = new HashSet<>();
    private Integer emanationCurrentHp = null;
    private boolean debugBoxes = false;

    private String currentMapPath = DEFAULT_MAP_PATH;
    private Rectangle airlockExitZone = null;
    private WorldProp airlockDoorProp = null;

    // Incontri e transizione verso BattleScreen
    private EncounterSystem encounterSystem;
    private TransitionOverlay battleTransitionOverlay;
    private boolean battleTransitionStarted = false;

    // Transizione a schermo nero
    private TransitionPhase transitionPhase = TransitionPhase.NONE;
    private float transitionAlpha = 0f;
    private String pendingMapPath = null;
    private int pendingSpawnTileX = SPAWN_TILE_X;
    private int pendingSpawnTileY = SPAWN_TILE_Y;
    private boolean pendingAutoSave = false;
    private Runnable pendingFadeOutAction = null;

    private String feedbackMessage = null;
    private float feedbackTimer = 0f;

    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont promptFont;
    private final GlyphLayout promptLayout = new GlyphLayout();

    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer mapRenderer;

    private Texture transparentTexture;
    private Texture closedDoorTexture;
    private Texture openDoorTexture;
    private Texture keycardTexture;
    private Texture blackOverlay;

    private PauseMenu pauseMenu;
    private boolean paused = false;
    private Texture dimOverlay;

    public GameScreen(Main main, boolean loadFromSave) {
        this.main = main;
        this.loadFromSave = loadFromSave;

        float startX = LAB_SPAWN_X;
        float startY = LAB_SPAWN_Y;
        if (loadFromSave) {
            currentMapPath = main.getSaveData().getString("mapPath", DEFAULT_MAP_PATH);
            startX = main.getSaveData().getFloat("playerX", LAB_SPAWN_X);
            startY = main.getSaveData().getFloat("playerY", LAB_SPAWN_Y);
            String savedKeys = main.getSaveData().getString("collectedKeys", "");
            if (!savedKeys.isEmpty()) {
                for (String k : savedKeys.split(",")) {
                    if (!k.isBlank()) collectedKeys.add(k.trim());
                }
            }
            int savedHp = main.getSaveData().getInteger("emanationHp", -1);
            if (savedHp > 0) {
                emanationCurrentHp = savedHp;
            }
        }

        this.player = new Player(startX, startY, collisionObstacles);
        this.inputHandler = new InputHandler(player, this::tryInteract);
    }

    @Override
    public void show() {
        if (batch == null) batch = new SpriteBatch();
        if (shapeRenderer == null) shapeRenderer = new ShapeRenderer();
        if (promptFont == null) {
            promptFont = new BitmapFont();
            promptFont.getData().setScale(0.9f);
        }

        if (transparentTexture == null) transparentTexture = solidTexture(new Color(0f, 0f, 0f, 0f));
        if (closedDoorTexture == null)  closedDoorTexture  = solidTexture(new Color(0.85f, 0.50f, 0.15f, 0.75f));
        if (openDoorTexture == null)    openDoorTexture    = solidTexture(new Color(0.20f, 0.75f, 0.55f, 0.25f));
        if (dimOverlay == null)         dimOverlay         = solidTexture(new Color(0f, 0f, 0f, 0.55f));
        if (blackOverlay == null)       blackOverlay       = solidTexture(new Color(0f, 0f, 0f, 1f));
        if (keycardTexture == null)     keycardTexture     = new Texture(Gdx.files.internal(KEYCARD_TEXTURE));

        if (camera == null) {
            camera = new OrthographicCamera();
            camera.zoom = RPG_ZOOM;
            viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        }

        if (battleTransitionOverlay == null) {
            battleTransitionOverlay = new TransitionOverlay(0.9f);
        }
        battleTransitionStarted = false;

        if (encounterSystem == null) {
            encounterSystem = new EncounterSystem(DEFAULT_ENCOUNTER_CHANCE, this::onEncounterTriggered);
        }

        if (tiledMap == null) {
            int defaultTileX = OUTSIDE_MAP_PATH.equals(currentMapPath) ? OUTSIDE_SPAWN_TILE_X : SPAWN_TILE_X;
            int defaultTileY = OUTSIDE_MAP_PATH.equals(currentMapPath) ? OUTSIDE_SPAWN_TILE_Y : SPAWN_TILE_Y;
            setupMap(currentMapPath, !loadFromSave, defaultTileX, defaultTileY);
        } else {
            encounterSystem.loadZonesFromMap(tiledMap, ENCOUNTERS_LAYER_NAME);
            encounterSystem.resetLastTile();
        }

        if (pauseMenu == null) {
            pauseMenu = new PauseMenu(WORLD_WIDTH, WORLD_HEIGHT);
        }

        paused = false;
        Gdx.input.setInputProcessor(null);
    }

    private void onEncounterTriggered(EncounterZone zone) {
        if (battleTransitionStarted || transitionPhase != TransitionPhase.NONE || paused) {
            return;
        }
        battleTransitionStarted = true;
        String biome = (zone != null && zone.getBiome() != null) ? zone.getBiome() : "kepler_red_grass";
        battleTransitionOverlay.start(() -> {
            battleTransitionStarted = false;
            BattleScreen battleScreen = new BattleScreen(
                main,
                GameScreen.this,
                biome,
                emanationCurrentHp,
                newHp -> emanationCurrentHp = newHp,
                this::handleBattleFinished
            );
            main.pushScreen(battleScreen);
        });
    }

    private void handleBattleFinished(boolean playerWon) {
        if (playerWon) {
            return;
        }

        // Avvia una transizione sfumata verso il nero prima di ripristinare HP e riportare al laboratorio
        startFadeAction(() -> {
            emanationCurrentHp = null;
            setupMap(DEFAULT_MAP_PATH, true, SPAWN_TILE_X, SPAWN_TILE_Y);
            if (encounterSystem != null) {
                encounterSystem.resetLastTile();
            }
            showFeedback("L'Emanazione ha esaurito l'energia: ritorno al laboratorio.");
        });
    }

    private void setupMap(String mapPath, boolean placeAtTileSpawn, int tileX, int tileY) {
        disposeCurrentMap();
        this.currentMapPath = mapPath;

        renderables.clear();
        collisionObstacles.clear();
        interactables.clear();
        airlockExitZone = null;
        airlockDoorProp = null;

        renderables.add(player);

        loadTiledMap(mapPath);

        if (placeAtTileSpawn) {
            int resolvedTileX = getMapPropertyInt("spawnTileX", tileX);
            int resolvedTileY = getMapPropertyInt("spawnTileY", tileY);
            float spawnX = getSpawnXFromTile(resolvedTileX);
            float spawnY = getSpawnYFromTile(resolvedTileY);
            player.getPosition().set(spawnX, spawnY);
            player.getBounds().setPosition(spawnX, spawnY);
        }

        camera.position.set(player.getCenterX(), player.getCenterY(), 0f);
        camera.update();

        buildInteractablesForMap(mapPath);

        if (encounterSystem != null) {
            encounterSystem.loadZonesFromMap(tiledMap, ENCOUNTERS_LAYER_NAME);
            encounterSystem.resetLastTile();
        }
    }

    private void disposeCurrentMap() {
        if (mapRenderer != null) {
            mapRenderer.dispose();
            mapRenderer = null;
        }
        if (tiledMap != null) {
            tiledMap.dispose();
            tiledMap = null;
        }
    }

    private int getMapPropertyInt(String key, int fallback) {
        if (tiledMap == null) return fallback;
        Object val = tiledMap.getProperties().get(key);
        if (val instanceof Integer) return (Integer) val;
        if (val instanceof Float) return Math.round((Float) val);
        if (val instanceof String) {
            try {
                return Integer.parseInt(((String) val).trim());
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    private void loadTiledMap(String mapPath) {
        if (!Gdx.files.internal(mapPath).exists()) {
            Gdx.app.error("GameScreen", "Mappa TMX non trovata in assets/" + mapPath);
            return;
        }

        tiledMap = new TmxMapLoader().load(mapPath);
        mapRenderer = new OrthogonalTiledMapRenderer(tiledMap);

        loadObjectLayerCollisions();
        loadTileCollisions();
    }

    private float getSpawnXFromTile(int tileX) {
        if (tiledMap == null) return LAB_SPAWN_X;
        int tileWidth = tiledMap.getProperties().get("tilewidth", 32, Integer.class);
        return tileX * tileWidth;
    }

    private float getSpawnYFromTile(int tileY) {
        if (tiledMap == null) return LAB_SPAWN_Y;
        int tileHeight = tiledMap.getProperties().get("tileheight", 32, Integer.class);
        int mapHeightTiles = tiledMap.getProperties().get("height", 0, Integer.class);
        return (mapHeightTiles - 1 - tileY) * tileHeight;
    }

    private int getCurrentPlayerTileX() {
        int tileWidth = (tiledMap != null) ? tiledMap.getProperties().get("tilewidth", 32, Integer.class) : 32;
        return Math.max(0, (int) Math.floor(player.getCenterX() / tileWidth));
    }

    private int getCurrentPlayerTileY() {
        int tileHeight = (tiledMap != null) ? tiledMap.getProperties().get("tileheight", 32, Integer.class) : 32;
        int mapHeightTiles = (tiledMap != null) ? tiledMap.getProperties().get("height", 0, Integer.class) : 0;
        int worldTileYFromBottom = Math.max(0, (int) Math.floor(player.getCenterY() / tileHeight));
        return (mapHeightTiles > 0) ? (mapHeightTiles - 1 - worldTileYFromBottom) : worldTileYFromBottom;
    }

    private void checkGrassEncounter() {
        if (encounterSystem == null || tiledMap == null) return;
        if (battleTransitionStarted || transitionPhase != TransitionPhase.NONE || paused) return;

        int tileX = getCurrentPlayerTileX();
        int tileY = getCurrentPlayerTileY();
        encounterSystem.updateOnPlayerMove(player.getBounds(), tileX, tileY);
    }

    private void loadObjectLayerCollisions() {
        if (tiledMap == null) return;

        MapLayer collisionLayer = tiledMap.getLayers().get("collisions");
        if (collisionLayer == null) {
            collisionLayer = tiledMap.getLayers().get("Collisions");
        }
        if (collisionLayer == null) {
            Gdx.app.log("GameScreen", "Nessun Object Layer 'collisions' trovato nel TMX.");
            return;
        }

        for (MapObject obj : collisionLayer.getObjects()) {
            if (obj instanceof RectangleMapObject) {
                Rectangle rect = ((RectangleMapObject) obj).getRectangle();
                collisionObstacles.add(new Rectangle(rect.x, rect.y, rect.width, rect.height));
            }
        }
    }

    private void loadTileCollisions() {
        if (tiledMap == null) return;

        float tileWidth  = tiledMap.getProperties().get("tilewidth", 32, Integer.class);
        float tileHeight = tiledMap.getProperties().get("tileheight", 32, Integer.class);

        for (MapLayer layer : tiledMap.getLayers()) {
            if (!(layer instanceof TiledMapTileLayer)) {
                continue;
            }
            TiledMapTileLayer tileLayer = (TiledMapTileLayer) layer;
            for (int x = 0; x < tileLayer.getWidth(); x++) {
                for (int y = 0; y < tileLayer.getHeight(); y++) {
                    TiledMapTileLayer.Cell cell = tileLayer.getCell(x, y);
                    if (cell == null || cell.getTile() == null) {
                        continue;
                    }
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

    private void buildInteractablesForMap(String mapPath) {
        int tileWidth  = (tiledMap != null) ? tiledMap.getProperties().get("tilewidth", 32, Integer.class) : 32;
        int tileHeight = (tiledMap != null) ? tiledMap.getProperties().get("tileheight", 32, Integer.class) : 32;
        int mapHeightTiles = (tiledMap != null) ? tiledMap.getProperties().get("height", 0, Integer.class) : 0;

        if (!OUTSIDE_MAP_PATH.equals(mapPath)) {
            buildLabAirlockDoor(tileWidth, tileHeight, mapHeightTiles);
        }

        boolean keySpawnedFromTiled = loadKeycardsFromTiledLayer(tileWidth, tileHeight);
        if (!OUTSIDE_MAP_PATH.equals(mapPath) && !keySpawnedFromTiled && !collectedKeys.contains(DEFAULT_KEY_ID)) {
            float fallbackX = getSpawnXFromTile(SPAWN_TILE_X) + tileWidth * 3f;
            float fallbackY = getSpawnYFromTile(SPAWN_TILE_Y);
            spawnKeycard(fallbackX, fallbackY, tileWidth, tileHeight, DEFAULT_KEY_ID, "[E] Raccogli chiave magnetica");
        }

        if (!OUTSIDE_MAP_PATH.equals(mapPath)) {
            WorldProp mainTerminal = new WorldProp.Builder(590f, 1110f, 150f, 65f, transparentTexture)
                .solid(collisionObstacles)
                .interactionMargin(24f)
                .prompt(() -> "[E] Controlla terminale")
                .onInteract((Runnable) () -> {
                    Gdx.app.log("Lab", "Terminale principale attivato.");
                    showFeedback("Terminale principale attivato.");
                })
                .build();
            registerProp(mainTerminal, true);
        }
    }

    private void buildLabAirlockDoor(int tileWidth, int tileHeight, int mapHeightTiles) {
        int minTileY = Math.min(DOOR_TILE_Y_TOP, DOOR_TILE_Y_BOTTOM);
        int maxTileY = Math.max(DOOR_TILE_Y_TOP, DOOR_TILE_Y_BOTTOM);
        int spanTilesY = maxTileY - minTileY + 1;

        float doorX = DOOR_TILE_X * tileWidth;
        float doorW = tileWidth;
        float doorY = (tiledMap != null)
            ? (mapHeightTiles - 1 - maxTileY) * tileHeight
            : 665f;
        float doorH = (tiledMap != null)
            ? spanTilesY * tileHeight
            : 150f;

        airlockExitZone = new Rectangle(
            doorX - tileWidth * 0.4f,
            doorY,
            doorW + tileWidth * 1.4f,
            doorH
        );

        final String requiredKeyId = DEFAULT_KEY_ID;
        final WorldProp[] doorRef = new WorldProp[1];
        WorldProp airlockDoor = new WorldProp.Builder(doorX, doorY, doorW, doorH, closedDoorTexture)
            .solid(collisionObstacles)
            .secondaryTexture(openDoorTexture)
            .interactionMargin(28f)
            .prompt(() -> {
                boolean isOpen = doorRef[0] != null && doorRef[0].isToggled();
                if (isOpen) {
                    return "[E] Chiudi portellone (attraversa per uscire)";
                }
                if (collectedKeys.contains(requiredKeyId)) {
                    return "[E] Apri portellone";
                }
                return "Portellone bloccato (serve chiave magnetica)";
            })
            .onInteract((Runnable) () -> {
                if (doorRef[0] == null) return;
                boolean isOpenNow = doorRef[0].isToggled();
                if (!collectedKeys.contains(requiredKeyId)) {
                    if (isOpenNow) {
                        doorRef[0].interact(player);
                    }
                    doorRef[0].setSolid(true);
                    showFeedback("Serve la chiave magnetica per sbloccare il portellone.");
                    return;
                }
                doorRef[0].setSolid(!isOpenNow);
                showFeedback(isOpenNow ? "Portellone aperto: attraversa per uscire." : "Portellone chiuso.");
            })
            .build();
        doorRef[0] = airlockDoor;
        airlockDoorProp = airlockDoor;
        registerProp(airlockDoor, true);
    }

    private boolean loadKeycardsFromTiledLayer(float tileWidth, float tileHeight) {
        if (tiledMap == null) return false;

        MapLayer layer = tiledMap.getLayers().get("interactables");
        if (layer == null) {
            layer = tiledMap.getLayers().get("Interactables");
        }
        if (layer == null) return false;

        boolean foundAny = false;
        for (MapObject obj : layer.getObjects()) {
            String type = obj.getProperties().get("type", "", String.class);
            String objClass = obj.getProperties().get("class", "", String.class);
            String name = obj.getName() != null ? obj.getName() : "";

            boolean isKeycard = "keycard".equalsIgnoreCase(type)
                || "keycard".equalsIgnoreCase(objClass)
                || name.toLowerCase().contains("key");

            if (!isKeycard) continue;
            foundAny = true;

            String keyId = obj.getProperties().get("keyId", DEFAULT_KEY_ID, String.class);
            if (keyId == null || keyId.isBlank()) keyId = DEFAULT_KEY_ID;
            if (collectedKeys.contains(keyId)) continue;

            String promptText = obj.getProperties().get("prompt", "[E] Raccogli chiave magnetica", String.class);

            float x = 0f;
            float y = 0f;
            float w = tileWidth;
            float h = tileHeight;

            if (obj instanceof RectangleMapObject) {
                Rectangle r = ((RectangleMapObject) obj).getRectangle();
                x = r.x;
                y = r.y;
                w = r.width > 0f ? r.width : tileWidth;
                h = r.height > 0f ? r.height : tileHeight;
            } else {
                Float px = obj.getProperties().get("x", Float.class);
                Float py = obj.getProperties().get("y", Float.class);
                if (px != null) x = px;
                if (py != null) y = py;
            }

            spawnKeycard(x, y, w, h, keyId, promptText);
        }

        return foundAny;
    }

    private void spawnKeycard(float x, float y, float w, float h, String keyId, String promptText) {
        final WorldProp[] keyRef = new WorldProp[1];
        WorldProp keyProp = new WorldProp.Builder(x, y, w, h, keycardTexture)
            .interactionMargin(20f)
            .prompt(() -> promptText)
            .onInteract((Runnable) () -> {
                collectedKeys.add(keyId);
                if (keyRef[0] != null) {
                    renderables.removeValue(keyRef[0], true);
                    interactables.remove(keyRef[0]);
                }
                showFeedback("Chiave magnetica raccolta!");
            })
            .build();
        keyRef[0] = keyProp;
        registerProp(keyProp, true);
    }

    private void startMapTransition(String targetMapPath, int targetTileX, int targetTileY, boolean autoSave) {
        if (transitionPhase != TransitionPhase.NONE || battleTransitionStarted) return;
        this.pendingMapPath = targetMapPath;
        this.pendingSpawnTileX = targetTileX;
        this.pendingSpawnTileY = targetTileY;
        this.pendingAutoSave = autoSave;
        this.pendingFadeOutAction = null;
        this.transitionPhase = TransitionPhase.FADE_OUT;
        this.transitionAlpha = Math.max(0f, transitionAlpha);
    }

    private void startFadeAction(Runnable actionAtBlackScreen) {
        if (battleTransitionStarted) return;
        this.pendingMapPath = null;
        this.pendingAutoSave = false;
        this.pendingFadeOutAction = actionAtBlackScreen;
        this.transitionPhase = TransitionPhase.FADE_OUT;
        this.transitionAlpha = Math.max(transitionAlpha, 0.35f);
    }

    private void updateTransition(float delta) {
        if (transitionPhase == TransitionPhase.NONE) return;

        if (transitionPhase == TransitionPhase.FADE_OUT) {
            transitionAlpha = Math.min(1f, transitionAlpha + FADE_SPEED * delta);
            if (transitionAlpha >= 1f) {
                if (pendingFadeOutAction != null) {
                    Runnable action = pendingFadeOutAction;
                    pendingFadeOutAction = null;
                    action.run();
                } else {
                    String nextMap = (pendingMapPath != null) ? pendingMapPath : OUTSIDE_MAP_PATH;
                    setupMap(nextMap, true, pendingSpawnTileX, pendingSpawnTileY);
                    if (pendingAutoSave) {
                        autoSaveGame();
                    }
                    pendingMapPath = null;
                    pendingAutoSave = false;
                }
                transitionPhase = TransitionPhase.FADE_IN;
            }
        } else if (transitionPhase == TransitionPhase.FADE_IN) {
            transitionAlpha = Math.max(0f, transitionAlpha - FADE_SPEED * delta);
            if (transitionAlpha <= 0f) {
                transitionPhase = TransitionPhase.NONE;
            }
        }
    }

    private void checkAirlockExit() {
        if (transitionPhase != TransitionPhase.NONE || battleTransitionStarted) return;
        if (airlockDoorProp == null || airlockExitZone == null) return;
        if (!airlockDoorProp.isToggled()) return;
        if (!collectedKeys.contains(DEFAULT_KEY_ID)) return;

        if (player.getBounds().overlaps(airlockExitZone)) {
            startMapTransition(OUTSIDE_MAP_PATH, OUTSIDE_SPAWN_TILE_X, OUTSIDE_SPAWN_TILE_Y, true);
        }
    }

    private void showFeedback(String msg) {
        this.feedbackMessage = msg;
        this.feedbackTimer = 2.5f;
    }

    private void registerProp(WorldProp prop, boolean interactable) {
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

    private Interactable findActiveInteractable() {
        for (Interactable item : interactables) {
            if (player.getBounds().overlaps(item.getInteractionBounds())) {
                return item;
            }
        }
        return null;
    }

    private void tryInteract() {
        if (transitionPhase != TransitionPhase.NONE || battleTransitionStarted) return;
        Interactable target = findActiveInteractable();
        if (target != null) {
            target.interact(player);
        }
    }

    @Override
    public void resize(int width, int height) {
        if (viewport != null) viewport.update(width, height);
        if (pauseMenu != null) pauseMenu.resize(width, height);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) && transitionPhase == TransitionPhase.NONE && !battleTransitionStarted) {
            if (paused) closePauseMenu();
            else        openPauseMenu();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F3) || Gdx.input.isKeyJustPressed(Input.Keys.H)) {
            debugBoxes = !debugBoxes;
        }

        if (transitionPhase != TransitionPhase.NONE) {
            updateTransition(delta);
        } else if (!paused && !battleTransitionStarted) {
            inputHandler.handleInput(delta);
            // inputHandler.handleInput already calls player.update() with movement state
            // No need to call player.update() again here
            checkAirlockExit();
            checkGrassEncounter();
            if (feedbackTimer > 0f) {
                feedbackTimer -= delta;
                if (feedbackTimer <= 0f) {
                    feedbackMessage = null;
                }
            }
        }

        camera.zoom = RPG_ZOOM;
        camera.position.set(player.getCenterX(), player.getCenterY(), 0f);
        camera.update();

        ScreenUtils.clear(0.1f, 0.14f, 0.12f, 1f);
        viewport.apply();

        if (mapRenderer != null) {
            mapRenderer.setView(camera);
            mapRenderer.render();
        } else {
            renderWorldGrid();
        }

        renderables.sort(DEPTH_ORDER);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        for (DepthRenderable item : renderables) {
            item.render(batch);
        }

        if (!paused && transitionPhase == TransitionPhase.NONE && !battleTransitionStarted) {
            Interactable active = findActiveInteractable();
            String textToShow = (active != null && active.getPromptText() != null)
                ? active.getPromptText()
                : feedbackMessage;

            if (textToShow != null) {
                promptLayout.setText(promptFont, textToShow);
                float px = player.getCenterX() - promptLayout.width / 2f;
                float py = player.getBounds().y + player.getBounds().height + 18f;
                promptFont.draw(batch, promptLayout, px, py);
            }
        }

        if (transitionPhase != TransitionPhase.NONE && transitionAlpha > 0f) {
            float w = viewport.getWorldWidth() * camera.zoom;
            float h = viewport.getWorldHeight() * camera.zoom;
            batch.setColor(1f, 1f, 1f, transitionAlpha);
            batch.draw(blackOverlay, camera.position.x - w / 2f, camera.position.y - h / 2f, w, h);
            batch.setColor(Color.WHITE);
        }

        if (paused) {
            float w = viewport.getWorldWidth() * camera.zoom;
            float h = viewport.getWorldHeight() * camera.zoom;
            batch.draw(dimOverlay, camera.position.x - w / 2f, camera.position.y - h / 2f, w, h);
        }
        batch.end();

        if (battleTransitionOverlay != null && battleTransitionOverlay.isActive()) {
            battleTransitionOverlay.updateAndRender(delta, viewport.getWorldWidth(), viewport.getWorldHeight());
        }

        if (debugBoxes) {
            renderDebugBoxes();
        }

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

    /** F3 / H: draws the solid boxes (yellow), interaction zones (cyan) and player hitbox (white). */
    private void renderDebugBoxes() {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

        shapeRenderer.setColor(Color.YELLOW);
        for (Rectangle r : collisionObstacles) {
            shapeRenderer.rect(r.x, r.y, r.width, r.height);
        }

        shapeRenderer.setColor(Color.CYAN);
        for (Interactable item : interactables) {
            Rectangle zone = item.getInteractionBounds();
            shapeRenderer.rect(zone.x, zone.y, zone.width, zone.height);
        }

        if (airlockExitZone != null) {
            shapeRenderer.setColor(Color.MAGENTA);
            shapeRenderer.rect(airlockExitZone.x, airlockExitZone.y, airlockExitZone.width, airlockExitZone.height);
        }

        if (encounterSystem != null) {
            shapeRenderer.setColor(Color.LIME);
            for (EncounterZone ez : encounterSystem.getZones()) {
                Rectangle r = ez.getBounds();
                shapeRenderer.rect(r.x, r.y, r.width, r.height);
            }
        }

        Rectangle pb = player.getBounds();
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(pb.x, pb.y, pb.width, pb.height);

        shapeRenderer.end();
    }

    // --- Pause ---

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

    // --- Actions ---

    private void persistState(String logTag) {
        main.getSaveData().putBoolean("hasSave", true);
        main.getSaveData().putString("mapPath", currentMapPath);
        main.getSaveData().putFloat("playerX", player.getPosition().x);
        main.getSaveData().putFloat("playerY", player.getPosition().y);
        main.getSaveData().putString("collectedKeys", String.join(",", collectedKeys));
        if (emanationCurrentHp != null) {
            main.getSaveData().putInteger("emanationHp", emanationCurrentHp);
        }
        main.getSaveData().flush();
        Gdx.app.log("Game", logTag);
    }

    public void autoSaveGame() {
        persistState("Auto-saved on map transition: " + currentMapPath);
        showFeedback("Salvataggio automatico completato.");
    }

    public void saveCurrentGame() {
        persistState("Game saved.");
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
        if (promptFont != null) promptFont.dispose();
        if (player != null) player.dispose();
        disposeCurrentMap();
        if (battleTransitionOverlay != null) battleTransitionOverlay.dispose();
        if (transparentTexture != null) transparentTexture.dispose();
        if (closedDoorTexture != null) closedDoorTexture.dispose();
        if (openDoorTexture != null) openDoorTexture.dispose();
        if (keycardTexture != null) keycardTexture.dispose();
        if (blackOverlay != null) blackOverlay.dispose();
        if (pauseMenu != null) pauseMenu.dispose();
        if (dimOverlay != null) dimOverlay.dispose();
    }
}
