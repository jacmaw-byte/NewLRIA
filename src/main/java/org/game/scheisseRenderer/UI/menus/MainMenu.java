package org.game.scheisseRenderer.UI.menus;

import org.Constants;
import org.game.scheisseRenderer.UI.ButtonCallback;
import org.game.scheisseRenderer.UI.UI_Button;
import org.game.scheisseRenderer.UI.UI_Menu;
import org.joml.Vector2f;
import org.main.Main;

public class MainMenu extends GameMenu {

    private static final Vector2f BUTTON_SIZE = new Vector2f(400f, 50f);
    private static final float BUTTON_SPACING = 60f;

    public MainMenu(GameUI game_ui) {
        super(game_ui, MenuType.MAIN, Layer.MODAL);

        // Root sits at the screen centre, so button positions are offsets from it
        menu = new UI_Menu(
                "main menu",
                new Vector2f(Constants.SCR_WIDTH / 2f, Constants.SCR_HEIGHT / 2f),
                false
        );

        add_menu_button("resume", "Resume", 0, game_ui::back);
        add_menu_button("exit", "Quit to title", 1, this::exit_world);
    }

    private void add_menu_button(String name, String text, int row, ButtonCallback callback) {
        add(new UI_Button(
                name,
                new Vector2f(-BUTTON_SIZE.x / 2f, BUTTON_SIZE.y / 2f - row * BUTTON_SPACING),
                new Vector2f(BUTTON_SIZE),
                text,
                callback
        ));
    }

    private void exit_world() {
        if (Main.client == null) return;

        Main.client.enqueue_disconnect();
    }
}