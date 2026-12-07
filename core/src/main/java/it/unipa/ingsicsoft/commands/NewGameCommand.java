package it.unipa.ingsicsoft;

public class NewGameCommand implements Command {
    private final Game game;

    public NewGameCommand(Game game) {
        this.game = game;
    }

    @Override
    public void execute() {
        game.startNewGame();
    }
}
