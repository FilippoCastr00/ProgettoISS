package it.unipa.ingsicsoft.commands;

public class ContinueCommand implements Command {
    private final Game game;

    public ContinueCommand(Game game) {
        this.game = game;
    }

    @Override
    public void execute() {
        game.loadGame();
    }
}
