package org.game.player.common.inventory;

import org.game.cell.CellID;
import org.game.scheisseRenderer.image.Sprite;

public interface Item {
    Sprite get_sprite();
    boolean is_block();
    boolean is_item();
    CellID get_id();
    String name();
}
