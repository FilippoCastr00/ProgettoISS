package it.unipa.ingsicsoft;

public class BackToMainMenuCommand implements Command {
    private final Menu menu;

    public BackToMainMenuCommand(Menu menu) {
        this.menu = menu;
    }

    @Override
    public void execute() {
        menu.setState(new MainMenuState());
    }
}
