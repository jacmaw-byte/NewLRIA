package org.game.chunkManager.client;

import org.game.cell.Cell;
import org.game.cell.CellType;
import org.game.cell.Cells;
import org.game.chunkManager.server.ChunkData;
import org.joml.Vector2i;

import static org.Constants.CHUNK_SIZE;

public class ClientChunk {
    private final Cell[] foreground_cells = new Cell[CHUNK_SIZE * CHUNK_SIZE];
    private final Cell[] background_cells = new Cell[CHUNK_SIZE * CHUNK_SIZE];

    private final Vector2i chunk_position;
    private Vector2i world_position;

    private final ClientChunkManager manager;

    public Vector2i get_world_position(){
        return world_position;
    }

    public Vector2i get_chunk_position(){
        return chunk_position;
    }

    public Cell get_foreground_cell(int x, int y){
        int index = x * CHUNK_SIZE + y;

        if (index < 0 || index > CHUNK_SIZE * CHUNK_SIZE)
            return null;

        return foreground_cells[index];
    }

    public void set_foreground_cell(int x, int y, Cell cell){
        foreground_cells[x * CHUNK_SIZE + y] = cell;
    }

    public Cell get_background_cell(int x, int y){
        int index = x * CHUNK_SIZE + y;

        if (index < 0 || index > CHUNK_SIZE * CHUNK_SIZE)
            return null;

        return background_cells[index];
    }

    public void set_background_cell(int x, int y, Cell cell){
        background_cells[x * CHUNK_SIZE + y] = cell;
    }

    public void update_data(ChunkData chunk_data) {
        for (int i = 0; i < chunk_data.foreground_cells().length; i++) {
            CellType foreground_type = Cells.get(chunk_data.foreground_cells()[i]);
            CellType background_type = Cells.get(chunk_data.background_cells()[i]);

            int x = i % CHUNK_SIZE;
            int y = i / CHUNK_SIZE;

            foreground_cells[i] = new Cell(foreground_type, x, y);
            background_cells[i] = new Cell(background_type, x, y);
        }
    }

    public ClientChunk(ClientChunkManager manager, ChunkData chunk_data) {
        this.chunk_position = chunk_data.position();
        world_position = new Vector2i();

        chunk_data.position().mul(CHUNK_SIZE, world_position);
        this.manager = manager;
        
        update_data(chunk_data);
    }
}
