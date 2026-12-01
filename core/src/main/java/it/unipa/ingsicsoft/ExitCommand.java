package it.unipa.ingsicsoft;

import com.badlogic.gdx.Gdx;

public class ExitCommand implements Command {
    @Override
    public void execute() {
        Gdx.app.exit();
    }
}
