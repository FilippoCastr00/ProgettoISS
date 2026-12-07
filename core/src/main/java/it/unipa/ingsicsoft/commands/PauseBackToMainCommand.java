package it.unipa.ingsicsoft.commands;

import it.unipa.ingsicsoft.screens.GameScreen;

public class PauseBackToMainCommand implements Command {
    private final GameScreen gameScreen;
    public PauseBackToMainCommand(GameScreen gameScreen) { this.gameScreen = gameScreen; }
    @Override public void execute() { gameScreen.saveAndReturnToMenu(); }
}
