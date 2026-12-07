package it.unipa.ingsicsoft.commands;

import it.unipa.ingsicsoft.screens.GameScreen;

public class PauseSettingsCommand implements Command {
    private final GameScreen gameScreen;
    public PauseSettingsCommand(GameScreen gameScreen) { this.gameScreen = gameScreen; }
    @Override public void execute() { gameScreen.openPauseSettings(); }
}
