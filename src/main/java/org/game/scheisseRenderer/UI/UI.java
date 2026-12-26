package org.game.scheisseRenderer.UI;


import org.game.input.Input;
import org.game.scheisseRenderer.image.SpriteAtlas;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.List;

public class UI {
    private List<UI_Menu> menus;

    protected static SpriteAtlas ui_atlas;
    protected static UI_Element hovered_element = null;

    public UI(){
        ui_atlas = new SpriteAtlas("assets/sprites/UI_Atlas.png", new Vector2i(32, 32), 2);
        menus = new ArrayList<>();

        ui_atlas.bind();
        ui_atlas.upload_to_opengl();
    }

    public void draw_menus(List<UI_Menu> bottom_first) {
        for (UI_Menu menu : bottom_first) menu.draw();
    }

    public void update_ui(List<UI_Menu> top_first) {
        hovered_element = null;
        for (UI_Menu menu : top_first) {            // topmost menu wins
            hovered_element = menu.find_hovered_element();
            if (hovered_element != null) break;
        }

        Input.set_cursor(hovered_element instanceof UI_TextInputField<?>
                ? Input.ibeam_cursor : Input.arrow_cursor);

        for (UI_Menu menu : top_first) menu.update();
    }

    public void add_menu(UI_Menu menu) { menus.add(menu); }
}
