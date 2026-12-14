package it.unipa.ingsicsoft.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import it.unipa.ingsicsoft.Main;
import it.unipa.ingsicsoft.commands.Command;
import it.unipa.ingsicsoft.screens.screen_states.MainMenuState;
import it.unipa.ingsicsoft.screens.screen_states.MenuState;
import it.unipa.ingsicsoft.screens.ui.KeyboardNavigator;

public class Menu extends ScreenAdapter {
    private static final float VIRTUAL_WIDTH = 1280f;
    private static final float VIRTUAL_HEIGHT = 720f;

    private final Main gameReceiver;
    private final Array<Texture> generatedTextures = new Array<>();
    private Stage stage;
    private Skin skin;
    private Table rootTable;
    private Texture backgroundTexture;
    private MenuState currentState;
    private KeyboardNavigator keyboardNavigator;

    public Menu(Main gameReceiver) {
        this.gameReceiver = gameReceiver;
    }

    @Override
    public void show() {
        stage = new Stage(new FitViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT));
        Gdx.input.setInputProcessor(stage);
        keyboardNavigator = new KeyboardNavigator(stage);

        skin = createStyledSkin();

        backgroundTexture = loadOrGenerateBackground();
        Image bgImage = new Image(backgroundTexture);
        bgImage.setFillParent(true);
        bgImage.setScaling(Scaling.fill);
        stage.addActor(bgImage);

        rootTable = new Table();
        rootTable.setFillParent(true);
        stage.addActor(rootTable);

        setState(new MainMenuState());
    }

    public void setState(MenuState newState) {
        this.currentState = newState;
        rootTable.clear();
        keyboardNavigator.clear();

        Label titleLabel = new Label("Xeno-Mess", skin, "title");
        rootTable.add(titleLabel).padBottom(40f).row();

        if (currentState != null) {
            currentState.enter(this);
        }
    }

    public TextButton addMenuButton(String label, final Command command) {
    TextButton button = new TextButton(label, skin);
    button.addListener(new ClickListener() {
        @Override
        public void clicked(InputEvent event, float x, float y) {
            if (command != null) command.execute();
        }
    });
    rootTable.add(button).width(300f).height(58f).pad(10f).row();
    keyboardNavigator.addButton(button, command);   // <-- due argomenti
    return button;
}

    public Main getGameReceiver() {
        return gameReceiver;
    }

    public Table getRootTable() {
        return rootTable;
    }

    public Skin getSkin() {
        return skin;
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.08f, 0.09f, 0.13f, 1f);
        if (currentState != null) {
            currentState.update(delta);
        }
        keyboardNavigator.update();
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (stage != null) {
            stage.dispose();
            stage = null;
        }
        if (skin != null) {
            skin.dispose();
            skin = null;
        }
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
            backgroundTexture = null;
        }
        for (Texture tex : generatedTextures) {
            tex.dispose();
        }
        generatedTextures.clear();
        keyboardNavigator = null;
    }

    private Texture loadOrGenerateBackground() {
        if (Gdx.files.internal("menu_bg.png").exists()) {
            return new Texture(Gdx.files.internal("menu_bg.png"));
        }
        Pixmap pixmap = new Pixmap(1, 256, Pixmap.Format.RGBA8888);
        Color top = new Color(0.07f, 0.10f, 0.18f, 1f);
        Color bottom = new Color(0.16f, 0.20f, 0.30f, 1f);
        for (int y = 0; y < 256; y++) {
            float t = y / 255f;
            pixmap.setColor(
                top.r + (bottom.r - top.r) * t,
                top.g + (bottom.g - top.g) * t,
                top.b + (bottom.b - top.b) * t,
                1f
            );
            pixmap.drawPixel(0, y);
        }
        Texture tex = new Texture(pixmap);
        pixmap.dispose();
        return tex;
    }

    private Skin createStyledSkin() {
        Skin s = new Skin();

        BitmapFont buttonFont = new BitmapFont();
        buttonFont.getData().setScale(1.4f);
        s.add("default", buttonFont);

        BitmapFont titleFont = new BitmapFont();
        titleFont.getData().setScale(2.8f);
        s.add("titleFont", titleFont);

        Label.LabelStyle defaultLabel = new Label.LabelStyle(buttonFont, Color.WHITE);
        s.add("default", defaultLabel);

        Label.LabelStyle titleLabel = new Label.LabelStyle(titleFont, new Color(0.95f, 0.82f, 0.35f, 1f));
        s.add("title", titleLabel);

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.up = createBorderedDrawable(new Color(0.14f, 0.18f, 0.28f, 0.95f), new Color(0.35f, 0.55f, 0.85f, 1f));
        btnStyle.over = createBorderedDrawable(new Color(0.22f, 0.30f, 0.48f, 1f), new Color(0.95f, 0.82f, 0.35f, 1f));
        btnStyle.down = createBorderedDrawable(new Color(0.10f, 0.14f, 0.22f, 1f), Color.WHITE);
        btnStyle.font = buttonFont;
        btnStyle.fontColor = Color.WHITE;
        btnStyle.overFontColor = new Color(0.95f, 0.82f, 0.35f, 1f);
        s.add("default", btnStyle);
        btnStyle.focused = createBorderedDrawable(
    new Color(0.28f, 0.38f, 0.58f, 1f),
    new Color(0.95f, 0.82f, 0.35f, 1f)
);

        return s;
    }

    private TextureRegionDrawable createBorderedDrawable(Color fill, Color border) {
        int w = 64;
        int h = 32;
        int b = 2;
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        pm.setColor(border);
        pm.fill();
        pm.setColor(fill);
        pm.fillRectangle(b, b, w - 2 * b, h - 2 * b);
        Texture tex = new Texture(pm);
        pm.dispose();
        generatedTextures.add(tex);
        return new TextureRegionDrawable(new TextureRegion(tex));
    }
}
