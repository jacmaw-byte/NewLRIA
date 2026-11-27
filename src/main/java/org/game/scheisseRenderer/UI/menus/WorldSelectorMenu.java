package org.game.scheisseRenderer.UI.menus;

import org.Constants;
import org.game.scheisseRenderer.UI.UI_Button;
import org.game.scheisseRenderer.UI.UI_Menu;
import org.joml.Vector2f;

public class WorldSelectorMenu extends GameMenu {

    public WorldSelectorMenu(GameUI game_ui) {
        super(game_ui);

        menu = new UI_Menu("world selector", new Vector2f(), false);

        menu.add_element(new UI_Button(
                "create",
                new Vector2f((float) Constants.SCR_WIDTH / 2 - 150, 100f),
                new Vector2f(300f, 50f),
                "Create World",
                () -> game_ui.open(MenuType.WORLD_CREATOR)
        ));

        game_ui.get_ui().add_menu(menu);
    }
}