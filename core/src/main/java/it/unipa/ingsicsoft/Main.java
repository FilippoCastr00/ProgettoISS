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

    /** Invocato da NewGameCommand. */
    public void startNewGame() {
        saveData.clear();
        saveData.flush();
        setScreen(new GameScreen(this, false));
    }

    /** Invocato da ContinueCommand. */
    public void loadGame() {
        if (saveData.getBoolean("hasSave", false)) {
            setScreen(new GameScreen(this, true));
        } else {
            Gdx.app.log("Game", "Nessun salvataggio trovato.");
        }
    }

    public void returnToMenu() {
        setScreen(new Menu(this));
    }

    public Preferences getSaveData() {
        return saveData;
    }

    /**
     * Il dispose della vecchia schermata viene rimandato al frame successivo:
     * setScreen() puo' essere chiamato dall'interno di render() o di un
     * listener della schermata stessa, che non deve essere distrutta mentre
     * sta ancora girando.
     */
    @Override
    public void setScreen(Screen screen) {
        final Screen oldScreen = getScreen();
        super.setScreen(screen);
        if (oldScreen != null && oldScreen != screen) {
            Gdx.app.postRunnable(oldScreen::dispose);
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
