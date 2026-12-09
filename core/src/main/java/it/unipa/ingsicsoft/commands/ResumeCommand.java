package it.unipa.ingsicsoft.commands;

import it.unipa.ingsicsoft.screens.GameScreen;

public class ResumeCommand implements Command {
    private final GameScreen gameScreen;
    public ResumeCommand(GameScreen gameScreen) { this.gameScreen = gameScreen; }
    @Override public void execute() { gameScreen.closePauseMenu(); }
}
