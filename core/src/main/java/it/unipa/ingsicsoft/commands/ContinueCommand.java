package it.unipa.ingsicsoft.commands;

import it.unipa.ingsicsoft.Main;

public class ContinueCommand implements Command {
    private final Main game;

    public ContinueCommand(Main game) {
        this.game = game;
    }

    @Override
    public void execute() {
        game.loadGame();
    }
}
