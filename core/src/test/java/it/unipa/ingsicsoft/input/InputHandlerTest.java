package it.unipa.ingsicsoft.input;

import static org.mockito.Mockito.*;
import org.junit.Before;
import org.junit.Test;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import it.unipa.ingsicsoft.entities.Player;

public class InputHandlerTest {

    private Player mockPlayer;
    private Input mockInput;
    private Runnable mockInteract;
    private InputHandler inputHandler;

    @Before
    public void setUp() {
        mockPlayer = mock(Player.class);
        when(mockPlayer.getCurrentSpeed()).thenReturn(240f);

        mockInput = mock(Input.class);
        Gdx.input = mockInput;

        mockInteract = mock(Runnable.class);
        inputHandler = new InputHandler(mockPlayer, mockInteract);
    }

    // TC-06: Movimento diagonale (W + D) normalizzato
    @Test
    public void testDiagonalMovementNormalized() {
        when(mockInput.isKeyPressed(Input.Keys.W)).thenReturn(true);
        when(mockInput.isKeyPressed(Input.Keys.D)).thenReturn(true);

        inputHandler.handleInput(1.0f);

        float expected = 240f * 0.70710678f;
        verify(mockPlayer).move(expected, expected);
    }

    // TC-07: Pressione tasto E attiva interazione
    @Test
    public void testInteractKeyTriggersCallback() {
        when(mockInput.isKeyJustPressed(Input.Keys.E)).thenReturn(true);

        inputHandler.handleInput(0.016f);

        verify(mockInteract, times(1)).run();
    }
}
