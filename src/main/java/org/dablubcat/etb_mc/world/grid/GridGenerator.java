package org.dablubcat.etb_mc.world.grid;

import net.fabricmc.fabric.impl.attachment.AttachmentPersistentState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.dablubcat.etb_mc.ETBMC;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import org.dablubcat.util.Conversion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GridGenerator {
    public static final Logger LOGGER = LoggerFactory.getLogger(ETBMC.MOD_ID + ".grid_generator");

    public final String name;

    public final RegistryKey<World> DIMENSION_KEY;
    private final Random random;
    private ArrayList<String> chunk_list;
    private final GridBuffer buffer;
    private final GridGeneratable[] pool;

    private final int batch_size;

    public GridGenerator(GridGeneratable[] pool, GridBuffer buffer, long seed, int batch_size, RegistryKey<World> dimension_key, String name) {
        this.pool = pool;
        this.buffer = buffer;
        this.chunk_list = new ArrayList<>();
        this.random = new Random(seed);

        this.name = name;

        this.batch_size = batch_size;
        this.DIMENSION_KEY = dimension_key;
    }

    public void loadBuffer(String[] bufferString) {
        this.buffer.loadString(bufferString);
        this.chunk_list = new ArrayList<>(List.of(bufferString[2].split(", ")));
    }

    public GridGeneratable selectNextGeneratable(GridPosition position, WorldChunk chunk) {
        int selected_grid_generatable = this.random.nextInt(this.pool.length);
        GridGeneratable generatable = this.pool[(selected_grid_generatable > 0 ? this.pool.length : 1) - 1].makeNew(position, chunk);
        if (generatable == null) { LOGGER.warn("selected a null somehow"); }
        return generatable;
    }

    public void addSurroundingChunks(World world, WorldChunk chunk, int size) {
        ChunkPos pos = chunk.getPos();

        for (int ix = 0; ix < size; ix++) {
            for (int iy = 0; iy < size; iy++) {
                int x = ix - size / 2;
                int y = iy - size / 2;

                if (this.chunk_list.contains(Conversion.chunkPosString(world.getChunk(x + pos.x, y + pos.z).getPos()))) { continue; }
                this.chunk_list.add(Conversion.chunkPosString(world.getChunk(x + pos.x, y + pos.z).getPos()));
                pushGeneratablesFromChunk(world.getChunk(x + pos.x, y + pos.z));
            }
        }
    }

    public void addChunk(World world, WorldChunk chunk) {
        if (this.chunk_list.contains(Conversion.chunkPosString(chunk.getPos()))) { return; }
        this.chunk_list.add(Conversion.chunkPosString(chunk.getPos()));
        pushGeneratablesFromChunk(chunk);
    }

    private void pushGeneratablesFromChunk(WorldChunk chunk) {
        this.buffer.push(selectNextGeneratable(GridPosition.fromChunkPosition(chunk.getPos()).add(0,0), chunk));
        this.buffer.push(selectNextGeneratable(GridPosition.fromChunkPosition(chunk.getPos()).add(1,0), chunk));
        this.buffer.push(selectNextGeneratable(GridPosition.fromChunkPosition(chunk.getPos()).add(0,1), chunk));
        this.buffer.push(selectNextGeneratable(GridPosition.fromChunkPosition(chunk.getPos()).add(1,1), chunk));
    }

    public void generateGrid(World world) {
        for (int i = 0; i < this.batch_size; i++) {
            if (this.buffer.isGenerated()) { return; }

            GridGeneratable generatable = this.buffer.pop();
            if (generatable == null) {
                LOGGER.warn("generatable is null : very bad");
                return;
            }
            generatable.generate(world);
            this.buffer.addGenerated(generatable);
        }
    }

    public String getBufferString() {
        return this.buffer.toString() + "\n" + this.chunk_list;
    }
}
