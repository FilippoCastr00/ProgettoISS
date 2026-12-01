package it.unipa.ingsicsoft;

import com.badlogic.gdx.scenes.scene2d.ui.Label;

public class SettingsState implements MenuState {
    @Override
    public void enter(Menu menu) {
        Label title = new Label("IMPOSTAZIONI", menu.getSkin(), "default", com.badlogic.gdx.graphics.Color.WHITE);
        menu.getRootTable().add(title).padBottom(20).row();

        // Placeholder for audio/video settings controls
        menu.addMenuButton("Indietro", new BackToMainMenuCommand(menu));
    }

    @Override
    public void update(float delta) {
        // Per-frame logic for settings screen
    }
}
