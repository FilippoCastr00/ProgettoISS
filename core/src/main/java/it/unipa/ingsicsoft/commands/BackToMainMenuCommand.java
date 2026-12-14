package it.unipa.ingsicsoft.commands;

import it.unipa.ingsicsoft.screens.Menu;
import it.unipa.ingsicsoft.screens.screen_states.MainMenuState;

public class BackToMainMenuCommand implements Command {
    private final Menu menu;

    public BackToMainMenuCommand(Menu menu) {
        this.menu = menu;
    }

    @Override
    public void execute() {
        menu.setState(new MainMenuState());
    }
}
