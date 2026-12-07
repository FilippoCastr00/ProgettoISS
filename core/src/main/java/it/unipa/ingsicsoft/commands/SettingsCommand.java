package it.unipa.ingsicsoft.commands;

public class SettingsCommand implements Command {
    private final Menu menu;

    public SettingsCommand(Menu menu) {
        this.menu = menu;
    }

    @Override
    public void execute() {
        menu.setState(new SettingsState());
    }
}
