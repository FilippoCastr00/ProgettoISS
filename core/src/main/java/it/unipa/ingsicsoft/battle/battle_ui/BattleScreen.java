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
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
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

    // Durata della schermata finale "Battaglia terminata" dopo la dissolvenza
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
    private final BattleController controller;

    private Stage stage;
    private SpriteBatch batch;
    private BitmapFont font;
    private BitmapFont popupFont;
    private final GlyphLayout popupLayout = new GlyphLayout();
    private Texture whitePixelTexture;
    private TextureRegion whitePixelRegion;
    private Texture arenaBackgroundTexture;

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

    private Table movesGrid;
    private Label messageLabel;
    private final List<TextButton> moveButtons = new ArrayList<>();
    private TextButton dissolveButton;

    private boolean battleEnded = false;
    private float endTimer = 0f;
    private boolean screenSwitched = false;
    private boolean disposed = false;

    public BattleScreen(Game game, Screen previousScreen, String biome) {
        this.game = game;
        this.previousScreen = previousScreen;
        this.biome = biome != null ? biome : "kepler_red_grass";

        Creature player = AlienCreatureFactory.createProtagonistEmanation();
        Creature enemy = AlienCreatureFactory.createWildAlien(this.biome);
        Move dissolveMove = AlienCreatureFactory.createDissolveMove();

        this.displayedPlayerHp = player.getCurrentHp();
        this.displayedEnemyHp = enemy.getCurrentHp();
        this.lastKnownPlayerHp = player.getCurrentHp();
        this.lastKnownEnemyHp = enemy.getCurrentHp();

        this.controller = new BattleController(player, enemy, dissolveMove);
        this.controller.addObserver(this);
    }

    @Override
    public void show() {
        if (batch == null) {
            batch = new SpriteBatch();
        }
        if (font == null) {
            font = new BitmapFont();
            font.getData().setScale(1.1f);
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
            stage = new Stage(new ScreenViewport());
            buildUi();
        }

        Gdx.input.setInputProcessor(stage);
        refreshStatusUi(true);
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
        btnStyle.up = tintedDrawable(new Color(0.18f, 0.2f, 0.28f, 0.95f));
        btnStyle.over = tintedDrawable(new Color(0.3f, 0.35f, 0.48f, 0.95f));
        btnStyle.disabled = tintedDrawable(new Color(0.12f, 0.12f, 0.15f, 0.6f));

        TextButton.TextButtonStyle dissolveStyle = new TextButton.TextButtonStyle();
        dissolveStyle.font = font;
        dissolveStyle.fontColor = Color.GOLD;
        dissolveStyle.up = tintedDrawable(new Color(0.45f, 0.12f, 0.55f, 0.95f));
        dissolveStyle.over = tintedDrawable(new Color(0.65f, 0.2f, 0.75f, 0.95f));
        dissolveStyle.disabled = tintedDrawable(new Color(0.2f, 0.15f, 0.25f, 0.5f));

        Table root = new Table();
        root.setFillParent(true);
        root.pad(16f);

        Table topRow = new Table();

        playerNameLabel = new Label("", labelStyle);
        playerHpTextLabel = new Label("", subLabelStyle);
        playerHpFillImage = new Image(whitePixelRegion);
        Table playerHudBox = createStatusHudBox(playerNameLabel, playerHpFillImage, playerHpTextLabel);

        enemyNameLabel = new Label("", labelStyle);
        enemyHpTextLabel = new Label("", subLabelStyle);
        enemyHpFillImage = new Image(whitePixelRegion);
        Table enemyHudBox = createStatusHudBox(enemyNameLabel, enemyHpFillImage, enemyHpTextLabel);

        topRow.add(playerHudBox).left().top();
        topRow.add().expandX();
        topRow.add(enemyHudBox).right().top();

        root.add(topRow).growX().row();
        root.add().expand().row();

        Table bottomPanel = new Table();
        bottomPanel.setBackground(tintedDrawable(new Color(0.08f, 0.09f, 0.14f, 0.9f)));
        bottomPanel.pad(14f);

        messageLabel = new Label("Preparazione allo scontro...", labelStyle);
        messageLabel.setWrap(true);
        bottomPanel.add(messageLabel).colspan(2).growX().padBottom(12f).row();

        movesGrid = new Table();
        for (final Move move : controller.getPlayerCreature().getMoves()) {
            TextButton btn = new TextButton(move.getName(), btnStyle);
            btn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (battleEnded) return;
                    controller.submitCommand(new UseMoveCommand(move));
                }
            });
            moveButtons.add(btn);
            movesGrid.add(btn).width(220f).height(48f).pad(6f);
        }

        dissolveButton = new TextButton(controller.getDissolveMove().getName(), dissolveStyle);
        dissolveButton.setVisible(false);
        dissolveButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (battleEnded) return;
                controller.submitCommand(new UseDissolveCommand());
            }
        });

        movesGrid.add(dissolveButton).width(220f).height(48f).pad(6f);
        bottomPanel.add(movesGrid).growX();

        root.add(bottomPanel).growX().height(170f);
        stage.addActor(root);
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
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        if (enemyDamage > 0) {
            playerLungeTimer = LUNGE_DURATION;
            enemyHitTimer = HIT_EFFECT_DURATION;
            popups.add(new DamagePopup(
                "-" + enemyDamage,
                w * ENEMY_PLATFORM_X,
                h * ENEMY_PLATFORM_Y + ENEMY_SPRITE_H + 8f,
                0.85f,
                new Color(1f, 0.92f, 0.35f, 1f)
            ));
        }

        if (playerDamage > 0) {
            enemyLungeTimer = LUNGE_DURATION;
            playerHitTimer = HIT_EFFECT_DURATION;
            popups.add(new DamagePopup(
                "-" + playerDamage,
                w * PLAYER_PLATFORM_X,
                h * PLAYER_PLATFORM_Y + PLAYER_SPRITE_H + 8f,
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
        if (movesGrid != null) {
            movesGrid.setVisible(!battleEnded);
        }
        for (TextButton btn : moveButtons) {
            btn.setDisabled(!playerTurn || battleEnded);
            btn.setVisible(!battleEnded
                && controller.getState() != BattleController.BattleState.ENEMY_DEFEATED
                && controller.getState() != BattleController.BattleState.DISSOLVE_ACTION);
        }
        if (dissolveButton != null && battleEnded) {
            dissolveButton.setVisible(false);
            dissolveButton.setDisabled(true);
        }
    }

    private void applyBattleEndedUi() {
        battleEnded = true;
        endTimer = 0f;
        if (movesGrid != null) {
            movesGrid.setVisible(false);
        }
        if (dissolveButton != null) {
            dissolveButton.setVisible(false);
            dissolveButton.setDisabled(true);
        }
        for (TextButton btn : moveButtons) {
            btn.setVisible(false);
            btn.setDisabled(true);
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

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        batch.begin();
        if (arenaBackgroundTexture != null) {
            batch.setColor(Color.WHITE);
            batch.draw(arenaBackgroundTexture, 0f, 0f, w, h);
        }

        // Emanazione appoggiata alla piattaforma in basso a sinistra + scatto/shake/flash
        float playerShakeX = computeShakeOffsetX(playerHitTimer);
        float playerLungeX = computeLungeOffsetX(playerLungeTimer, +1);
        float playerDrawX = w * PLAYER_PLATFORM_X - PLAYER_SPRITE_W * 0.5f + playerShakeX + playerLungeX;
        float playerDrawY = h * PLAYER_PLATFORM_Y;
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
        float enemyDrawX = w * ENEMY_PLATFORM_X - ENEMY_SPRITE_W * 0.5f + enemyShakeX + enemyLungeX;
        float enemyDrawY = h * ENEMY_PLATFORM_Y;
        float enemyAlpha = controller.getDissolveAlpha();
        batch.setColor(ENEMY_COLOR.r, ENEMY_COLOR.g, ENEMY_COLOR.b, ENEMY_COLOR.a * enemyAlpha);
        batch.draw(whitePixelRegion, enemyDrawX, enemyDrawY, ENEMY_SPRITE_W, ENEMY_SPRITE_H);
        if (enemyHitTimer > 0f && enemyAlpha > 0f) {
            float flashAlpha = (enemyHitTimer / HIT_EFFECT_DURATION) * HIT_FLASH_COLOR.a * enemyAlpha;
            batch.setColor(HIT_FLASH_COLOR.r, HIT_FLASH_COLOR.g, HIT_FLASH_COLOR.b, flashAlpha);
            batch.draw(whitePixelRegion, enemyDrawX, enemyDrawY, ENEMY_SPRITE_W, ENEMY_SPRITE_H);
        }

        // Popup numerici fluttuanti per i danni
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

        if (playerDamage > 0 || enemyDamage > 0) {
            triggerAttackVisuals(playerDamage, enemyDamage);
        }

        refreshStatusUi(false);
    }

    @Override
    public void onDissolveAvailable(boolean available) {
        if (dissolveButton != null && !disposed && !battleEnded) {
            dissolveButton.setVisible(available);
            dissolveButton.setDisabled(!available);
        }
    }

    @Override
    public void onDissolveTriggered(Creature enemyCreature) {
        if (dissolveButton != null && !disposed) {
            dissolveButton.setVisible(false);
            dissolveButton.setDisabled(true);
        }
    }

    @Override
    public void onBattleFinished(boolean playerWon) {
        if (disposed) return;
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
