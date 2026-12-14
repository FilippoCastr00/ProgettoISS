package it.unipa.ingsicsoft.screens.screen_states;

import it.unipa.ingsicsoft.Main;
import it.unipa.ingsicsoft.commands.ContinueCommand;
import it.unipa.ingsicsoft.commands.CreditsCommand;
import it.unipa.ingsicsoft.commands.ExitCommand;
import it.unipa.ingsicsoft.commands.NewGameCommand;
import it.unipa.ingsicsoft.commands.SettingsCommand;
import it.unipa.ingsicsoft.screens.Menu;

public class MainMenuState implements MenuState {
    @Override
    public void enter(Menu menu) {
        Main game = menu.getGameReceiver();

        menu.addMenuButton("Nuova Partita", new NewGameCommand(game));
        menu.addMenuButton("Continua", new ContinueCommand(game));
        menu.addMenuButton("Impostazioni", new SettingsCommand(menu));
        menu.addMenuButton("Crediti", new CreditsCommand(menu));
        menu.addMenuButton("Esci", new ExitCommand());
    }

    @Override
    public void update(float delta) {
        // Per-frame logic for the main menu state
    }
}
