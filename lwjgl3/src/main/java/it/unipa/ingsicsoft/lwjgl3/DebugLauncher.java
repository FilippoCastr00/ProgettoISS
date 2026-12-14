package it.unipa.ingsicsoft.lwjgl3;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import it.unipa.ingsicsoft.Main;
import it.unipa.ingsicsoft.screens.GameScreen;

public class DebugLauncher {
    public static void main(String[] args) {
        if (StartupHelper.startNewJvmIfRequired()) return;

        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Xeno-Mess [DEBUG BUILD]");
        config.useVsync(false); // Disattiva cap FPS per misurare prestazioni reali
        config.setWindowedMode(640, 480);

        new Lwjgl3Application(new Main() {
            private float logTimer = 0f;

            @Override
            public void create() {
                super.create();
                Gdx.app.setLogLevel(Application.LOG_DEBUG);
                Gdx.app.log("DEBUG", "Avvio diretto in GameScreen per testing...");
                setScreen(new GameScreen(this, false));
            }

            @Override
            public void render() {
                super.render();
                logTimer += Gdx.graphics.getDeltaTime();

                // Stampa FPS e memoria heap ogni 2 secondi per verifica RNF
                if (logTimer >= 2.0f) {
                    long usedMemMB = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024);
                    Gdx.app.log("DEBUG-PERF", "FPS: " + Gdx.graphics.getFramesPerSecond() + " | Heap RAM: " + usedMemMB + " MB");
                    logTimer = 0f;
                }

                // Scorciatoia F5 = Salva rapido, F9 = Carica rapido
                if (Gdx.input.isKeyJustPressed(Input.Keys.F5) && getScreen() instanceof GameScreen) {
                    ((GameScreen) getScreen()).saveCurrentGame();
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.F9)) {
                    loadGame();
                }
            }
        }, config);
    }
}
