package org.game.scheisseRenderer.UI.menus;

import org.game.scheisseRenderer.UI.UI_Menu;
import org.game.server.client.Client;

public abstract class GameMenu {
    protected final GameUI game_ui;
    protected UI_Menu menu;

    protected GameMenu(GameUI game_ui) {
        this.game_ui = game_ui;
    }

    public void awake() {}
    public void update() {}
    public void on_open() {}
    public void upon_client_connection(Client client) {}

    /** Escape pressed while this menu is showing. Override to change the behaviour. */
    public void on_back_pressed() {
        game_ui.back();
    }

    public void set_active(boolean active) { menu.set_active(active); }
    public UI_Menu get_menu() { return menu; }
}