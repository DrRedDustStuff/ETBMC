package org.dablubcat.etb_mc.generator.custom;

import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.dablubcat.etb_mc.world.generator.Generator;

public class PoolroomsGenerator extends Generator {
    public PoolroomsGenerator(int version, RegistryKey<World> world) {
        super(version, world);
    }

    @Override
    public void chunkQueued(ServerWorld world, WorldChunk chunk) {

    }

    @Override
    public void generateChunk(ServerWorld world, WorldChunk chunk, ChunkPos pos) {

    }
}
