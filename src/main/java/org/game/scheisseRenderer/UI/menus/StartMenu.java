package org.game.scheisseRenderer.UI.menus;

import org.Constants;
import org.game.scheisseRenderer.UI.UI_Button;
import org.game.scheisseRenderer.UI.UI_Menu;
import org.game.scheisseRenderer.mainRenderer.MainRenderer;
import org.joml.Vector2f;

public class StartMenu extends GameMenu {

    public StartMenu(GameUI game_ui) {
        super(game_ui);

        menu = new UI_Menu("start", new Vector2f(), true);

        float x = (float) Constants.SCR_WIDTH / 2 - 150;
        float y = (float) Constants.SCR_HEIGHT / 2;

        menu.add_element(new UI_Button("singleplayer", new Vector2f(x, y + 25),
                new Vector2f(300f, 50f), "Singleplayer",
                () -> game_ui.open(MenuType.WORLD_SELECTOR)));

        menu.add_element(new UI_Button("multiplayer", new Vector2f(x, y - 30),
                new Vector2f(300f, 50f), "Multiplayer",
                () -> game_ui.open(MenuType.SERVER_SELECTOR)));

        menu.add_element(new UI_Button("quit", new Vector2f(x, y - 85),
                new Vector2f(300f, 50f), "Quit Game",
                () -> MainRenderer.get_instance().quit_game()));

        game_ui.get_ui().add_menu(menu);
    }

    @Override
    public void on_back_pressed() {
        // Nothing to go back to from the title screen
    }
}