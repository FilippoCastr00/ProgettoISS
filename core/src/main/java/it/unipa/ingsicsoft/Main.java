package it.unipa.ingsicsoft;
package it.unipa.ingsicsoft.audio;
package it.unipa.ingsicsoft.screens;
package it.unipa.ingsicsoft.commands;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public class Main extends com.badlogic.gdx.Game {
    private AudioManager audioManager;
    private Preferences saveData;

    @Override
    public void create() {
        audioManager = AudioManager.getInstance();
        audioManager.playMusic("audio/ambience.ogg");

        saveData = Gdx.app.getPreferences("ingsicsoft_save");

        // Open the main menu screen at startup
        setScreen(new Menu(this));
    }

    /**
     * Receiver action invoked by NewGameCommand.
     */
    public void startNewGame() {
        saveData.clear();
        saveData.flush();
        setScreen(new GameScreen(this, false));
    }

    /**
     * Receiver action invoked by ContinueCommand.
     */
    public void loadGame() {
        boolean hasSave = saveData.getBoolean("hasSave", false);
        if (hasSave) {
            setScreen(new GameScreen(this, true));
        } else {
            Gdx.app.log("Game", "No saved game found.");
        }
    }

    /**
     * Returns control back to the main menu screen.
     */
    public void returnToMenu() {
        setScreen(new Menu(this));
    }

    public Preferences getSaveData() {
        return saveData;
    }

    @Override
    public void setScreen(com.badlogic.gdx.Screen screen) {
        com.badlogic.gdx.Screen oldScreen = getScreen();
        super.setScreen(screen);
        if (oldScreen != null) {
            oldScreen.dispose();
        }
    }

    @Override
    public void dispose() {
        if (getScreen() != null) {
            getScreen().dispose();
        }
        audioManager.dispose();
    }
}
