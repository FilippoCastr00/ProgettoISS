package it.unipa.ingsicsoft.battle.battle_ui;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import it.unipa.ingsicsoft.battle.BattleController;
import it.unipa.ingsicsoft.battle.BattleObserver;
import it.unipa.ingsicsoft.battle.battle_command.UseDissolveCommand;
import it.unipa.ingsicsoft.battle.battle_command.UseMoveCommand;
import it.unipa.ingsicsoft.battle.battle_factory.AlienCreatureFactory;
import it.unipa.ingsicsoft.battle.model.Creature;
import it.unipa.ingsicsoft.battle.model.Move;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class BattleScreen extends ScreenAdapter implements BattleObserver {
    private static final String FIRST_ZONE_BG_PATH = "battle_screens/battle_screen_first_zone.jpeg";

    private static final Color PLAYER_COLOR = new Color(0.25f, 0.75f, 1f, 1f);
    private static final Color ENEMY_COLOR  = new Color(0.95f, 0.28f, 0.34f, 1f);
    private static final Color HIT_FLASH_COLOR = new Color(1f, 0.95f, 0.65f, 0.85f);

    private static final Color HP_HIGH_COLOR = new Color(0.22f, 0.82f, 0.42f, 1f);
    private static final Color HP_MID_COLOR  = new Color(0.95f, 0.76f, 0.18f, 1f);
    private static final Color HP_LOW_COLOR  = new Color(0.92f, 0.24f, 0.24f, 1f);

    private static final float HP_BAR_WIDTH  = 240f;
    private static final float HP_BAR_HEIGHT = 16f;
    private static final float HP_LERP_SPEED = 45f;

    // Probabilita' di fuga riuscita (0.65f = 65%)
    private static final float FLEE_SUCCESS_CHANCE = 0.65f;

    // Durata della schermata finale ("Battaglia terminata" o fuga riuscita)
    private static final float END_SCREEN_DELAY = 1.2f;

    // Coordinate normalizzate del centro/base sul piano delle due piattaforme
    private static final float PLAYER_PLATFORM_X = 0.275f;
    private static final float PLAYER_PLATFORM_Y = 0.275f;
    private static final float PLAYER_SPRITE_W   = 88f;
    private static final float PLAYER_SPRITE_H   = 96f;

    private static final float ENEMY_PLATFORM_X  = 0.72f;
    private static final float ENEMY_PLATFORM_Y  = 0.50f;
    private static final float ENEMY_SPRITE_W    = 88f;
    private static final float ENEMY_SPRITE_H    = 96f;

    private static final float HIT_EFFECT_DURATION = 0.32f;
    private static final float LUNGE_DURATION      = 0.22f;

    private enum CommandMenuMode {
        MAIN,
        MOVES,
        INVENTORY
    }

    private static final class DamagePopup {
        final String text;
        float x;
        float y;
        float timer;
        final float duration;
        final Color color;

        DamagePopup(String text, float x, float y, float duration, Color color) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.duration = duration;
            this.timer = duration;
            this.color = color;
        }
    }

    private final Game game;
    private final Screen previousScreen;
    private final String biome;
    private final IntConsumer onPlayerHpUpdated;
    private final Consumer<Boolean> onBattleFinishedCallback;
    private final BattleController controller;

    private Stage stage;
    private SpriteBatch batch;
    private BitmapFont font;
    private BitmapFont popupFont;
    private final GlyphLayout popupLayout = new GlyphLayout();
    private Texture whitePixelTexture;
    private TextureRegion whitePixelRegion;
    private Texture arenaBackgroundTexture;

    private Table rootTable;
    private Table playerHudBox;
    private Cell playerHudCell;
    private Label playerNameLabel;
    private Label enemyNameLabel;
    private Label playerHpTextLabel;
    private Label enemyHpTextLabel;
    private Image playerHpFillImage;
    private Image enemyHpFillImage;

    private float displayedPlayerHp;
    private float displayedEnemyHp;
    private int lastKnownPlayerHp;
    private int lastKnownEnemyHp;

    // Stato feedback visivi attacchi / colpi
    private float playerHitTimer = 0f;
    private float enemyHitTimer = 0f;
    private float playerLungeTimer = 0f;
    private float enemyLungeTimer = 0f;
    private final List<DamagePopup> popups = new ArrayList<>();

    // UI in stile Pokemon: riquadro lungo in basso (messaggio + pulsante Dissolvenza) e opzioni a destra
    private Table bottomBar;
    private Table commandPanel;
    private Table mainMenuTable;
    private Table movesMenuTable;
    private Table inventoryMenuTable;
    private Label messageLabel;
    private TextButton longBarDissolveButton;

    private CommandMenuMode menuMode = CommandMenuMode.MAIN;
    private final List<TextButton> moveButtons = new ArrayList<>();
    private final List<TextButton> mainMenuButtons = new ArrayList<>();
    private final List<TextButton> inventoryButtons = new ArrayList<>();
    private TextButton dissolveButton;
    private TextButton potionButton;
    private int potionCount = 2;
    private static final int POTION_HEAL_AMOUNT = 25;

    private boolean dissolveAvailable = false;
    private boolean battleEnded = false;
    private float endTimer = 0f;
    private boolean screenSwitched = false;
    private boolean disposed = false;

    public BattleScreen(Game game, Screen previousScreen, String biome) {
        this(game, previousScreen, biome, null, null, null);
    }

    public BattleScreen(
        Game game,
        Screen previousScreen,
        String biome,
        Integer initialPlayerHp,
        IntConsumer onPlayerHpUpdated
    ) {
        this(game, previousScreen, biome, initialPlayerHp, onPlayerHpUpdated, null);
    }

    public BattleScreen(
        Game game,
        Screen previousScreen,
        String biome,
        Integer initialPlayerHp,
        IntConsumer onPlayerHpUpdated,
        Consumer<Boolean> onBattleFinishedCallback
    ) {
        this.game = game;
        this.previousScreen = previousScreen;
        this.biome = biome != null ? biome : "kepler_red_grass";
        this.onPlayerHpUpdated = onPlayerHpUpdated;
        this.onBattleFinishedCallback = onBattleFinishedCallback;

        Creature player = AlienCreatureFactory.createProtagonistEmanation();
        if (initialPlayerHp != null && initialPlayerHp > 0) {
            player.setCurrentHp(initialPlayerHp);
        }
        Creature enemy = AlienCreatureFactory.createWildAlien(this.biome);
        Move dissolveMove = AlienCreatureFactory.createDissolveMove();

        this.displayedPlayerHp = player.getCurrentHp();
        this.displayedEnemyHp = enemy.getCurrentHp();
        this.lastKnownPlayerHp = player.getCurrentHp();
        this.lastKnownEnemyHp = enemy.getCurrentHp();

        this.controller = new BattleController(player, enemy, dissolveMove);
        this.controller.addObserver(this);
        notifyExternalPlayerHp();
    }

    @Override
    public void show() {
        if (batch == null) {
            batch = new SpriteBatch();
        }
        if (font == null) {
            font = new BitmapFont();
            font.getData().setScale(1.08f);
        }
        if (popupFont == null) {
            popupFont = new BitmapFont();
            popupFont.getData().setScale(1.5f);
        }
        if (whitePixelTexture == null) {
            Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pm.setColor(Color.WHITE);
            pm.fill();
            whitePixelTexture = new Texture(pm);
            pm.dispose();
            whitePixelRegion = new TextureRegion(whitePixelTexture);
        }
        if (arenaBackgroundTexture == null) {
            arenaBackgroundTexture = loadArenaBackground(biome);
        }
        if (stage == null) {
            // Use FitViewport to maintain aspect ratio when window is resized
            stage = new Stage(new com.badlogic.gdx.utils.viewport.FitViewport(1280f, 720f));
            buildUi();
        }

        Gdx.input.setInputProcessor(stage);
        updatePlayerHudPosition();
        menuMode = CommandMenuMode.MAIN;
        refreshStatusUi(true);
        refreshInventoryLabel();
        updateCommandPanelVisibility();
        updateButtonsState(controller.getState() == BattleController.BattleState.PLAYER_TURN);
    }

    private Texture loadArenaBackground(String biomeName) {
        if ("kepler_red_grass".equalsIgnoreCase(biomeName) && Gdx.files.internal(FIRST_ZONE_BG_PATH).exists()) {
            return new Texture(Gdx.files.internal(FIRST_ZONE_BG_PATH));
        }
        if (Gdx.files.internal(FIRST_ZONE_BG_PATH).exists()) {
            return new Texture(Gdx.files.internal(FIRST_ZONE_BG_PATH));
        }

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(0.10f, 0.06f, 0.09f, 1f);
        pm.fill();
        Texture fallback = new Texture(pm);
        pm.dispose();
        return fallback;
    }

    private Drawable tintedDrawable(Color color) {
        return new TextureRegionDrawable(whitePixelRegion).tint(color);
    }

    private void buildUi() {
        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);
        Label.LabelStyle subLabelStyle = new Label.LabelStyle(font, new Color(0.82f, 0.86f, 0.92f, 1f));

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font = font;
        btnStyle.fontColor = Color.WHITE;
        btnStyle.up = tintedDrawable(new Color(0.18f, 0.20f, 0.28f, 0.96f));
        btnStyle.over = tintedDrawable(new Color(0.30f, 0.36f, 0.50f, 0.96f));
        btnStyle.disabled = tintedDrawable(new Color(0.12f, 0.12f, 0.15f, 0.55f));

        TextButton.TextButtonStyle dissolveStyle = new TextButton.TextButtonStyle();
        dissolveStyle.font = font;
        dissolveStyle.fontColor = Color.GOLD;
        dissolveStyle.up = tintedDrawable(new Color(0.45f, 0.12f, 0.55f, 0.96f));
        dissolveStyle.over = tintedDrawable(new Color(0.65f, 0.20f, 0.75f, 0.96f));
        dissolveStyle.disabled = tintedDrawable(new Color(0.20f, 0.15f, 0.25f, 0.50f));

        TextButton.TextButtonStyle fleeStyle = new TextButton.TextButtonStyle();
        fleeStyle.font = font;
        fleeStyle.fontColor = new Color(1f, 0.86f, 0.55f, 1f);
        fleeStyle.up = tintedDrawable(new Color(0.32f, 0.22f, 0.14f, 0.96f));
        fleeStyle.over = tintedDrawable(new Color(0.48f, 0.33f, 0.20f, 0.96f));
        fleeStyle.disabled = tintedDrawable(new Color(0.14f, 0.12f, 0.10f, 0.55f));

        TextButton.TextButtonStyle backStyle = new TextButton.TextButtonStyle();
        backStyle.font = font;
        backStyle.fontColor = new Color(0.85f, 0.88f, 0.94f, 1f);
        backStyle.up = tintedDrawable(new Color(0.14f, 0.15f, 0.20f, 0.96f));
        backStyle.over = tintedDrawable(new Color(0.24f, 0.26f, 0.34f, 0.96f));
        backStyle.disabled = tintedDrawable(new Color(0.10f, 0.10f, 0.12f, 0.50f));

        rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.pad(16f);

        // Nemico in alto a destra
        Table topRow = new Table();
        enemyNameLabel = new Label("", labelStyle);
        enemyHpTextLabel = new Label("", subLabelStyle);
        enemyHpFillImage = new Image(whitePixelRegion);
        Table enemyHudBox = createStatusHudBox(enemyNameLabel, enemyHpFillImage, enemyHpTextLabel);

        topRow.add().expandX();
        topRow.add(enemyHudBox).right().top();
        rootTable.add(topRow).growX().row();

        // Emanazione posizionata appena sopra il rettangolo blu
        playerNameLabel = new Label("", labelStyle);
        playerHpTextLabel = new Label("", subLabelStyle);
        playerHpFillImage = new Image(whitePixelRegion);
        playerHudBox = createStatusHudBox(playerNameLabel, playerHpFillImage, playerHpTextLabel);

        Table playerHudRow = new Table();
        playerHudCell = playerHudRow.add(playerHudBox).left().padLeft(24f);
        playerHudRow.add().expandX();
        rootTable.add(playerHudRow).growX().row();

        rootTable.add().expand().row();

        // Riga inferiore: riquadro lungo a sinistra (messaggio + pulsante Dissolvenza), riquadro opzioni piu' grande a destra
        bottomBar = new Table();

        Table messageBox = new Table();
        messageBox.setBackground(tintedDrawable(new Color(0.08f, 0.09f, 0.14f, 0.92f)));
        messageBox.pad(12f, 18f, 12f, 18f);

        messageLabel = new Label("Cosa deve fare l'Emanazione?", labelStyle);
        messageLabel.setWrap(true);
        messageBox.add(messageLabel).growX().left().center();

        longBarDissolveButton = new TextButton("Dissolvenza", dissolveStyle);
        longBarDissolveButton.setVisible(false);
        longBarDissolveButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                triggerDissolveCommand();
            }
        });
        messageBox.add(longBarDissolveButton).width(180f).height(46f).center().padLeft(18f).padRight(8f);

        commandPanel = new Table();
        commandPanel.setBackground(tintedDrawable(new Color(0.09f, 0.10f, 0.16f, 0.95f)));
        commandPanel.pad(10f);

        // 1) Menu principale: Mosse, Inventario, Fuggi
        mainMenuTable = new Table();
        TextButton openMovesBtn = new TextButton("Mosse", btnStyle);
        openMovesBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (battleEnded || controller.getState() != BattleController.BattleState.PLAYER_TURN) return;
                menuMode = CommandMenuMode.MOVES;
                updateCommandPanelVisibility();
            }
        });
        mainMenuButtons.add(openMovesBtn);
        mainMenuTable.add(openMovesBtn).width(210f).height(42f).pad(3f).row();

        TextButton openInventoryBtn = new TextButton("Inventario", btnStyle);
        openInventoryBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (battleEnded || controller.getState() != BattleController.BattleState.PLAYER_TURN) return;
                menuMode = CommandMenuMode.INVENTORY;
                updateCommandPanelVisibility();
            }
        });
        mainMenuButtons.add(openInventoryBtn);
        mainMenuTable.add(openInventoryBtn).width(210f).height(42f).pad(3f).row();

        TextButton fleeBtn = new TextButton("Fuggi", fleeStyle);
        fleeBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (battleEnded || controller.getState() != BattleController.BattleState.PLAYER_TURN) return;
                handleFleeAttempt();
            }
        });
        mainMenuButtons.add(fleeBtn);
        mainMenuTable.add(fleeBtn).width(210f).height(42f).pad(3f).row();

        // 2) Sottomenu Mosse
        movesMenuTable = new Table();
        for (final Move move : controller.getPlayerCreature().getMoves()) {
            TextButton btn = new TextButton(move.getName(), btnStyle);
            btn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (battleEnded) return;
                    menuMode = CommandMenuMode.MAIN;
                    updateCommandPanelVisibility();
                    controller.submitCommand(new UseMoveCommand(move));
                }
            });
            moveButtons.add(btn);
            movesMenuTable.add(btn).width(210f).height(34f).pad(2f).row();
        }

        dissolveButton = new TextButton(controller.getDissolveMove().getName(), dissolveStyle);
        dissolveButton.setVisible(false);
        dissolveButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                triggerDissolveCommand();
            }
        });
        movesMenuTable.add(dissolveButton).width(210f).height(34f).pad(2f).row();

        TextButton movesBackBtn = new TextButton("Indietro", backStyle);
        movesBackBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                menuMode = CommandMenuMode.MAIN;
                updateCommandPanelVisibility();
            }
        });
        moveButtons.add(movesBackBtn);
        movesMenuTable.add(movesBackBtn).width(210f).height(32f).pad(2f).row();

        // 3) Sottomenu Inventario
        inventoryMenuTable = new Table();
        potionButton = new TextButton("", btnStyle);
        refreshInventoryLabel();
        potionButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (battleEnded || controller.getState() != BattleController.BattleState.PLAYER_TURN) return;
                usePotion();
            }
        });
        inventoryButtons.add(potionButton);
        inventoryMenuTable.add(potionButton).width(210f).height(40f).pad(3f).row();

        TextButton invBackBtn = new TextButton("Indietro", backStyle);
        invBackBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                menuMode = CommandMenuMode.MAIN;
                updateCommandPanelVisibility();
            }
        });
        inventoryButtons.add(invBackBtn);
        inventoryMenuTable.add(invBackBtn).width(210f).height(36f).pad(3f).row();

        Stack menuStack = new Stack();
        menuStack.add(mainMenuTable);
        menuStack.add(movesMenuTable);
        menuStack.add(inventoryMenuTable);
        commandPanel.add(menuStack).grow();

        bottomBar.add(messageBox).growX().height(155f).padRight(12f);
        bottomBar.add(commandPanel).width(240f).height(155f).right();

        rootTable.add(bottomBar).growX().height(155f);
        stage.addActor(rootTable);
        updatePlayerHudPosition();
    }

    private void updatePlayerHudPosition() {
        if (playerHudBox == null || playerHudCell == null || stage == null) return;
        float h = stage.getViewport().getWorldHeight();
        // Posiziona il riquadro HP dell'Emanazione appena sopra il rettangolo blu (y ~= h * 0.275f + spriteH)
        float desiredBottomY = h * PLAYER_PLATFORM_Y + PLAYER_SPRITE_H + 14f;
        playerHudBox.pack();
        float hudHeight = playerHudBox.getHeight();
        float topRowApproxHeight = 92f;
        float rootPad = 16f;
        float padTop = Math.max(8f, h - rootPad - topRowApproxHeight - (desiredBottomY + hudHeight));
        playerHudCell.padTop(padTop);
        if (rootTable != null) {
            rootTable.invalidateHierarchy();
        }
    }

    private boolean canDissolveNow() {
        if (battleEnded) return false;
        return dissolveAvailable || controller.getState() == BattleController.BattleState.ENEMY_DEFEATED;
    }

    private void triggerDissolveCommand() {
        if (!canDissolveNow()) return;
        dissolveAvailable = false;
        menuMode = CommandMenuMode.MAIN;
        updateCommandPanelVisibility();
        updateDissolveButtonsState();
        controller.submitCommand(new UseDissolveCommand());
    }

    private void updateDissolveButtonsState() {
        boolean availableNow = canDissolveNow();
        if (dissolveButton != null) {
            dissolveButton.setVisible(availableNow);
            dissolveButton.setDisabled(!availableNow);
        }
        if (longBarDissolveButton != null) {
            longBarDissolveButton.setVisible(availableNow);
            longBarDissolveButton.setDisabled(!availableNow);
        }
    }

    private void refreshInventoryLabel() {
        if (potionButton != null) {
            potionButton.setText("Cura +" + POTION_HEAL_AMOUNT + " (" + potionCount + ")");
            potionButton.setDisabled(potionCount <= 0 || battleEnded);
        }
    }

    private void usePotion() {
        Creature p = controller.getPlayerCreature();
        Gdx.app.log("DEBUG_CURA", "Prima: hp=" + p.getCurrentHp() + ", maxHp=" + p.getMaxHp() + ", pozioni=" + potionCount);

        if (potionCount <= 0 || p.getCurrentHp() >= p.getMaxHp()) {
            if (messageLabel != null) {
                messageLabel.setText(potionCount <= 0
                    ? "Nessuna cura rimasta!"
                    : "Gli HP sono gia' al massimo!");
            }
            return;
        }

        int healed = p.cureHp(POTION_HEAL_AMOUNT);
        Gdx.app.log("DEBUG_CURA", "Curati=" + healed + ", Dopo: hp=" + p.getCurrentHp());

        if (healed <= 0) {
            if (messageLabel != null) {
                messageLabel.setText("Impossibile applicare la cura!");
            }
            return;
        }

        potionCount--;
        lastKnownPlayerHp = p.getCurrentHp();
        notifyExternalPlayerHp();

        refreshInventoryLabel();
        refreshStatusUi(false);

        float viewportWidth = stage.getViewport().getWorldWidth();
        float viewportHeight = stage.getViewport().getWorldHeight();
        popups.add(new DamagePopup(
            "+" + healed,
            viewportWidth * PLAYER_PLATFORM_X,
            viewportHeight * PLAYER_PLATFORM_Y + PLAYER_SPRITE_H + 8f,
            0.85f,
            new Color(0.35f, 1f, 0.55f, 1f)
        ));

        menuMode = CommandMenuMode.MAIN;
        updateCommandPanelVisibility();
        if (messageLabel != null) {
            messageLabel.setText("Hai usato una cura (+" + healed + " HP).");
        }
        passTurnToEnemy();
    }

    private void handleFleeAttempt() {
        menuMode = CommandMenuMode.MAIN;
        updateCommandPanelVisibility();

        if (MathUtils.randomBoolean(FLEE_SUCCESS_CHANCE)) {
            if (messageLabel != null) {
                messageLabel.setText("Sei riuscito a fuggire!");
            }
            battleEnded = true;
            endTimer = 0f;
            if (commandPanel != null) {
                commandPanel.setVisible(false);
            }
            if (longBarDissolveButton != null) {
                longBarDissolveButton.setVisible(false);
                longBarDissolveButton.setDisabled(true);
            }
        } else {
            if (messageLabel != null) {
                messageLabel.setText("Fuga fallita! Tocca all'avversario.");
            }
            passTurnToEnemy();
        }
    }

    private void passTurnToEnemy() {
        updateButtonsState(false);
        controller.startEnemyTurn();
    }

    private void notifyExternalPlayerHp() {
        if (onPlayerHpUpdated != null && controller != null && controller.getPlayerCreature() != null) {
            onPlayerHpUpdated.accept(controller.getPlayerCreature().getCurrentHp());
        }
    }

    private void updateCommandPanelVisibility() {
        if (mainMenuTable != null) {
            mainMenuTable.setVisible(menuMode == CommandMenuMode.MAIN);
        }
        if (movesMenuTable != null) {
            movesMenuTable.setVisible(menuMode == CommandMenuMode.MOVES);
        }
        if (inventoryMenuTable != null) {
            inventoryMenuTable.setVisible(menuMode == CommandMenuMode.INVENTORY);
        }
    }

    private Table createStatusHudBox(Label nameLabel, Image fillImage, Label hpTextLabel) {
        Table box = new Table();
        box.setBackground(tintedDrawable(new Color(0.08f, 0.09f, 0.14f, 0.88f)));
        box.pad(10f, 14f, 10f, 14f);

        box.add(nameLabel).left().padBottom(6f).row();

        Stack barStack = new Stack();
        Image bgImage = new Image(tintedDrawable(new Color(0.18f, 0.19f, 0.24f, 1f)));
        barStack.add(bgImage);

        Table fillContainer = new Table();
        fillContainer.left();
        fillContainer.add(fillImage).width(HP_BAR_WIDTH).height(HP_BAR_HEIGHT);
        barStack.add(fillContainer);

        box.add(barStack).width(HP_BAR_WIDTH).height(HP_BAR_HEIGHT).padBottom(4f).row();
        box.add(hpTextLabel).right();

        return box;
    }

    private void refreshStatusUi(boolean snapImmediate) {
        Creature p = controller.getPlayerCreature();
        Creature e = controller.getEnemyCreature();

        if (snapImmediate) {
            displayedPlayerHp = p.getCurrentHp();
            displayedEnemyHp = e.getCurrentHp();
            lastKnownPlayerHp = p.getCurrentHp();
            lastKnownEnemyHp = e.getCurrentHp();
        }

        playerNameLabel.setText(p.getName() + (p.isDefending() ? "  [DIFESA]" : ""));
        enemyNameLabel.setText(e.getName() + (e.isDefending() ? "  [DIFESA]" : ""));

        updateHpBarVisual(playerHpFillImage, playerHpTextLabel, displayedPlayerHp, p.getCurrentHp(), p.getMaxHp());
        updateHpBarVisual(enemyHpFillImage, enemyHpTextLabel, displayedEnemyHp, e.getCurrentHp(), e.getMaxHp());
    }

    private void triggerAttackVisuals(int playerDamage, int enemyDamage) {
        float viewportWidth = stage.getViewport().getWorldWidth();
        float viewportHeight = stage.getViewport().getWorldHeight();

        if (enemyDamage > 0) {
            playerLungeTimer = LUNGE_DURATION;
            enemyHitTimer = HIT_EFFECT_DURATION;
            popups.add(new DamagePopup(
                "-" + enemyDamage,
                viewportWidth * ENEMY_PLATFORM_X,
                viewportHeight * ENEMY_PLATFORM_Y + ENEMY_SPRITE_H + 8f,
                0.85f,
                new Color(1f, 0.92f, 0.35f, 1f)
            ));
        }

        if (playerDamage > 0) {
            enemyLungeTimer = LUNGE_DURATION;
            playerHitTimer = HIT_EFFECT_DURATION;
            popups.add(new DamagePopup(
                "-" + playerDamage,
                viewportWidth * PLAYER_PLATFORM_X,
                viewportHeight * PLAYER_PLATFORM_Y + PLAYER_SPRITE_H + 8f,
                0.85f,
                new Color(1f, 0.38f, 0.38f, 1f)
            ));
        }
    }

    private void updateVisualEffects(float delta) {
        if (playerHitTimer > 0f) {
            playerHitTimer = Math.max(0f, playerHitTimer - delta);
        }
        if (enemyHitTimer > 0f) {
            enemyHitTimer = Math.max(0f, enemyHitTimer - delta);
        }
        if (playerLungeTimer > 0f) {
            playerLungeTimer = Math.max(0f, playerLungeTimer - delta);
        }
        if (enemyLungeTimer > 0f) {
            enemyLungeTimer = Math.max(0f, enemyLungeTimer - delta);
        }

        Iterator<DamagePopup> it = popups.iterator();
        while (it.hasNext()) {
            DamagePopup p = it.next();
            p.timer -= delta;
            p.y += 42f * delta;
            if (p.timer <= 0f) {
                it.remove();
            }
        }
    }

    private float computeShakeOffsetX(float timer) {
        if (timer <= 0f) return 0f;
        float progress = timer / HIT_EFFECT_DURATION;
        return MathUtils.sin(timer * 65f) * 10f * progress;
    }

    private float computeLungeOffsetX(float timer, int directionSign) {
        if (timer <= 0f) return 0f;
        float t = 1f - (timer / LUNGE_DURATION);
        float arc = MathUtils.sin(t * MathUtils.PI);
        return directionSign * 26f * arc;
    }

    private void updateHpBarVisual(Image fillImage, Label hpTextLabel, float shownHp, int actualHp, int maxHp) {
        float safeMax = Math.max(1f, maxHp);
        float ratio = MathUtils.clamp(shownHp / safeMax, 0f, 1f);

        if (fillImage != null) {
            fillImage.setWidth(HP_BAR_WIDTH * ratio);
            if (ratio > 0.5f) {
                fillImage.setColor(HP_HIGH_COLOR);
            } else if (ratio > 0.25f) {
                fillImage.setColor(HP_MID_COLOR);
            } else {
                fillImage.setColor(HP_LOW_COLOR);
            }
        }

        if (hpTextLabel != null) {
            hpTextLabel.setText("HP: " + actualHp + " / " + maxHp);
        }
    }

    private void animateHpBars(float delta) {
        Creature p = controller.getPlayerCreature();
        Creature e = controller.getEnemyCreature();

        float targetPlayerHp = p.getCurrentHp();
        float targetEnemyHp = e.getCurrentHp();

        float playerSpeed = Math.max(HP_LERP_SPEED, p.getMaxHp() * 1.8f);
        float enemySpeed  = Math.max(HP_LERP_SPEED, e.getMaxHp() * 1.8f);

        boolean changed = false;

        if (!MathUtils.isEqual(displayedPlayerHp, targetPlayerHp, 0.05f)) {
            displayedPlayerHp = moveTowards(displayedPlayerHp, targetPlayerHp, playerSpeed * delta);
            changed = true;
        } else if (displayedPlayerHp != targetPlayerHp) {
            displayedPlayerHp = targetPlayerHp;
            changed = true;
        }

        if (!MathUtils.isEqual(displayedEnemyHp, targetEnemyHp, 0.05f)) {
            displayedEnemyHp = moveTowards(displayedEnemyHp, targetEnemyHp, enemySpeed * delta);
            changed = true;
        } else if (displayedEnemyHp != targetEnemyHp) {
            displayedEnemyHp = targetEnemyHp;
            changed = true;
        }

        if (changed) {
            updateHpBarVisual(playerHpFillImage, playerHpTextLabel, displayedPlayerHp, p.getCurrentHp(), p.getMaxHp());
            updateHpBarVisual(enemyHpFillImage, enemyHpTextLabel, displayedEnemyHp, e.getCurrentHp(), e.getMaxHp());
        }
    }

    private float moveTowards(float current, float target, float maxDelta) {
        if (Math.abs(target - current) <= maxDelta) {
            return target;
        }
        return current + Math.signum(target - current) * maxDelta;
    }

    private void updateButtonsState(boolean playerTurn) {
        boolean canAct = playerTurn && !battleEnded
            && controller.getState() != BattleController.BattleState.ENEMY_DEFEATED
            && controller.getState() != BattleController.BattleState.DISSOLVE_ACTION;

        if (commandPanel != null) {
            commandPanel.setVisible(!battleEnded);
        }
        if (!canAct) {
            menuMode = CommandMenuMode.MAIN;
        }
        updateCommandPanelVisibility();

        for (TextButton btn : mainMenuButtons) {
            btn.setDisabled(!canAct);
        }
        for (TextButton btn : moveButtons) {
            btn.setDisabled(!canAct);
        }
        for (TextButton btn : inventoryButtons) {
            if (btn == potionButton) {
                btn.setDisabled(!canAct || potionCount <= 0);
            } else {
                btn.setDisabled(!canAct);
            }
        }
        updateDissolveButtonsState();
    }

    private void applyBattleEndedUi() {
        battleEnded = true;
        dissolveAvailable = false;
        endTimer = 0f;
        menuMode = CommandMenuMode.MAIN;
        if (commandPanel != null) {
            commandPanel.setVisible(false);
        }
        for (TextButton btn : mainMenuButtons) {
            btn.setVisible(false);
            btn.setDisabled(true);
        }
        for (TextButton btn : moveButtons) {
            btn.setVisible(false);
            btn.setDisabled(true);
        }
        for (TextButton btn : inventoryButtons) {
            btn.setVisible(false);
            btn.setDisabled(true);
        }
        if (dissolveButton != null) {
            dissolveButton.setVisible(false);
            dissolveButton.setDisabled(true);
        }
        if (longBarDissolveButton != null) {
            longBarDissolveButton.setVisible(false);
            longBarDissolveButton.setDisabled(true);
        }
        if (messageLabel != null) {
            messageLabel.setText("Battaglia terminata");
        }
    }

    @Override
    public void render(float delta) {
        if (disposed) return;

        if (battleEnded) {
            animateHpBars(delta);
            updateVisualEffects(delta);
            endTimer += delta;
            if (endTimer >= END_SCREEN_DELAY) {
                switchToPreviousScreenOnce();
                return;
            }
        } else {
            controller.update(delta);
            animateHpBars(delta);
            updateVisualEffects(delta);
        }

        Gdx.gl.glClearColor(0.08f, 0.06f, 0.10f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        float viewportWidth = stage.getViewport().getWorldWidth();
        float viewportHeight = stage.getViewport().getWorldHeight();

        batch.setProjectionMatrix(stage.getCamera().combined);
        batch.begin();
        if (arenaBackgroundTexture != null) {
            batch.setColor(Color.WHITE);
            // Draw background to fill entire viewport
            batch.draw(arenaBackgroundTexture, 0f, 0f, viewportWidth, viewportHeight);
        }

        // Emanazione appoggiata alla piattaforma in basso a sinistra + scatto/shake/flash
        // Convert normalized positions to world coordinates
        float playerShakeX = computeShakeOffsetX(playerHitTimer);
        float playerLungeX = computeLungeOffsetX(playerLungeTimer, +1);
        float playerDrawX = viewportWidth * PLAYER_PLATFORM_X - PLAYER_SPRITE_W * 0.5f + playerShakeX + playerLungeX;
        float playerDrawY = viewportHeight * PLAYER_PLATFORM_Y;
        batch.setColor(PLAYER_COLOR);
        batch.draw(whitePixelRegion, playerDrawX, playerDrawY, PLAYER_SPRITE_W, PLAYER_SPRITE_H);
        if (playerHitTimer > 0f) {
            float flashAlpha = (playerHitTimer / HIT_EFFECT_DURATION) * HIT_FLASH_COLOR.a;
            batch.setColor(HIT_FLASH_COLOR.r, HIT_FLASH_COLOR.g, HIT_FLASH_COLOR.b, flashAlpha);
            batch.draw(whitePixelRegion, playerDrawX, playerDrawY, PLAYER_SPRITE_W, PLAYER_SPRITE_H);
        }

        // Nemico appoggiato alla piattaforma in alto a destra + scatto/shake/flash/dissolvenza
        float enemyShakeX = computeShakeOffsetX(enemyHitTimer);
        float enemyLungeX = computeLungeOffsetX(enemyLungeTimer, -1);
        float enemyDrawX = viewportWidth * ENEMY_PLATFORM_X - ENEMY_SPRITE_W * 0.5f + enemyShakeX + enemyLungeX;
        float enemyDrawY = viewportHeight * ENEMY_PLATFORM_Y;
        float enemyAlpha = controller.getDissolveAlpha();
        batch.setColor(ENEMY_COLOR.r, ENEMY_COLOR.g, ENEMY_COLOR.b, ENEMY_COLOR.a * enemyAlpha);
        batch.draw(whitePixelRegion, enemyDrawX, enemyDrawY, ENEMY_SPRITE_W, ENEMY_SPRITE_H);
        if (enemyHitTimer > 0f && enemyAlpha > 0f) {
            float flashAlpha = (enemyHitTimer / HIT_EFFECT_DURATION) * HIT_FLASH_COLOR.a * enemyAlpha;
            batch.setColor(HIT_FLASH_COLOR.r, HIT_FLASH_COLOR.g, HIT_FLASH_COLOR.b, flashAlpha);
            batch.draw(whitePixelRegion, enemyDrawX, enemyDrawY, ENEMY_SPRITE_W, ENEMY_SPRITE_H);
        }

        // Popup numerici fluttuanti per i danni / cure
        if (popupFont != null && !popups.isEmpty()) {
            for (DamagePopup p : popups) {
                float alpha = MathUtils.clamp(p.timer / p.duration, 0f, 1f);
                popupFont.setColor(p.color.r, p.color.g, p.color.b, alpha);
                popupLayout.setText(popupFont, p.text);
                popupFont.draw(batch, p.text, p.x - popupLayout.width * 0.5f, p.y);
            }
            popupFont.setColor(Color.WHITE);
        }

        batch.setColor(Color.WHITE);
        batch.end();

        stage.act(delta);
        stage.draw();
    }

    private void switchToPreviousScreenOnce() {
        if (screenSwitched) return;
        screenSwitched = true;
        notifyExternalPlayerHp();
        if (onBattleFinishedCallback != null && controller != null) {
            onBattleFinishedCallback.accept(!controller.getPlayerCreature().isDefeated());
        }
        if (Gdx.input.getInputProcessor() == stage) {
            Gdx.input.setInputProcessor(null);
        }
        if (game != null && previousScreen != null) {
            game.setScreen(previousScreen);
        }
    }

    @Override
    public void resize(int width, int height) {
        if (stage != null && !disposed) {
            stage.getViewport().update(width, height, true);
            updatePlayerHudPosition();
        }
    }

    @Override
    public void onStateChanged(BattleController.BattleState newState) {
        if (stage == null || disposed || battleEnded) return;
        updateButtonsState(newState == BattleController.BattleState.PLAYER_TURN);
    }

    @Override
    public void onMessage(String message) {
        if (messageLabel != null && !disposed && !battleEnded) {
            messageLabel.setText(message);
        }
    }

    @Override
    public void onHpChanged(Creature playerCreature, Creature enemyCreature) {
        if (disposed) return;

        int newPlayerHp = playerCreature.getCurrentHp();
        int newEnemyHp = enemyCreature.getCurrentHp();

        int playerDamage = Math.max(0, lastKnownPlayerHp - newPlayerHp);
        int enemyDamage = Math.max(0, lastKnownEnemyHp - newEnemyHp);

        lastKnownPlayerHp = newPlayerHp;
        lastKnownEnemyHp = newEnemyHp;
        notifyExternalPlayerHp();

        if (playerDamage > 0 || enemyDamage > 0) {
            triggerAttackVisuals(playerDamage, enemyDamage);
        }

        refreshStatusUi(false);
    }

    @Override
    public void onDissolveAvailable(boolean available) {
        dissolveAvailable = available;
        if (disposed || battleEnded) return;
        updateDissolveButtonsState();
    }

    @Override
    public void onDissolveTriggered(Creature enemyCreature) {
        dissolveAvailable = false;
        if (disposed) return;
        updateDissolveButtonsState();
    }

    @Override
    public void onBattleFinished(boolean playerWon) {
        if (disposed) return;
        notifyExternalPlayerHp();
        applyBattleEndedUi();
    }

    @Override
    public void hide() {
        if (Gdx.input.getInputProcessor() == stage) {
            Gdx.input.setInputProcessor(null);
        }
    }

    @Override
    public void dispose() {
        if (disposed) return;
        disposed = true;

        if (stage != null) {
            stage.dispose();
            stage = null;
        }
        if (batch != null) {
            batch.dispose();
            batch = null;
        }
        if (font != null) {
            font.dispose();
            font = null;
        }
        if (popupFont != null) {
            popupFont.dispose();
            popupFont = null;
        }
        if (whitePixelTexture != null) {
            whitePixelTexture.dispose();
            whitePixelTexture = null;
            whitePixelRegion = null;
        }
        if (arenaBackgroundTexture != null) {
            arenaBackgroundTexture.dispose();
            arenaBackgroundTexture = null;
        }
    }
}
