package org.dablubcat.etb_mc.world.grid;

import net.minecraft.block.BlockState;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.dablubcat.etb_mc.ETBMC;

import java.util.*;

import org.dablubcat.etb_mc.ETBMCData;
import org.dablubcat.etb_mc.world.SeedSupplier;
import org.dablubcat.util.Conversion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GridGenerator {
    public static final Logger LOGGER = LoggerFactory.getLogger(ETBMC.MOD_ID + ".grid_generator");

    public final String name;

    public final RegistryKey<World> DIMENSION_KEY;
    private final Random random;
    private final SeedSupplier seed;
    private ArrayList<String> chunk_list;
    private final GridBuffer buffer;
    public final List<GridGeneratable> pool;

    private final int batch_size;

    public GridGenerator(List<GridGeneratable> pool, GridBuffer buffer, SeedSupplier seed, int batch_size, RegistryKey<World> dimension_key, String name) {
        this.pool = pool;
        this.buffer = buffer;
        this.chunk_list = new ArrayList<>();
        this.seed = seed;
        this.random = new Random(0);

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

    private boolean gotten = false;

    public GeneratableEntry selectNextGeneratable(MinecraftServer server, GridPosition position) {
        if (totalWeight == 0) {
            for (GridGeneratable generatable : this.pool) {
                if (generatable.getWeight() < 0) {
                    throw new IllegalArgumentException("Weights must be non-negative");
                } else if (generatable.getWeight() > 100) {
                    throw new IllegalArgumentException("For consistency reasons weight cannot be above 100");
                }
                totalWeight += generatable.getWeight();
            }

            if (totalWeight == 0) {
                throw new IllegalArgumentException("Total weight must be above 0");
            }
        }

        if (!gotten) {
            random.setSeed(this.seed.get(server));
            gotten = true;
        }

        float r = random.nextFloat() * totalWeight;
        float cumulative = 0f;

        for (GridGeneratable generatable : pool) {
            cumulative += generatable.getWeight();
            if (r <= cumulative) {
                return new GeneratableEntry(generatable, position);
            }
        }

        return new GeneratableEntry(this.pool.getFirst(), position);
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

    public static class QueuedBlock {
        public BlockPos position;
        public BlockState state;
        public QueuedBlock(BlockPos position, BlockState state) {
            this.position = position;
            this.state = state;
        }
    }

    public Stack<QueuedBlock> debug_block_queue = new Stack<>();

    public void onChunkLoaded(World world, WorldChunk chunk) {
        addChunk(world, chunk);
    }

    public void addChunk(World world, WorldChunk chunk) {
        if (this.chunk_list.contains(Conversion.chunkPosString(chunk.getPos()))) { return; }
        this.chunk_list.add(Conversion.chunkPosString(chunk.getPos()));

        debug_block_queue.push(new QueuedBlock(Conversion.literalChunkPosToBlockPos(chunk.getPos(), 0).multiply(2).add(0,0,0), ETBMCData.BlockStates.YELLOW_WOOL));
        debug_block_queue.push(new QueuedBlock(Conversion.literalChunkPosToBlockPos(chunk.getPos(), 0).multiply(2).add(1,0,0), ETBMCData.BlockStates.YELLOW_WOOL));
        debug_block_queue.push(new QueuedBlock(Conversion.literalChunkPosToBlockPos(chunk.getPos(), 0).multiply(2).add(0,0,1), ETBMCData.BlockStates.YELLOW_WOOL));
        debug_block_queue.push(new QueuedBlock(Conversion.literalChunkPosToBlockPos(chunk.getPos(), 0).multiply(2).add(1,0,1), ETBMCData.BlockStates.YELLOW_WOOL));

        pushGeneratablesFromChunk(world.getServer(), chunk);
    }

    private void pushGeneratablesFromChunk(MinecraftServer server, WorldChunk chunk) {
        int tries = 25;
        this.pushGeneratable(server, chunk, 0,0, tries,0);
        this.pushGeneratable(server, chunk, 1,0, tries,0);
        this.pushGeneratable(server, chunk, 0,1, tries,0);
        this.pushGeneratable(server, chunk, 1,1, tries,0);
    }

    private void pushGeneratable(MinecraftServer server, WorldChunk chunk, int x, int y, int tries,int attempts) {
        if (tries >= attempts) {
            GeneratableEntry entry = selectNextGeneratable(server, GridPosition.fromChunkPosition(chunk.getPos()).add(x,y));
            if (this.buffer.push(entry.generatable, entry.position, debug_block_queue) == null) {
                this.pushGeneratable(server, chunk, x,y, tries, attempts+1);
            }
        }
    }

    public void push(GridGeneratable generatable, GridPosition position) {
        this.buffer.push(generatable, position, debug_block_queue);
    }

    public void generateGrid(World world) {
        for (int i = 0; i < this.batch_size; i++) {
            if (this.buffer.isGenerated()) return;

            GeneratableEntry entry = this.buffer.pop();
            if (entry == null) {
                LOGGER.warn("generatable is null : very bad");
                return;
            }

            entry.generate(world);
            this.buffer.addGenerated(entry, entry.position);

            world.setBlockState(Conversion.literalGridPosToBlockPos(entry.position, 3), ETBMCData.BlockStates.GREEN_WOOL);
        }
    }

    public String getBufferString() {
        return this.buffer.toString() + "\n" + this.chunk_list;
    }

    public static class GeneratableEntry {
        public GridGeneratable generatable;
        public GridPosition position;
        public GeneratableEntry(GridGeneratable entry, GridPosition position) {
            this.generatable = entry;
            this.position = position;
        }
        public void generate(World world) {
            this.generatable.generate(world, this.position);
        }
    }
}
