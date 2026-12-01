package it.unipa.ingsicsoft;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

public class CreditsState implements MenuState {
    @Override
    public void enter(Menu menu) {
        Label title = new Label("CREDITI - Progetto ISS", menu.getSkin(), "default", Color.WHITE);
        menu.getRootTable().add(title).padBottom(20).row();

        menu.addMenuButton("Indietro", new BackToMainMenuCommand(menu));
    }

    @Override
    public void update(float delta) {
        // Per-frame logic for credits screen
    }
}
