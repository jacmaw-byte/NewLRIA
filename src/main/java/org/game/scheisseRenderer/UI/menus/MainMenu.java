package org.game.scheisseRenderer.UI.menus;

import org.Constants;
import org.game.scheisseRenderer.UI.UI_Button;
import org.game.scheisseRenderer.UI.UI_Menu;
import org.joml.Vector2f;
import org.main.Main;

public class MainMenu extends GameMenu{
    private UI_Button exit_button;

    public MainMenu(GameUI game_ui) {
        super(game_ui);

        menu = new UI_Menu(
                "main menu",
                new Vector2f((float)Constants.SCR_WIDTH / 2f, (float)Constants.SCR_HEIGHT / 2f),
                false
        );

        exit_button = new UI_Button(
                "exit",
                new Vector2f(-200f, -25f),
                new Vector2f(400f, 50f),
                "Quit to title",
                this::exit_world
        );

        menu.add_element(exit_button);
        game_ui.get_ui().add_menu(menu);
    }

    private void exit_world() {
        assert Main.client != null;

        try{
            Main.client.enqueue_disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }


        game_ui.open_root(MenuType.START);
    }
}
