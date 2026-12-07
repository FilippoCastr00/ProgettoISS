package it.unipa.ingsicsoft;

public class MainMenuState implements MenuState {
    @Override
    public void enter(Menu menu) {
        Game game = menu.getGameReceiver();

        menu.addMenuButton("Nuova Partita", new NewGameCommand(game));
        menu.addMenuButton("Continua", new ContinueCommand(game));
        menu.addMenuButton("Impostazioni", new SettingsCommand(menu));
        menu.addMenuButton("Crediti", new CreditsCommand(menu));
        menu.addMenuButton("Esci", new ExitCommand());
    }

    @Override
    public void update(float delta) {
        // Per-frame logic for the main menu state
    }
}
