package it.unipa.ingsicsoft.commands;

import it.unipa.ingsicsoft.screens.Menu;
import it.unipa.ingsicsoft.screens.screen_states.CreditsState;

public class CreditsCommand implements Command {
    private final Menu menu;

    public CreditsCommand(Menu menu) {
        this.menu = menu;
    }

    @Override
    public void execute() {
        menu.setState(new CreditsState());
    }
}
