package org.game.scheisseRenderer.UI.menus;

import org.game.scheisseRenderer.mainRenderer.MainRenderer;
import org.joml.Vector2f;
import org.game.scheisseRenderer.UI.UI_Menu;

import static org.Constants.SCR_HEIGHT;

public class StartMenu extends GameMenu {

    private static final float BUTTON_SPACING = 55f;

    public StartMenu(GameUI game_ui) {
        super(game_ui, MenuType.START, Layer.SCREEN);

        menu = new UI_Menu("start", new Vector2f(), false);

        float top = SCR_HEIGHT / 2f + 25f;

        add_button_centre_x("Singleplayer", top,                      button_size(), () -> game_ui.open(MenuType.WORLD_SELECTOR));
        add_button_centre_x("Multiplayer",  top - BUTTON_SPACING,     button_size(), () -> game_ui.open(MenuType.SERVER_SELECTOR));
        add_button_centre_x("Quit Game",    top - 2 * BUTTON_SPACING, button_size(), () -> MainRenderer.get_instance().quit_game());
    }

    // Each button gets its own vector because UI_Button keeps the one it is given
    private static Vector2f button_size() {
        return new Vector2f(300f, 50f);
    }

    @Override
    public void on_back_pressed() {
        // Nothing to go back to from the title screen
    }
}