package it.unipa.ingsicsoft.commands;

import it.unipa.ingsicsoft.Main;

public class NewGameCommand implements Command {
    private final Main game;

    public NewGameCommand(Main game) {
        this.game = game;
    }

    @Override
    public void execute() {
        game.startNewGame();
    }
}
