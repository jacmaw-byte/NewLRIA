package org.game.scheisseRenderer.UI.menus;

import org.game.input.Input;
import org.game.input.InputCallback;
import org.game.input.InputCondition;
import org.game.player.common.inventory.Inventory;
import org.game.scheisseRenderer.UI.*;
import org.game.scheisseRenderer.UI.containers.OutputContainer;
import org.game.scheisseRenderer.UI.containers.OutputConverter;
import org.game.scheisseRenderer.UI.containers.OutputTypes;
import org.game.scheisseRenderer.image.SpriteAtlas;
import org.game.server.client.Client;
import org.joml.Vector2f;
import org.joml.Vector2i;
import org.types.ColourA;
import org.types.Pair;

import java.util.List;

import static org.Constants.SCR_HEIGHT;
import static org.Constants.SCR_WIDTH;

public abstract class GameMenu {
    public enum Layer { OVERLAY, MODAL, SCREEN }

    protected final GameUI game_ui;
    protected UI_Menu menu;
    private final MenuType type;
    private final Layer layer;

    protected GameMenu(GameUI game_ui, MenuType type, Layer layer) {
        this.game_ui = game_ui;
        this.type = type;
        this.layer = layer;
    }

    // ---- Generic ----

    /** Adds any element and returns it, so a field can be assigned in the same line. */
    protected <T extends UI_Element> T add(T element) {
        menu.add_element(element);
        return element;
    }

    // ---- Position helpers (the menu's root is assumed to be at the screen's top left) ----

    protected static float centre_x(float width)  { return SCR_WIDTH  / 2f - width  / 2f; }
    protected static float centre_y(float height) { return SCR_HEIGHT / 2f - height / 2f; }

    // ---- Buttons ----

    protected UI_Button add_button(String text, Vector2f position, Vector2f dimensions, ButtonCallback callback) {
        return add(new UI_Button(text, position, dimensions, text, callback));
    }

    protected UI_Button add_button_centre_x(String text, float y, Vector2f dimensions, ButtonCallback callback) {
        return add_button(text, new Vector2f(centre_x(dimensions.x), y), dimensions, callback);
    }

    protected UI_Button add_button_centre_y(String text, float x, Vector2f dimensions, ButtonCallback callback) {
        return add_button(text, new Vector2f(x, centre_y(dimensions.y)), dimensions, callback);
    }

    protected UI_Button add_button_centred(String text, Vector2f dimensions, ButtonCallback callback) {
        return add_button(text, new Vector2f(centre_x(dimensions.x), centre_y(dimensions.y)), dimensions, callback);
    }

    // ---- Text labels ----

    protected UI_TextLabel add_label(String text, Vector2f position, int font_size) {
        return add(new UI_TextLabel(text, position, font_size, text));
    }

    /** The label's width depends on its text, so this measures it first. */
    protected UI_TextLabel add_label_centre_x(String text, float y, int font_size) {
        UI_TextLabel label = new UI_TextLabel(text, new Vector2f(), font_size, text);
        label.set_position(centre_x(label.get_dimensions().x), y);
        return add(label);
    }

    // ---- Text input ----

    protected <T extends OutputTypes> Pair<UI_TextInputField<T>, OutputContainer<T>>
    add_text_input(String starting_text, Vector2f position, Vector2f dimensions, int padding,
                   OutputConverter<T> converter) {

        OutputContainer<T> container = new OutputContainer<>(converter);
        UI_TextInputField<T> input_field =
                new UI_TextInputField<>("text_input", position, dimensions, starting_text, container, padding);

        return new Pair<>(add(input_field), container);
    }

    protected <T extends OutputTypes> Pair<UI_TextInputField<T>, OutputContainer<T>>
    add_text_input_centre_x(String starting_text, float y, Vector2f dimensions, int padding,
                            OutputConverter<T> converter) {

        return add_text_input(starting_text, new Vector2f(centre_x(dimensions.x), y), dimensions, padding, converter);
    }

    // ---- Images and shapes ----

    protected UI_Image add_image(String path, Vector2f position, Vector2f dimensions) {
        return add(new UI_Image("image", path, position, dimensions));
    }

    protected UI_Image add_image(SpriteAtlas atlas, Vector2i atlas_position, Vector2f position, Vector2f dimensions) {
        return add(new UI_Image("image", position, dimensions, atlas, atlas_position));
    }

    protected UI_Square add_square(Vector2f position, Vector2f dimensions, ColourA colour) {
        return add(new UI_Square("square", position, dimensions, colour));
    }

    /** A square covering the whole screen, drawn behind anything added after it. */
    protected UI_Square add_backdrop(ColourA colour) {
        return add_square(new Vector2f(), new Vector2f(SCR_WIDTH, SCR_HEIGHT), colour);
    }

    // ---- Game widgets and grouping ----

    protected UI_Inventory add_inventory(Inventory inventory, Vector2f position, int slot_size) {
        return add(new UI_Inventory("inventory", inventory, position, slot_size));
    }

    /** An empty parent element, useful for moving or hiding a group of elements together. */
    protected UI_Node add_group(Vector2f position) {
        return add(new UI_Node("group", position));
    }

    protected void remove(UI_Element element) {
        if (element != null) menu.remove_element(element);
    }

    // Checks

    protected boolean is_on_top()      { return game_ui.is_top(this); }
    protected boolean is_visible()     { return game_ui.is_visible(this); }
    protected boolean is_interactive() { return game_ui.is_interactive(this); }

    // Input

    // Only allows inputs if it is interactive
    protected void add_key_input(int key_code, InputCondition condition, InputCallback callback) {
        Input.add_to_input_map(key_code, condition, () -> { if(is_interactive()) callback.callback(); });
    }

    // ---- Lifecycle ----

    public void awake() {}
    public void update() {}
    public void on_open() {}
    public void on_close() {}
    public void on_covered() {}      // another menu was opened on top of this one
    public void on_uncovered() {}    // the menu on top of this one closed
    public void upon_client_connection(Client client) {}
    public void upon_client_disconnection(Client client) {}

    public void on_back_pressed() { game_ui.back(); }

    public MenuType get_type() { return type; }
    public Layer get_layer() { return layer; }
    public UI_Menu get_menu() { return menu; }
    public List<UI_Menu> get_menus() { return List.of(menu); }   // GameHUD overrides to add the hotbar
}