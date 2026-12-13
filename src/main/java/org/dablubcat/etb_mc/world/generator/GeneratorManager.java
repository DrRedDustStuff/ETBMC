package org.dablubcat.etb_mc.world.generator;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.ArrayListDeque;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.util.ETBMCRegistries;
import org.dablubcat.etb_mc.world.dimension.ModDimensions;

import java.util.Objects;


public final class GeneratorManager {

    public static void register() {
        ETBMC.LOGGER.info("Registering GeneratorManager");
        ServerChunkEvents.CHUNK_GENERATE.register(GeneratorManager::queueChunks);
        ServerTickEvents.END_WORLD_TICK.register(GeneratorManager::generateChunk);

        ServerWorldEvents.LOAD.register((server, world) -> {
            ETBMC.LOGGER.info("Loading world {} on server {}",world,server);
            for (Identifier id : ETBMCRegistries.GENERATOR.keySet()) {
                Generator generator = ETBMCRegistries.GENERATOR.get(id);

                if (generator.worldGenerateQueue.contains(world.toString())) continue;

                generator.worldGenerateQueue.put(world.toString(), new ArrayListDeque<>());

                generator.firstRun(world);
            }
        });
        ServerWorldEvents.UNLOAD.register(((server, world) -> {
            ETBMC.LOGGER.info("Unloading world {} on server {}",world,server);
        }));
    }

    private static void queueChunks(ServerWorld world, WorldChunk chunk) {
        if (!ETBMCRegistries.WORLD_GENERATOR.containsKey(world.getRegistryKey())) return;
        Generator generator = ETBMCRegistries.WORLD_GENERATOR.get(world.getRegistryKey());

        generator.chunkQueued(world, chunk);

        Generator.GeneratorQueueItem generatorQueueItem = new Generator.GeneratorQueueItem();
        generatorQueueItem.chunk = chunk;
        generatorQueueItem.world = world;
        generator.worldGenerateQueue.get(world.toString()).add(generatorQueueItem);

        if (!generator.hasBeenRun) {
            generator.hasBeenRun = true;
        }
    }

    private static void generateChunk(ServerWorld world) {
        if (!ETBMCRegistries.WORLD_GENERATOR.containsKey(world.getRegistryKey())) return;
        Generator generator = ETBMCRegistries.WORLD_GENERATOR.get(world.getRegistryKey());

        generator.worldTick(world);

        for (int i = 0; i < generator.BatchSize; i++) {
            if (generator.worldGenerateQueue.get(world.toString()).size() < generator.BatchSize) break;
            else if (Objects.isNull(generator.worldGenerateQueue.get(world.toString()).peek())) continue;
            Generator.GeneratorQueueItem item = generator.worldGenerateQueue.get(world.toString()).poll();
            assert item != null;
            generator.generateChunk(item.world, item.chunk, item.chunk.getPos());
        }
    }

    private static void generateDirect(ServerWorld world, WorldChunk chunk) {
        if (!ETBMCRegistries.WORLD_GENERATOR.containsKey(world.getRegistryKey())) return;
        Generator generator = ETBMCRegistries.WORLD_GENERATOR.get(world.getRegistryKey());

        ETBMC.LOGGER.info("Attempted direct generation");
        generator.generateChunk(world, chunk, chunk.getPos());
    }
}
