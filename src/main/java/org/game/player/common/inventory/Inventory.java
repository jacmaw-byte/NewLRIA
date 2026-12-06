package org.game.player.common.inventory;

import org.game.input.Input;
import org.game.player.common.inventory.items.DirtItem;
import org.game.player.common.inventory.items.GrassItem;
import org.game.scheisseRenderer.UI.UI_Inventory;
import org.joml.Vector2i;

public class Inventory {
    public Vector2i slot_dimensions;
    public int hotbar_length = 4;
    public int selected_slot = 0;

    private Item[] items;

    UI_Inventory ui_inventory;

    public Inventory(){
        slot_dimensions = new Vector2i(10, 3);

        items = new Item[slot_dimensions.x * slot_dimensions.y + hotbar_length];

        add_item_to_hotbar(0, new DirtItem());
        add_item_to_hotbar(1, new GrassItem());
    }

    public void update(){
        // Move the selected slot by the scroll wheel offset but allow it to seamlessly go to both sides
        selected_slot = ((selected_slot - (int)Input.get_scroll_y()) % hotbar_length + hotbar_length) % hotbar_length;
    }

    public boolean slot_exists(int x, int y) {
        if (x < 0 || y < 0) return false;

        // Main grid: rows 0 to slot_dimensions.y - 1
        if (y < slot_dimensions.y) return x < slot_dimensions.x;

        // Hotbar: the row just below the grid
        if (y == slot_dimensions.y) return x < hotbar_length;

        return false;
    }

    public void swap_items(Vector2i src, Vector2i dest) {
        Item destination_item = get_item(dest.x, dest.y);
        Item source_item = get_item(src.x, src.y);

        add_item(dest.x, dest.y, source_item);
        add_item(src.x, src.y, destination_item);
    }

    public void delete_item(int x, int y) {
        items[y * slot_dimensions.x + x] = null;
    }

    public Item get_item(int x, int y){
        if (y == slot_dimensions.y) return get_item_from_hotbar(x);
        return items[y * slot_dimensions.x + x];
    }

    // Looks at the last few elements in items, where the hotbar is encoded
    public Item get_item_from_hotbar(int x){
        return items[slot_dimensions.x * slot_dimensions.y + x];
    }

    public void add_item(int x, int y, Item item){
        items[y * slot_dimensions.x + x] = item;
    }

    public void add_item_to_hotbar(int x, Item item){
        items[slot_dimensions.x * slot_dimensions.y + x] = item;
    }
}
