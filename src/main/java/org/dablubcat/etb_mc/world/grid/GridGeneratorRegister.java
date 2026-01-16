package org.dablubcat.etb_mc.world.grid;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.ETBMCData;
import org.dablubcat.etb_mc.world.dimension.ModDimensions;
import org.dablubcat.etb_mc.world.grid.structures.GridPath;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class GridGeneratorRegister {
    public static final ArrayList<GridGenerator> generator_registry = new ArrayList<>();

    public static final GridBuffer BACKROOMS_BUFFER = new GridBuffer();
    public static final GridGeneratable[] BACKROOMS_POOL = {new GridPath(ETBMC.getId("backrooms_path"))};
    public static final GridGenerator BACKROOMS_GENERATOR = registerGenerator("backrooms",BACKROOMS_POOL, BACKROOMS_BUFFER, 1, 256, ModDimensions.BACKROOMS_LEVEL_KEY);

    public static void register() {
        ServerChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            for (GridGenerator generator : generator_registry) {
                if (ModDimensions.isMyDimension(world, generator.DIMENSION_KEY)) {
                    generator.addChunk(world, chunk);
                }
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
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
                generator.generateGrid(world);
            }
        });
    }

    public static void onSave() throws IOException {
        ETBMC.LOGGER.info("Closing server and writing data");

        String path = ETBMCData.IS_DEDICATED_SERVER ? "./world/data/backrooms/" : "./data/backrooms/";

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
}
