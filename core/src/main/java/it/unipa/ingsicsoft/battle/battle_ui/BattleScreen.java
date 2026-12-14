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
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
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
import java.util.List;

public class BattleScreen extends ScreenAdapter implements BattleObserver {
    private static final Color PLAYER_COLOR = new Color(0.25f, 0.75f, 1f, 1f);
    private static final Color ENEMY_COLOR = new Color(0.9f, 0.25f, 0.3f, 1f);

    private final Game game;
    private final Screen previousScreen;
    private final BattleController controller;

    private Stage stage;
    private SpriteBatch batch;
    private BitmapFont font;
    private Texture whitePixelTexture;
    private TextureRegion whitePixelRegion;

    private Label enemyStatusLabel;
    private Label playerStatusLabel;
    private Label messageLabel;
    private final List<TextButton> moveButtons = new ArrayList<>();
    private TextButton dissolveButton;

    private boolean finishRequested = false;
    private boolean screenSwitched = false;
    private boolean disposed = false;

    public BattleScreen(Game game, Screen previousScreen, String biome) {
        this.game = game;
        this.previousScreen = previousScreen;

        Creature player = AlienCreatureFactory.createProtagonistEmanation();
        Creature enemy = AlienCreatureFactory.createWildAlien(biome);
        Move dissolveMove = AlienCreatureFactory.createDissolveMove();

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
            font.getData().setScale(1.2f);
        }
        if (whitePixelTexture == null) {
            Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pm.setColor(Color.WHITE);
            pm.fill();
            whitePixelTexture = new Texture(pm);
            pm.dispose();
            whitePixelRegion = new TextureRegion(whitePixelTexture);
        }
        if (stage == null) {
            stage = new Stage(new ScreenViewport());
            buildUi();
        }

        Gdx.input.setInputProcessor(stage);
        refreshStatusLabels();
        updateButtonsState(controller.getState() == BattleController.BattleState.PLAYER_TURN);
    }

    private Drawable tintedDrawable(Color color) {
        return new TextureRegionDrawable(whitePixelRegion).tint(color);
    }

    private void buildUi() {
        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);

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
        playerStatusLabel = new Label("", labelStyle);
        enemyStatusLabel = new Label("", labelStyle);
        topRow.add(playerStatusLabel).expandX().left();
        topRow.add(enemyStatusLabel).expandX().right();

        root.add(topRow).growX().row();
        root.add().expand().row();

        Table bottomPanel = new Table();
        bottomPanel.setBackground(tintedDrawable(new Color(0.08f, 0.09f, 0.14f, 0.9f)));
        bottomPanel.pad(14f);

        messageLabel = new Label("Preparazione allo scontro...", labelStyle);
        messageLabel.setWrap(true);
        bottomPanel.add(messageLabel).colspan(2).growX().padBottom(12f).row();

        Table movesGrid = new Table();
        for (final Move move : controller.getPlayerCreature().getMoves()) {
            TextButton btn = new TextButton(move.getName(), btnStyle);
            btn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (finishRequested) return;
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
                if (finishRequested) return;
                controller.submitCommand(new UseDissolveCommand());
            }
        });

        movesGrid.add(dissolveButton).width(220f).height(48f).pad(6f);
        bottomPanel.add(movesGrid).growX();

        root.add(bottomPanel).growX().height(170f);
        stage.addActor(root);
    }

    private void refreshStatusLabels() {
        Creature p = controller.getPlayerCreature();
        Creature e = controller.getEnemyCreature();
        playerStatusLabel.setText(p.getName() + " | HP: " + p.getCurrentHp() + "/" + p.getMaxHp() + (p.isDefending() ? " [DIFESA]" : ""));
        enemyStatusLabel.setText(e.getName() + " | HP: " + e.getCurrentHp() + "/" + e.getMaxHp() + (e.isDefending() ? " [DIFESA]" : ""));
    }

    private void updateButtonsState(boolean playerTurn) {
        for (TextButton btn : moveButtons) {
            btn.setDisabled(!playerTurn || finishRequested);
            btn.setVisible(!finishRequested
                && controller.getState() != BattleController.BattleState.ENEMY_DEFEATED
                && controller.getState() != BattleController.BattleState.DISSOLVE_ACTION);
        }
    }

    @Override
    public void render(float delta) {
        if (disposed) return;

        if (finishRequested) {
            switchToPreviousScreenOnce();
            return;
        }

        controller.update(delta);

        if (finishRequested) {
            switchToPreviousScreenOnce();
            return;
        }

        Gdx.gl.glClearColor(0.14f, 0.06f, 0.08f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        batch.begin();
        batch.setColor(PLAYER_COLOR);
        batch.draw(whitePixelRegion, w * 0.18f, h * 0.34f, 112f, 112f);

        float enemyAlpha = controller.getDissolveAlpha();
        batch.setColor(ENEMY_COLOR.r, ENEMY_COLOR.g, ENEMY_COLOR.b, ENEMY_COLOR.a * enemyAlpha);
        batch.draw(whitePixelRegion, w * 0.68f, h * 0.52f, 112f, 112f);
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
        dispose();
    }

    @Override
    public void resize(int width, int height) {
        if (stage != null && !disposed) {
            stage.getViewport().update(width, height, true);
        }
    }

    @Override
    public void onStateChanged(BattleController.BattleState newState) {
        if (stage == null || disposed) return;
        updateButtonsState(newState == BattleController.BattleState.PLAYER_TURN);
    }

    @Override
    public void onMessage(String message) {
        if (messageLabel != null && !disposed) {
            messageLabel.setText(message);
        }
    }

    @Override
    public void onHpChanged(Creature playerCreature, Creature enemyCreature) {
        if (!disposed) {
            refreshStatusLabels();
        }
    }

    @Override
    public void onDissolveAvailable(boolean available) {
        if (dissolveButton != null && !disposed) {
            dissolveButton.setVisible(available);
            dissolveButton.setDisabled(!available || finishRequested);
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
        finishRequested = true;
        updateButtonsState(false);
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
        if (whitePixelTexture != null) {
            whitePixelTexture.dispose();
            whitePixelTexture = null;
            whitePixelRegion = null;
        }
    }
}
