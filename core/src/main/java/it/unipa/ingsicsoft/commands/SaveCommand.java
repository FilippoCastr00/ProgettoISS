package it.unipa.ingsicsoft.commands;

import it.unipa.ingsicsoft.screens.GameScreen;

public class SaveCommand implements Command {
    private final GameScreen gameScreen;
    public SaveCommand(GameScreen gameScreen) { this.gameScreen = gameScreen; }
    @Override public void execute() { gameScreen.saveCurrentGame(); }
}
