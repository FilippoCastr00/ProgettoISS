package it.unipa.ingsicsoft;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import it.unipa.ingsicsoft.audio.AudioManager;

public class SaveAndAudioTest {

    private Preferences prefs;

    @Before
    public void setUp() {
        GdxTestRunner.init();
        prefs = Gdx.app.getPreferences("ingsicsoft_save_test");
        prefs.clear();
        prefs.flush();
    }

    // TC-12 & TC-13: Salvataggio stato completo (mappa, posizione, chiavi) e reset
    @Test
    public void testSaveDataPersistenceAndReset() {
        prefs.putBoolean("hasSave", true);
        prefs.putString("mapPath", "maps/outside_map.tmx");
        prefs.putFloat("playerX", 120.5f);
        prefs.putFloat("playerY", 340.0f);
        prefs.putString("collectedKeys", "airlock_key");
        prefs.flush();

        Preferences reloaded = Gdx.app.getPreferences("ingsicsoft_save_test");
        assertTrue(reloaded.getBoolean("hasSave", false));
        assertEquals("maps/outside_map.tmx", reloaded.getString("mapPath", ""));
        assertEquals(120.5f, reloaded.getFloat("playerX", 0f), 0.001f);
        assertEquals(340.0f, reloaded.getFloat("playerY", 0f), 0.001f);
        assertEquals("airlock_key", reloaded.getString("collectedKeys", ""));

        reloaded.clear();
        reloaded.flush();
        assertFalse(reloaded.getBoolean("hasSave", false));
    }

    // TC-14: Singleton AudioManager, clamping volumi e toggleMute
    @Test
    public void testAudioManagerSingletonAndControls() {
        AudioManager a1 = AudioManager.getInstance();
        AudioManager a2 = AudioManager.getInstance();

        assertNotNull(a1);
        assertSame(a1, a2);

        a1.setSoundVolume(1.5f);
        a1.setMusicVolume(-0.3f);
        assertEquals(1.0f, a1.getSoundVolume(), 0.001f);
        assertEquals(0.0f, a1.getMusicVolume(), 0.001f);

        boolean initialMute = a1.isMuted();
        a1.toggleMute();
        assertEquals(!initialMute, a1.isMuted());
        a1.toggleMute();
        assertEquals(initialMute, a1.isMuted());
    }
}
