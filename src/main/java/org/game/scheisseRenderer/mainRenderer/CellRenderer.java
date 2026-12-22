
package org.game.scheisseRenderer.mainRenderer;

import org.game.cell.Cell;
import org.game.cell.CellID;
import org.game.chunkManager.client.ClientChunk;
import org.game.player.client.Camera;
import org.game.scheisseRenderer.image.Texture;
import org.game.server.client.Client;
import org.joml.Vector2i;
import org.types.Colour;

import static org.Constants.*;

public class CellRenderer {

    private Camera camera;
    private Client client;
    private Texture screen;

    // Toggle chunk border rendering
    private boolean render_chunk_borders = false;

    public CellRenderer(Client client) {
        this.client = client;
        this.screen = MainRenderer.get_instance().get_screen().get_texture();

        camera = client.get_player().get_camera();
    }

    public void set_render_chunk_borders(boolean enabled) {
        this.render_chunk_borders = enabled;
    }

    public boolean get_render_chunk_borders() {
        return render_chunk_borders;
    }

    public void render_cells() {
        int camera_top = (int)camera.get_position().y - GRID_HEIGHT / 2;
        int camera_bottom = (int)camera.get_position().y + GRID_HEIGHT / 2;
        int camera_left = (int)camera.get_position().x - GRID_WIDTH / 2;
        int camera_right = (int)camera.get_position().x + GRID_WIDTH / 2;

        for (Vector2i chunk_pos : camera.chunks_in_view) {

            ClientChunk chunk = client.get_chunk_manager().request_chunk(chunk_pos);

            if (chunk == null)
                continue;

            int start_x = Math.max(camera_left - chunk.get_world_position().x, 0);
            int end_x = Math.min(camera_right - chunk.get_world_position().x, CHUNK_SIZE);

            int start_y = Math.max(camera_top - chunk.get_world_position().y, 0);
            int end_y = Math.min(camera_bottom - chunk.get_world_position().y, CHUNK_SIZE);

            int draw_x = chunk.get_world_position().x - (int)camera.get_position().x + GRID_WIDTH / 2;
            int draw_y = chunk.get_world_position().y - (int)camera.get_position().y + GRID_HEIGHT / 2;

            for (int y = start_y; y < end_y; y++) {
                for (int x = start_x; x < end_x; x++) {
                    int drawing_cell_x = draw_x + x;
                    int drawing_cell_y = draw_y + y;

                    Cell foreground_cell = chunk.get_foreground_cell(x, y);

                    if (foreground_cell.get_type().id() == CellID.AIR) {
                        Cell background_cell = chunk.get_background_cell(x, y);
                        screen.set_pixel(drawing_cell_x, drawing_cell_y, background_cell.get_colour());
                    }
                    else {
                        screen.set_pixel(drawing_cell_x, drawing_cell_y, foreground_cell.get_colour());
                    }

                    // Draw chunk borders in red
                    if (render_chunk_borders &&
                            (x == 0 || x == CHUNK_SIZE - 1 ||
                                    y == 0 || y == CHUNK_SIZE - 1)) {

                        screen.set_pixel(drawing_cell_x, drawing_cell_y, new Colour(255, 0, 0));
                    }
                }
            }
        }
    }
}
