package org.game.player.common.inventory.items;

import org.game.cell.Cell;
import org.game.cell.CellID;
import org.game.cell.Cells;
import org.game.player.common.inventory.Item;
import org.game.scheisseRenderer.image.Sprite;
import org.game.scheisseRenderer.image.Texture;
import org.joml.Vector2f;

public class GrassItem implements Item {

    Sprite sprite;

    public GrassItem(){
        Texture texture = Cell.get_cell_texture(Cells.GRASS);

        sprite = new Sprite(texture, new Vector2f(), new Vector2f(40, 40));
    }

    @Override
    public Sprite get_sprite() {
        return sprite;
    }

    @Override
    public boolean is_block() {
        return true;
    }

    @Override
    public boolean is_item() {
        return false;
    }

    @Override
    public CellID get_id() {
        return CellID.GRASS;
    }

    @Override
    public String name() {
        return "Grass";
    }
}
