package org.game.scheisseRenderer.UI.menus;

import org.game.scheisseRenderer.UI.UI_Menu;
import org.joml.Vector2f;

public class WorldSelectorMenu extends GameMenu {

    public WorldSelectorMenu(GameUI game_ui) {
        super(game_ui, MenuType.WORLD_SELECTOR, Layer.SCREEN);

        menu = new UI_Menu("world selector", new Vector2f(), false);

        add_button_centre_x("Create World", 100f, new Vector2f(300f, 50f),
                () -> game_ui.open(MenuType.WORLD_CREATOR));
    }
}