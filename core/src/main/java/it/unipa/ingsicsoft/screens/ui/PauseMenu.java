package it.unipa.ingsicsoft.screens.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import it.unipa.ingsicsoft.commands.Command;

public class PauseMenu {
    private static final float PANEL_WIDTH  = 420f;
    private static final float BUTTON_WIDTH = 330f;
    private static final float BUTTON_HEIGHT = 50f;

    private static final Color GOLD       = new Color(0.98f, 0.75f, 0.30f, 1f);
    private static final Color GOLD_LIGHT = new Color(1f, 0.88f, 0.50f, 1f);
    private static final Color GOLD_DIM   = new Color(0.55f, 0.42f, 0.20f, 1f);
    private static final Color PANEL_FILL = new Color(0.09f, 0.07f, 0.13f, 0.97f);

    private final Stage stage;
    private final Skin skin;
    private final Table rootTable;
    private final Array<Texture> generatedTextures = new Array<>();
    private KeyboardNavigator keyboardNavigator;

    public PauseMenu(float virtualWidth, float virtualHeight) {
        stage = new Stage(new FitViewport(virtualWidth, virtualHeight));
        keyboardNavigator = new KeyboardNavigator(stage);
        skin = createSkin();
        rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.center();
        stage.addActor(rootTable);
    }

    public Stage getStage() { return stage; }

    public void setOnCancel(Runnable r) {
    if (keyboardNavigator != null) keyboardNavigator.setOnCancel(r);
}

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void buildMain(Command resume, Command save, Command settings, Command backToMain) {

        keyboardNavigator.clear();
        Table panel = newPanel("PAUSA");

        addMenuButton(panel, "Riprendi", resume, "primary");
        addMenuButton(panel, "Salva", save, "default");
        addMenuButton(panel, "Impostazioni", settings, "default");
        addMenuButton(panel, "Torna al Menu Principale", backToMain, "default");

        addHint(panel, "ESC per riprendere");
        rootTable.add(panel).width(PANEL_WIDTH);
    }

    public void buildSettings(Command back) {
        keyboardNavigator.clear();
        Table panel = newPanel("IMPOSTAZIONI");

        panel.add(new Label("(Audio / Video)", skin, "default")).padBottom(16f).row();
        addMenuButton(panel, "Indietro", back, "default");

        rootTable.add(panel).width(PANEL_WIDTH);
    }

    // --- Costruzione UI ---

    private Table newPanel(String titleText) {
        rootTable.clear();

        Table panel = new Table();
        panel.setBackground(skin.getDrawable("panel"));
        panel.pad(30f, 28f, 22f, 28f);

        panel.add(new Label(titleText, skin, "title")).padBottom(10f).row();
        panel.add(new Image(skin.getDrawable("divider")))
             .width(BUTTON_WIDTH).height(2f).padBottom(18f).row();
        return panel;
    }

    private void addMenuButton(Table panel, String label, final Command cmd, String style) {
    TextButton button = new TextButton(label, skin, style);
    button.addListener(new ClickListener() {
        @Override public void clicked(InputEvent event, float x, float y) {
            if (cmd != null) cmd.execute();
        }
    });
    panel.add(button).width(BUTTON_WIDTH).height(BUTTON_HEIGHT).pad(6f).row();
    keyboardNavigator.addButton(button, cmd);   // <-- due argomenti
}

    private void addHint(Table panel, String text) {
        panel.add(new Label(text, skin, "hint")).padTop(14f).row();
    }

    public void actAndDraw(float delta) {
        keyboardNavigator.update();
        stage.act(delta);
        stage.draw();
    }

    public void dispose() {
        stage.dispose();
        skin.dispose();
        for (Texture t : generatedTextures) t.dispose();
        generatedTextures.clear();
        keyboardNavigator = null;
    }

    // --- Skin ---

    private Skin createSkin() {
        Skin s = new Skin();

        BitmapFont buttonFont = new BitmapFont();
        buttonFont.getData().setScale(1.25f);
        s.add("default", buttonFont);

        BitmapFont titleFont = new BitmapFont();
        titleFont.getData().setScale(2.2f);
        s.add("titleFont", titleFont);

        BitmapFont hintFont = new BitmapFont();
        hintFont.getData().setScale(0.95f);
        s.add("hintFont", hintFont);

        s.add("default", new Label.LabelStyle(buttonFont, Color.WHITE));
        s.add("title", new Label.LabelStyle(titleFont, GOLD));
        s.add("hint", new Label.LabelStyle(hintFont, new Color(0.60f, 0.57f, 0.65f, 1f)));

        s.add("panel", createPanelDrawable(), Drawable.class);
        s.add("divider", createDividerDrawable(), Drawable.class);

        // Bottoni normali
        TextButton.TextButtonStyle normal = new TextButton.TextButtonStyle();
        normal.up   = createButtonDrawable(new Color(0.24f, 0.19f, 0.30f, 1f), new Color(0.14f, 0.11f, 0.19f, 1f), GOLD_DIM);
        normal.over = createButtonDrawable(new Color(0.42f, 0.30f, 0.45f, 1f), new Color(0.26f, 0.18f, 0.30f, 1f), GOLD_LIGHT);
        normal.down = createButtonDrawable(new Color(0.12f, 0.10f, 0.16f, 1f), new Color(0.18f, 0.14f, 0.22f, 1f), Color.WHITE);
        normal.focused = createButtonDrawable(
    new Color(0.50f, 0.36f, 0.55f, 1f),   // top più chiaro
    new Color(0.30f, 0.21f, 0.36f, 1f),   // bottom
    GOLD_LIGHT                             // bordo dorato acceso
);
normal.focusedFontColor = new Color(1f, 0.94f, 0.70f, 1f);
        normal.font = buttonFont;
        normal.fontColor = new Color(0.96f, 0.92f, 0.85f, 1f);
        normal.overFontColor = new Color(1f, 0.92f, 0.60f, 1f);
        normal.downFontColor = Color.WHITE;
        s.add("default", normal);

        // Bottone principale (Riprendi)
        TextButton.TextButtonStyle primary = new TextButton.TextButtonStyle();
        primary.up   = createButtonDrawable(new Color(0.85f, 0.62f, 0.20f, 1f), new Color(0.62f, 0.42f, 0.12f, 1f), GOLD_LIGHT);
        primary.over = createButtonDrawable(new Color(0.98f, 0.75f, 0.30f, 1f), new Color(0.78f, 0.55f, 0.18f, 1f), Color.WHITE);
        primary.down = createButtonDrawable(new Color(0.62f, 0.42f, 0.12f, 1f), new Color(0.50f, 0.33f, 0.08f, 1f), Color.WHITE);
        primary.focused = createButtonDrawable(
    new Color(1f, 0.86f, 0.45f, 1f),
    new Color(0.92f, 0.70f, 0.25f, 1f),
    Color.WHITE
);
primary.focusedFontColor = new Color(0.10f, 0.06f, 0.01f, 1f);
        primary.font = buttonFont;
        primary.fontColor = new Color(0.15f, 0.09f, 0.02f, 1f);
        primary.overFontColor = new Color(0.10f, 0.06f, 0.01f, 1f);
        s.add("primary", primary);

        return s;
    }

    // --- Drawable generati ---

    /** Pannello con doppio bordo e angoli smussati, scalabile (nine-patch). */
    private Drawable createPanelDrawable() {
        int size = 32;
        Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);

        pm.setColor(GOLD);
        pm.fill();                                   // bordo esterno
        pm.setColor(PANEL_FILL);
        pm.fillRectangle(2, 2, size - 4, size - 4);  // riempimento
        pm.setColor(GOLD_DIM);
        pm.drawRectangle(5, 5, size - 10, size - 10); // bordo interno sottile

        cutCorners(pm, 3);

        Texture tex = new Texture(pm);
        pm.dispose();
        generatedTextures.add(tex);
        return new NinePatchDrawable(new NinePatch(tex, 10, 10, 10, 10));
    }

    private Drawable createDividerDrawable() {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(GOLD_DIM);
        pm.fill();
        Texture tex = new Texture(pm);
        pm.dispose();
        generatedTextures.add(tex);
        return new TextureRegionDrawable(new TextureRegion(tex));
    }

    /** Bottone con sfumatura verticale, bordo e angoli leggermente smussati. */
    private Drawable createButtonDrawable(Color top, Color bottom, Color border) {
        int w = 32, h = 32, b = 2;
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);

        pm.setColor(border);
        pm.fill();

        for (int y = b; y < h - b; y++) {
            float t = (y - b) / (float) (h - 2 * b - 1);
            pm.setColor(
                top.r + (bottom.r - top.r) * t,
                top.g + (bottom.g - top.g) * t,
                top.b + (bottom.b - top.b) * t,
                1f
            );
            pm.fillRectangle(b, y, w - 2 * b, 1);
        }

        cutCorners(pm, 1);

        Texture tex = new Texture(pm);
        pm.dispose();
        generatedTextures.add(tex);
        return new NinePatchDrawable(new NinePatch(tex, 5, 5, 5, 5));
    }

    /** Rende trasparenti gli angoli del pixmap per un effetto smussato. */
    private void cutCorners(Pixmap pm, int radius) {
        pm.setBlending(Pixmap.Blending.None);
        pm.setColor(0f, 0f, 0f, 0f);
        int w = pm.getWidth(), h = pm.getHeight();
        for (int i = 0; i < radius; i++) {
            for (int j = 0; j < radius - i; j++) {
                pm.drawPixel(i, j);
                pm.drawPixel(w - 1 - i, j);
                pm.drawPixel(i, h - 1 - j);
                pm.drawPixel(w - 1 - i, h - 1 - j);
            }
        }
        pm.setBlending(Pixmap.Blending.SourceOver);
    }
}
