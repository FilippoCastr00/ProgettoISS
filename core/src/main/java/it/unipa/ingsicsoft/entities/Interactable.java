package it.unipa.ingsicsoft.entities;

import com.badlogic.gdx.math.Rectangle;

public interface Interactable {
    Rectangle getInteractionBounds();
    void interact(Player player);
    String getPromptText();
}
