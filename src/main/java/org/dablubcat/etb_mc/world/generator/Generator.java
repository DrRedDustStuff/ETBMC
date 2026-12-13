package org.dablubcat.etb_mc.world.generator;

import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.ArrayListDeque;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.noise.SimplexNoiseSampler;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.dablubcat.etb_mc.world.generator.properties.GeneratorProperties;
import org.dablubcat.etb_mc.world.generator.properties.GeneratorStructure;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;

public abstract class Generator {
    public Identifier field_23;
    protected boolean hasBeenRun;
    public void firstRun(ServerWorld world) {}
    // private GeneratorState state;
    public void chunkQueued(ServerWorld world, WorldChunk chunk) {}
    public abstract void generateChunk(ServerWorld world, WorldChunk chunk, ChunkPos pos);
    public void worldTick(ServerWorld world) {};

    public final GeneratorState getState(ServerWorld world) {
        PersistentStateManager manager = world.getPersistentStateManager();

        return manager.getOrCreate(
                new PersistentState.Type<>(
                        GeneratorState::new,
                        GeneratorState::readNbt,
                        null
                ),
                "etbmc_generator"
        );
    }

    public Generator(int version, RegistryKey<World> world) {
        this.version = version;
        this.world = world;
        this.hasBeenRun = false;
    }

    protected final Hashtable<String,ArrayListDeque<GeneratorQueueItem>> worldGenerateQueue = new Hashtable<>();
    public final int getQueueSize(@Nullable ServerWorld world) {
        if (world == null) {
            return worldGenerateQueue.elements().nextElement().size();
        } else {
            return worldGenerateQueue.get(world.toString()).size();
        }
    }

    /** Batch size declared inside class of generator.
     * This tells the generator manager how many chunks
     * this generator can generate in a single world tick.
     * Values too high, may cause the server to lag and values
     * too low, may cause ungenerated chunks to be visitable.
     * <br> Default is {@code 128}
     * */
    public final int BatchSize = 128;

    public static final Random random = Random.create();
    public static final SimplexNoiseSampler noise = new SimplexNoiseSampler(random);

    protected int version;
    protected RegistryKey<World> world;

    public final int getVersion() {
        return version;
    }

    public final RegistryKey<World> getWorldKey() {
        return world;
    }

    protected final static class GeneratorQueueItem {
        public WorldChunk chunk;
        public ServerWorld world;
    }

    public void addDebug(List<String> text) {
        text.add(String.format("Generator: %s, v:%s", this.field_23, this.version));
        text.add(String.format("Queue Size: %s", this.getQueueSize(null)));
    }
}
