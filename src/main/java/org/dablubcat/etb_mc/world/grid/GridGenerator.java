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

import org.dablubcat.etb_mc.ETBMCData;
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

    public int getBufferSize() {
        return this.buffer.getGeneratablesInQueue();
    }

    public int getBatchSize() {
        return this.batch_size;
    }

    private float totalWeight = 0;

    public GridGeneratable selectNextGeneratable(GridPosition position, WorldChunk chunk) {
        float weight_multiplier = position
                .normalize() // give back -1 0 or 1 for x and y
                .multiply(-1, -1) // invert
                .add(1,1) // give back 0 1 or 2 for x and y
                .total() * 0.5f; // add x and y AND multiply by 0.5 for 0, 0.5, 1, 1.5 or 2

        if (totalWeight == 0) {
            for (GridGeneratable generatable : this.pool) {
                if (generatable.getWeight() < 0) {
                    throw new IllegalArgumentException("Weights must be non-negative");
                } else if (generatable.getWeight() > 100) {
                    throw new IllegalArgumentException("For consistency reasons weight cannot be above 100");
                }
                float add = generatable.getWeight();
                totalWeight += add;
            }

            if (totalWeight == 0) {
                throw new IllegalArgumentException("Total weight must be above 0");
            }
        }

        float r = random.nextFloat() * totalWeight;
        float cumulative = 0f;

        for (GridGeneratable generatable : pool) {
            cumulative += generatable.getWeight();
            if (r < cumulative) {
                return generatable.makeNew(position, chunk);
            }
        }

        return this.pool[0];
    }

    public void addSurroundingChunks(World world, WorldChunk chunk, int size) {
        ChunkPos pos = chunk.getPos();

        for (int ix = 0; ix < size; ix++) {
            for (int iy = 0; iy < size; iy++) {
                int x = size / 2 - ix;
                int y = size / 2 - iy;

                addChunk(world, world.getChunk(x + pos.x, y + pos.z));
            }
        }
    }

    public void addChunk(World world, WorldChunk chunk) {
        if (this.chunk_list.contains(Conversion.chunkPosString(chunk.getPos()))) { return; }
        this.chunk_list.add(Conversion.chunkPosString(chunk.getPos()));
        pushGeneratablesFromChunk(chunk);
        world.setBlockState(Conversion.literalChunkPosToBlockPos(chunk.getPos(), 32).add(0,0,0), ETBMCData.BlockStates.YELLOW_WOOL);
        world.setBlockState(Conversion.literalChunkPosToBlockPos(chunk.getPos(), 32).add(1,0,0), ETBMCData.BlockStates.YELLOW_WOOL);
        world.setBlockState(Conversion.literalChunkPosToBlockPos(chunk.getPos(), 32).add(0,0,1), ETBMCData.BlockStates.YELLOW_WOOL);
        world.setBlockState(Conversion.literalChunkPosToBlockPos(chunk.getPos(), 32).add(1,0,1), ETBMCData.BlockStates.YELLOW_WOOL);
    }

    private void pushGeneratablesFromChunk(WorldChunk chunk) {
        this.pushGeneratable(chunk, 0,0, 25,0);
        this.pushGeneratable(chunk, 1,0, 25,0);
        this.pushGeneratable(chunk, 0,1, 25,0);
        this.pushGeneratable(chunk, 1,1, 25,0);
    }

    private void pushGeneratable(WorldChunk chunk, int x, int y, int tries,int attempts) {
        if (tries <= attempts) {
            this.buffer.push(this.pool[0].makeNew(GridPosition.fromChunkPosition(chunk.getPos()).add(x,y), chunk));
            return;
        }
        if (this.buffer.push(selectNextGeneratable(GridPosition.fromChunkPosition(chunk.getPos()).add(x,y), chunk)) == null) {
            this.pushGeneratable(chunk, x,y, tries, attempts+1);
        }
    }

    public void generateGrid(World world) {
        for (int i = 0; i < this.batch_size; i++) {
            if (this.buffer.isGenerated()) { return; }

            GridGeneratable generatable = this.buffer.pop();
            if (generatable == null) {
                LOGGER.warn("generatable is null : very bad");
                return;
            }

            generatable.generate(world, generatable.position);
            this.buffer.addGenerated(generatable);

            world.setBlockState(Conversion.literalGridPosToBlockPos(generatable.position, 32), ETBMCData.BlockStates.GREEN_WOOL);
        }
    }

    public String getBufferString() {
        return this.buffer.toString() + "\n" + this.chunk_list;
    }
}
