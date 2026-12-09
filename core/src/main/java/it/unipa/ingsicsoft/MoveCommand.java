package it.unipa.ingsicsoft;
import it.unipa.ingsicsoft.commands.Command;

public class MoveCommand implements Command {
    private final Character character;
    private float dirX;
    private float dirY;

    public MoveCommand(Character character) {
        this.character = character;
    }

    public void setDirection(float dirX, float dirY) {
        this.dirX = dirX;
        this.dirY = dirY;
    }

    @Override
    public void execute() {
        character.move(dirX, dirY);
    }
}
