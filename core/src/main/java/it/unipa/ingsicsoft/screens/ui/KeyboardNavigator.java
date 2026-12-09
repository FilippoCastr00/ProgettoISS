package it.unipa.ingsicsoft.screens.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Array;
import it.unipa.ingsicsoft.commands.Command;

public class KeyboardNavigator {
    private final Stage stage;
    private final Array<TextButton> buttons = new Array<>();
    private final Array<Command> commands = new Array<>();
    private int focusedIndex = -1;
    private Runnable onCancel;

    public KeyboardNavigator(Stage stage) { this.stage = stage; }

    public void setOnCancel(Runnable onCancel) { this.onCancel = onCancel; }

    public void clear() {
        buttons.clear();
        commands.clear();
        focusedIndex = -1;
        stage.setKeyboardFocus(null);
    }

    public void addButton(TextButton button, Command cmd) {
        buttons.add(button);
        commands.add(cmd);
        if (focusedIndex < 0) {
            focusedIndex = 0;
            stage.setKeyboardFocus(button);
        }
    }

    public void update() {
        boolean confirm = Gdx.input.isKeyJustPressed(Input.Keys.Z);
        boolean cancel  = Gdx.input.isKeyJustPressed(Input.Keys.X);

        if (buttons.size == 0) {
            if (cancel && onCancel != null) onCancel.run();
            return;
        }

        boolean up    = Gdx.input.isKeyJustPressed(Input.Keys.UP)
                     || Gdx.input.isKeyJustPressed(Input.Keys.W);
        boolean down  = Gdx.input.isKeyJustPressed(Input.Keys.DOWN)
                     || Gdx.input.isKeyJustPressed(Input.Keys.S);
        boolean left  = Gdx.input.isKeyJustPressed(Input.Keys.LEFT)
                     || Gdx.input.isKeyJustPressed(Input.Keys.A);
        boolean right = Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)
                     || Gdx.input.isKeyJustPressed(Input.Keys.D);

        if (up || left)    moveFocus(-1);
        if (down || right) moveFocus(+1);

        if (confirm) {
            if (focusedIndex < 0) focusedIndex = 0;
            Command cmd = commands.get(focusedIndex);
            if (cmd != null) cmd.execute();
        }
        if (cancel && onCancel != null) onCancel.run();
    }

    private void moveFocus(int delta) {
        if (buttons.size == 0) return;
        focusedIndex = (focusedIndex + delta + buttons.size) % buttons.size;
        stage.setKeyboardFocus(buttons.get(focusedIndex));
    }
}
