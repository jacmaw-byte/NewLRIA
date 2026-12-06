package org.game.scheisseRenderer.UI;

import org.game.input.Input;
import org.game.input.InputCondition;
import org.game.player.common.inventory.Inventory;
import org.game.player.common.inventory.Item;
import org.game.scheisseRenderer.image.Sprite;
import org.joml.Vector2f;
import org.joml.Vector2i;
import org.lwjgl.glfw.GLFW;

public class UI_Inventory extends UI_Element {
    private static final Vector2i SLOT_ATLAS_POSITION = new Vector2i(0, 0);
    private static final Vector2i SELECTOR_ATLAS_POSITION = new Vector2i(1, 0);

    private final Inventory inventory;
    private final int slot_size;

    // One slot sprite is reused for every slot and moved on each draw
    private final Sprite slot_sprite;
    private final Sprite selector_sprite;

    private boolean opened = false;

    private Item item_dragging;
    private Vector2i item_dragging_position = new Vector2i();

    public UI_Inventory(String name, Inventory inventory, Vector2f position, int slot_size) {
        this.name = name;
        this.inventory = inventory;
        this.slot_size = slot_size;

        set_position(position);
        dimensions = new Vector2f(slot_size * inventory.hotbar_length, slot_size);

        Vector2f slot_dimensions = new Vector2f(slot_size, slot_size);

        slot_sprite = new Sprite(new Vector2f(), slot_dimensions, UI.ui_atlas, SLOT_ATLAS_POSITION);
        selector_sprite = new Sprite(new Vector2f(), slot_dimensions, UI.ui_atlas, SELECTOR_ATLAS_POSITION);

        Input.add_to_input_map(GLFW.GLFW_KEY_E, InputCondition.PRESS, this::toggle_inventory);
    }

    @Override
    protected boolean is_mouse_inside() {
        Vector2i mouse = Input.get_mouse_position();
        Vector2f origin = get_screen_position();

        float hotbar_width = slot_size * inventory.hotbar_length;
        boolean in_hotbar =
                mouse.x >= origin.x && mouse.x <= origin.x + hotbar_width &&
                        mouse.y >= origin.y && mouse.y <= origin.y + slot_size;

        if (in_hotbar) return true;
        if (!opened) return false;

        float grid_width = slot_size * inventory.slot_dimensions.x;
        float grid_height = slot_size * inventory.slot_dimensions.y;

        return mouse.x >= origin.x && mouse.x <= origin.x + grid_width &&
                mouse.y >= origin.y - grid_height && mouse.y <= origin.y;
    }

    public void toggle_inventory() {
        if (opened) {
            // Change dimensions to include only the hotbar
            dimensions = new Vector2f(slot_size * inventory.hotbar_length, slot_size);
            opened = false;
        }
        else {
            // Change dimensions to include the other slots
            dimensions = new Vector2f(
                    slot_size * Math.max(inventory.hotbar_length, inventory.slot_dimensions.x),
                    slot_size * (inventory.slot_dimensions.y + 1)
            );
            opened = true;
        }

    }

    private void pickup_item_from_inventory(int x, int y) {
        Item item = inventory.get_item(x, y);

        if (item != null) {
            item_dragging = item;
            item_dragging_position = new Vector2i(x, y);
        }
    }

    @Override
    public boolean clickable() {
        return true;
    }

    @Override
    public void update() {
        boolean mouse_hovering = is_hovering();

        Vector2f screen_position = get_screen_position().floor();
        Vector2i mouse_position = Input.get_mouse_position();

        // y = slot_dimensions.y is the hotbar. Below that it is the main inventory
        Vector2i slot_position = mouse_position.sub(new Vector2i(
                (int)screen_position.x,
                (int)screen_position.y - inventory.slot_dimensions.y * slot_size
        )).div(slot_size);

        if (mouse_hovering && Input.get_mouse_pressed(0)) {
            pickup_item_from_inventory(slot_position.x, slot_position.y);
        }

        if (item_dragging != null && !Input.get_mouse_pressing(0)) {
            item_dragging = null;

            if (inventory.slot_exists(slot_position.x, slot_position.y))
                inventory.swap_items(item_dragging_position, slot_position);
        }
    }

    private void draw_inventory_slot(int x, int y, Vector2f screen_position) {
        float slot_x = screen_position.x + slot_size * x;
        float slot_y = (screen_position.y + slot_size * y) - inventory.slot_dimensions.y * slot_size;

        slot_sprite.get_transform().set_position(new Vector2f(slot_x, slot_y));
        slot_sprite.draw();

        if (item_dragging_position.equals(x, y) && item_dragging != null) {
            return;
        }

        Item item = inventory.get_item(x, y);
        if (item == null) return;

        Sprite item_sprite = item.get_sprite();
        float item_padding = (slot_size - item_sprite.get_transform().get_scale().x) / 2.0f;

        item_sprite.get_transform().set_position(
                new Vector2f(slot_x + item_padding, slot_y + item_padding)
        );
        item_sprite.draw();
    }

    @Override
    public void draw() {
        Vector2f screen_position = get_screen_position();

        Vector2f mouse_position = new Vector2f(
                Input.get_mouse_position()
        );

        if(opened) {
            for (int x = 0; x < inventory.slot_dimensions.x; x++) {
                for (int y = 0; y < inventory.slot_dimensions.y; y++) {
                    draw_inventory_slot(x, y, screen_position);
                }
            }
        }

        for (int x = 0; x < inventory.hotbar_length; x++) {
            draw_inventory_slot(x, inventory.slot_dimensions.y, screen_position);
        }

        selector_sprite.get_transform().set_position(
                new Vector2f(screen_position.x + slot_size * inventory.selected_slot, screen_position.y)
        );
        selector_sprite.draw();

        // Draw item being dragged at the cursor
        if (item_dragging != null) {
            Sprite item_sprite = item_dragging.get_sprite();
            item_sprite.get_transform().set_position(
                    mouse_position.sub(
                            new Vector2f(item_sprite.get_transform().get_scale()).div(2)
                    )
            );
            item_sprite.draw();
        }
    }
}