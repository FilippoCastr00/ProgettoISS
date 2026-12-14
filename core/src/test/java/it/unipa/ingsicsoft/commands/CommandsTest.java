package it.unipa.ingsicsoft.commands;

import static org.mockito.Mockito.*;
import org.junit.Before;
import org.junit.Test;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import it.unipa.ingsicsoft.Main;
import it.unipa.ingsicsoft.screens.GameScreen;
import it.unipa.ingsicsoft.screens.Menu;
import it.unipa.ingsicsoft.screens.screen_states.CreditsState;
import it.unipa.ingsicsoft.screens.screen_states.MainMenuState;
import it.unipa.ingsicsoft.screens.screen_states.SettingsState;

public class CommandsTest {

    private Main mockMain;
    private Menu mockMenu;
    private GameScreen mockGameScreen;

    @Before
    public void setUp() {
        mockMain = mock(Main.class);
        mockMenu = mock(Menu.class);
        mockGameScreen = mock(GameScreen.class);
    }

    // TC-08: Comandi Main
    @Test
    public void testMainMenuGameCommands() {
        new NewGameCommand(mockMain).execute();
        verify(mockMain, times(1)).startNewGame();

        new ContinueCommand(mockMain).execute();
        verify(mockMain, times(1)).loadGame();
    }

    // TC-09: Comandi transizione stati Menu
    @Test
    public void testMenuStateCommands() {
        new SettingsCommand(mockMenu).execute();
        verify(mockMenu).setState(any(SettingsState.class));

        new CreditsCommand(mockMenu).execute();
        verify(mockMenu).setState(any(CreditsState.class));

        new BackToMainMenuCommand(mockMenu).execute();
        verify(mockMenu).setState(any(MainMenuState.class));
    }

    // TC-10: Comandi Menu di Pausa
    @Test
    public void testPauseMenuCommands() {
        new ResumeCommand(mockGameScreen).execute();
        verify(mockGameScreen, times(1)).closePauseMenu();

        new SaveCommand(mockGameScreen).execute();
        verify(mockGameScreen, times(1)).saveCurrentGame();

        new PauseSettingsCommand(mockGameScreen).execute();
        verify(mockGameScreen, times(1)).openPauseSettings();

        new PauseBackToMainCommand(mockGameScreen).execute();
        verify(mockGameScreen, times(1)).saveAndReturnToMenu();
    }

    // TC-11: MainMenuState popola i 5 bottoni
    @Test
    public void testMainMenuStateAddsFiveButtons() {
        when(mockMenu.getGameReceiver()).thenReturn(mockMain);
        when(mockMenu.getRootTable()).thenReturn(new Table());
        when(mockMenu.getSkin()).thenReturn(mock(Skin.class));

        new MainMenuState().enter(mockMenu);

        verify(mockMenu, times(5)).addMenuButton(anyString(), any(Command.class));
    }
}
