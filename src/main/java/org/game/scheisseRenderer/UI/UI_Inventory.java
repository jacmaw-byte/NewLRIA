package org.game.scheisseRenderer.UI;

import org.game.player.common.inventory.Inventory;
import org.game.player.common.inventory.Item;
import org.game.scheisseRenderer.image.Sprite;
import org.joml.Vector2f;
import org.joml.Vector2i;

public class UI_Inventory extends UI_Element {
    private static final Vector2i SLOT_ATLAS_POSITION = new Vector2i(0, 0);
    private static final Vector2i SELECTOR_ATLAS_POSITION = new Vector2i(1, 0);

    private final Inventory inventory;
    private final int slot_size;

    // One slot sprite is reused for every slot and moved on each draw
    private final Sprite slot_sprite;
    private final Sprite selector_sprite;

    public UI_Inventory(String name, Inventory inventory, Vector2f position, int slot_size) {
        this.name = name;
        this.inventory = inventory;
        this.slot_size = slot_size;

        set_position(position);
        dimensions = new Vector2f(slot_size * inventory.hotbar_length, slot_size);

        Vector2f slot_dimensions = new Vector2f(slot_size, slot_size);

        slot_sprite = new Sprite(new Vector2f(), slot_dimensions, UI.ui_atlas, SLOT_ATLAS_POSITION);
        selector_sprite = new Sprite(new Vector2f(), slot_dimensions, UI.ui_atlas, SELECTOR_ATLAS_POSITION);
    }

    @Override
    public void draw() {
        // Everything is placed relative to the screen position, so moving the
        // element (or any of its parents) moves the whole hotbar with it
        Vector2f origin = get_screen_position();

        for (int i = 0; i < inventory.hotbar_length; i++) {
            float slot_x = origin.x + slot_size * i;

            slot_sprite.get_transform().set_position(new Vector2f(slot_x, origin.y));
            slot_sprite.draw();

            Item item = inventory.get_item_from_hotbar(i);
            if (item == null) continue;

            Sprite item_sprite = item.get_sprite();
            float item_padding = (slot_size - item_sprite.get_transform().get_scale().x) / 2.0f;

            item_sprite.get_transform().set_position(
                    new Vector2f(slot_x + item_padding, origin.y + item_padding)
            );
            item_sprite.draw();
        }

        selector_sprite.get_transform().set_position(
                new Vector2f(origin.x + slot_size * inventory.selected_slot, origin.y)
        );
        selector_sprite.draw();
    }
}