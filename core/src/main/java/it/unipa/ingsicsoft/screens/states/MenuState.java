package it.unipa.ingsicsoft.screens.states;

import it.unipa.ingsicsoft.screens.Menu;

public interface MenuState {
    void enter(Menu menu);
    void update(float delta);
}
