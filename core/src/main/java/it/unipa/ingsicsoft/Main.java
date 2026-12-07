package it.unipa.ingsicsoft;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import it.unipa.ingsicsoft.audio.AudioManager;
import it.unipa.ingsicsoft.screens.GameScreen;
import it.unipa.ingsicsoft.screens.Menu;

public class Main extends Game {
    private AudioManager audioManager;
    private Preferences saveData;

    @Override
    public void create() {
        audioManager = AudioManager.getInstance();
        audioManager.playMusic("audio/ambience.ogg");

        saveData = Gdx.app.getPreferences("ingsicsoft_save");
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
    public void setScreen(Screen screen) {
        Screen oldScreen = getScreen();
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
        if (audioManager != null) {
            audioManager.dispose();
        }
    }
}
