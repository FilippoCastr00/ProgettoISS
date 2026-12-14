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
     * Mostra una schermata "sopra" quella corrente (es. la battaglia) senza
     * distruggere la corrente: chi ha aperto la nuova schermata ci ritornera'
     * con setScreen(precedente), che a quel punto fara' il dispose della battaglia.
     */
    public void pushScreen(Screen overlay) {
        super.setScreen(overlay);
    }

    /**
     * Cambio schermata definitivo: la vecchia viene distrutta al frame
     * successivo, perche' setScreen() puo' essere chiamato dall'interno del
     * suo stesso render() o di un suo listener.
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
