package org.dablubcat.etb_mc.world.grid;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.ETBMCData;
import org.dablubcat.etb_mc.world.dimension.ModDimensions;
import org.dablubcat.etb_mc.world.grid.structures.GridPath;
import org.dablubcat.etb_mc.world.grid.structures.GridStackingStructure;
import org.dablubcat.etb_mc.world.grid.structures.GridStructure;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public final class GridGeneratorRegister {
    // constants
    public static final float IMPOSSIBLE = 0f;
    public static final float VERY_LIKELY = 100f;

    public static final ArrayList<GridGenerator> generator_registry = new ArrayList<>();

    public static final GridGeneratable[] BACKROOMS_POOL = {
            path("backrooms_path_debug", IMPOSSIBLE),
            path("backrooms_path_1", 15f),
            structure("backrooms_structure_1", 2,2, 5f),
            structure("backrooms_pitfalls",  4,4, -11,0.35f)
    };
    public static final GridGenerator BACKROOMS_GENERATOR = registerGenerator("backrooms",BACKROOMS_POOL, 1, 8);

    public static void register() {
        ServerChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            for (GridGenerator generator : generator_registry) {
                if (ModDimensions.isMyDimension(world, generator.DIMENSION_KEY)) {
                    generator.addChunk(world, chunk);
                }
            }
        });

        ServerTickEvents.START_WORLD_TICK.register(world -> {
            for (GridGenerator generator : generator_registry) {
                if (ModDimensions.isMyDimension(world, generator.DIMENSION_KEY) && generator.getBufferSize() >= generator.getBatchSize()) {
                    generator.generateGrid(world);
                }
            }
        });
        /*ServerTickEvents.START_SERVER_TICK.register(server -> {
            for (GridGenerator generator : generator_registry) {
                World world = null;
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    World serverWorld = player.getWorld();
                    if (ModDimensions.isMyDimension(serverWorld, generator.DIMENSION_KEY)) {
                        world = serverWorld;
                        generator.addSurroundingChunks(serverWorld, serverWorld.getChunk(player.getChunkPos().x, player.getChunkPos().z), server.getPlayerManager().getViewDistance());
                    }
                }
                if (world == null) { return; }
                if (generator.getBufferSize() > generator.getBatchSize()) {
                    generator.generateGrid(world);
                }
            }
        });*/
    }

    public static void onSave() throws IOException {
        ETBMC.LOGGER.info("Closing server and writing data");

        String path = ETBMCData.IS_DEDICATED_SERVER ? "./world/data/backrooms/" : "./data/backrooms/";
        ETBMC.LOGGER.info("Saving backrooms files to {}", path);
        new File(path).mkdirs();
        for (GridGenerator generator : generator_registry) {
            FileWriter fileWriter = new FileWriter(path+generator.name+".dat");
            fileWriter.write(generator.getBufferString());
            fileWriter.close();
        }
    }

    public static void onLoad() throws IOException {
        GridGeneratorRegister.register();

        ETBMC.LOGGER.info("Staring server and loading data");
        String path = ETBMCData.IS_DEDICATED_SERVER ? "./world/data/backrooms/" : "./data/backrooms/";
        ETBMC.LOGGER.info("Loading backrooms files from {}", path);
        for (GridGenerator generator : generator_registry) {
            if (!Files.exists(Path.of(path+generator.name+".dat"))) { continue; }
            BufferedReader fileReader = new BufferedReader(new FileReader(path+generator.name+".dat"));
            generator.loadBuffer(new String[]{fileReader.readLine(), fileReader.readLine(), fileReader.readLine()});
        }
    }

    public static GridGenerator registerGenerator(String name, GridGeneratable[] pool, GridBuffer buffer, long seed, int batch_size, RegistryKey<World> dimension_key) {
        GridGenerator generator = new GridGenerator(pool, buffer, seed, batch_size, dimension_key, name);
        generator_registry.add(generator);
        return generator;
    }

    public static GridGenerator registerGenerator(String name, GridGeneratable[] pool, long seed, int batch_size) {
        return registerGenerator(
                name,
                pool,
                new GridBuffer(),
                seed,
                batch_size,
                RegistryKey.of(RegistryKeys.WORLD, ETBMC.getId(name))
        );
    }

    public static GridGeneratable path(String structure_id, float weight) {
        return new GridPath(ETBMC.getId(structure_id), weight);
    }

    public static GridGeneratable structure(String structure_id, int width, int height, int structureHeightOffset, float weight) {
        return new GridStructure(ETBMC.getId(structure_id), new GridSize(width, height), structureHeightOffset, weight);
    }
    public static GridGeneratable structure(String structure_id, int width, int height, float weight) {
        return structure(structure_id, width, height, 0, weight);
    }

    public static GridGeneratable stackingStructure(String structure_id, int width, int height, int structureHeightOffset, int stack_width, int stack_height, float weight) {
        return new GridStackingStructure(ETBMC.getId(structure_id), new GridSize(width, height), new GridSize(stack_width, stack_height), structureHeightOffset, weight);
    }
    public static GridGeneratable stackingStructure(String structure_id, int width, int height, int stack_width, int stack_height, float weight) {
        return stackingStructure(structure_id, width, height, 0, stack_width, stack_height, weight);
    }
}
