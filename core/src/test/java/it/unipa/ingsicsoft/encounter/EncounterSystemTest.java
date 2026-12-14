package it.unipa.ingsicsoft.encounter;

import static org.mockito.Mockito.*;
import org.junit.Before;
import org.junit.Test;
import com.badlogic.gdx.math.Rectangle;

public class EncounterSystemTest {

    private EncounterListener mockListener;
    private EncounterSystem encounterSystem;
    private EncounterZone grassZone;

    @Before
    public void setUp() {
        mockListener = mock(EncounterListener.class);
        encounterSystem = new EncounterSystem(1.0f, mockListener); // 100% probabilità per test deterministico
        grassZone = new EncounterZone("red_grass", "kepler_red_grass", new Rectangle(0f, 0f, 128f, 128f), 1.0f);
        encounterSystem.getZones().add(grassZone);
    }

    // TC-15: Incontro attivato solo al cambio tile dentro la zona
    @Test
    public void testEncounterTriggeredOnNewTileInsideZone() {
        Rectangle playerBounds = new Rectangle(32f, 32f, 32f, 32f);

        // Primo step: inizializza lastTile senza innescare scontro
        encounterSystem.updateOnPlayerMove(playerBounds, 1, 1);
        verify(mockListener, never()).onEncounterTriggered(any());

        // Stesso tile: nessun nuovo check
        encounterSystem.updateOnPlayerMove(playerBounds, 1, 1);
        verify(mockListener, never()).onEncounterTriggered(any());

        // Nuovo tile dentro la zona: innesca scontro
        encounterSystem.updateOnPlayerMove(playerBounds, 2, 1);
        verify(mockListener, times(1)).onEncounterTriggered(grassZone);
    }

    // TC-16: Nessun incontro fuori dalla zona
    @Test
    public void testNoEncounterOutsideZone() {
        Rectangle farBounds = new Rectangle(300f, 300f, 32f, 32f);

        encounterSystem.updateOnPlayerMove(farBounds, 9, 9);
        encounterSystem.updateOnPlayerMove(farBounds, 10, 9);

        verify(mockListener, never()).onEncounterTriggered(any());
    }
}
