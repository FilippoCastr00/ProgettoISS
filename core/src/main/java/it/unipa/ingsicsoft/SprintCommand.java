package it.unipa.ingsicsoft;
import it.unipa.ingsicsoft.commands.Command;

public class SprintCommand implements Command {
    private final Character character;
    private boolean sprinting;

    public SprintCommand(Character character) {
        this.character = character;
    }

    public void setSprinting(boolean sprinting) {
        this.sprinting = sprinting;
    }

    @Override
    public void execute() {
        character.sprint(sprinting);
    }
}
