package org.dablubcat.etb_mc.world.grid;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.ETBMCData;
import org.dablubcat.etb_mc.world.SeedSupplier;
import org.dablubcat.etb_mc.world.dimension.ModDimensions;
import org.dablubcat.etb_mc.world.grid.structures.GridPath;
import org.dablubcat.etb_mc.world.grid.structures.GridStackingStructure;
import org.dablubcat.etb_mc.world.grid.structures.GridStructure;
import org.dablubcat.util.Dict;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class GridGeneratorRegister {
    public static final Logger STRUCTURE_LOGGER = LoggerFactory.getLogger(ETBMC.MOD_NAME + "/StructureLoading");
    public static final Logger GENERATOR_LOGGER = LoggerFactory.getLogger(ETBMC.MOD_NAME + "/GeneratorLoading");

    // constants
    public static final float IMPOSSIBLE = 0f;
    public static final float VERY_LIKELY = 100f;

    public static final Dict<String, GridGeneratable[]> pool_registry = new Dict<>();

    public static final ArrayList<GridGenerator> generator_registry = new ArrayList<>();
    public static final ArrayList<Identifier> generator_entries = new ArrayList<>();

    public static final GridGeneratable[] BACKROOMS_POOL = registerGeneratablePool("backrooms_pool",
            path("backrooms_path_debug", IMPOSSIBLE),
            path("backrooms_path_1", 15f),

            structure("backrooms_structure_1", 2, 2, 12f),

            structure("backrooms_pitfalls",  4,4, -11,0.2f),
            structure("backrooms_pitfalls_bottom", 4, 4, 0.4f));

    // public static final GridGenerator BACKROOMS_GENERATOR = registerGenerator("backrooms", BACKROOMS_POOL, 1, 4);

    public static void registerGenerators() {
        registerGenerator(ETBMC.getId("backrooms"));
    }

    private static void loadData(MinecraftServer server, ResourceManager rm) {
        registerGenerators();
        loadGenerators(rm);
        loadDataForGenerators(server, rm);
    }

    private static void loadGenerators(ResourceManager rm) {
        for (Identifier generator_id : generator_entries) {
            Identifier id = Identifier.of(generator_id.getNamespace(), "grid/generators/"+ generator_id.getPath() + ".json");

            try {
                Optional<Resource> resource = rm.getResource(id);

                if (resource.isEmpty()) {

                    GENERATOR_LOGGER.error("Could not find a generator specification file for '{}'", generator_id);
                } else {

                    InputStream stream = resource.get().getInputStream();
                    JsonObject data = new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), JsonObject.class);

                    if (isGeneratorMalformed(data)) {
                        GENERATOR_LOGGER.error("generator is malformed");
                    } else {

                        SeedSupplier seed;
                        if (data.has("seed")) {
                            if (data.get("seed").getAsString().toUpperCase().equals(data.get("seed").getAsString().toLowerCase())) {
                                seed = server -> data.get("seed").getAsLong();
                            } else {
                                String e = data.get("seed").getAsString();

                                if (Objects.equals(e, "world")) seed = server -> server.getOverworld().getSeed();

                                else seed = server -> 1L;
                            }
                        } else {
                            seed = server -> 1L;
                        }

                        registerGenerator(generator_id.getPath(),
                                pool_registry.get(data.get("pool_id").getAsString()),
                                seed,
                                data.has("batch_size") ? data.get("batch_size").getAsInt() : 4);
                        GENERATOR_LOGGER.info("Registered generator '{}'", generator_id.getPath());
                    }
                }
            } catch (IOException e) {
                GENERATOR_LOGGER.error("could not find the a generator specification file for '{}'", generator_id);
            }
        }
    }

    private static boolean isGeneratorMalformed(JsonObject data) {
        return data.isEmpty() && !(data.has("pool_id"));
    }

    private static void loadDataForGenerators(MinecraftServer server, ResourceManager rm) {
        StructureTemplateManager stm = server.getStructureTemplateManager();

        for (GridGenerator generator : generator_registry) {
            STRUCTURE_LOGGER.info("loading structures for generator {}", generator.name);
            for (GridGeneratable generatable : generator.pool) {
                loadStructureForGenerator(generatable, generator, rm, stm);
            }
        }
    }

    private static void loadStructureForGenerator(GridGeneratable generatable, GridGenerator generator, ResourceManager rm, StructureTemplateManager stm) {
        STRUCTURE_LOGGER.info("- loading '{}' for generator {}", generatable.structure, generator.name);

        if (findAndSetStructure(generatable, rm, stm)) {
            STRUCTURE_LOGGER.info("Succeeded to load the structure");
        } else {
            STRUCTURE_LOGGER.error("Failed to load the structure! structure will not be generatable");
        }
    }

    private static boolean findAndSetStructure(GridGeneratable generatable, ResourceManager rm, StructureTemplateManager stm) {
        Identifier id = Identifier.of(generatable.structure.getNamespace(), "grid/structures/"+ generatable.structure.getPath() +".nbt");
        try {
            Optional<Resource> resource = rm.getResource(id);
            if (resource.isEmpty()) {
                STRUCTURE_LOGGER.error("- Resource not found :(");
            } else {
                InputStream stream = resource.get().getInputStream();
                NbtCompound nbt = NbtIo.readCompressed(stream, NbtSizeTracker.ofUnlimitedBytes());
                generatable.structureTemplate = stm.createTemplate(nbt);
            }
            return resource.isPresent();
        } catch (IOException e) {
            STRUCTURE_LOGGER.warn("- could not find file");
            generatable.structureTemplate = null;
            return false;
        }

    }

    public static void register(MinecraftServer server) {
        loadData(server, server.getResourceManager());

        ServerWorldEvents.LOAD.register((s, world) -> {
            if (!ModDimensions.isBackroomsDimension(world)) {
                world.setSpawnPos(new BlockPos(0, 17, 0), 0);
            }
        });

        /*
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register(((player, origin, destination) ->{
            if (ModDimensions.isMyDimension(destination, ModDimensions.BACKROOMS_LEVEL_KEY)) {
                ETBMC.LOGGER.info("Went from {} to {} (aka backrooms)", origin.getRegistryKey(), destination.getRegistryKey());
                player.setPosition(0, 32, 0);
            }
        }));
         */

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (GridGenerator generator : generator_registry) {
                if (ModDimensions.isMyDimension(world, generator.DIMENSION_KEY)) {
                    // Chunk adding phase
                    for (ServerPlayerEntity player : world.getPlayers()) {
                        generator.addSurroundingChunks(world, world.getWorldChunk(player.getBlockPos()), world.getServer().getPlayerManager().getViewDistance());
                    }
                    // Debug block phase
                    for (int i = 0; i < 16; i++) {
                        if (generator.debug_block_queue.isEmpty()) break;
                        GridGenerator.QueuedBlock block = generator.debug_block_queue.pop();
                        world.setBlockState(block.position, block.state);
                    }
                    // generation phase
                    generator.generateGrid(world);
                }
            }
        });
    }

    public static void onSave() throws IOException {
        ETBMC.LOGGER.info("Closing server and writing data");

        String path = ETBMCData.IS_DEDICATED_SERVER ? "./world/data/backrooms/" : "./data/backrooms/";
        ETBMC.LOGGER.info("Saving backrooms files to {}", path);
        if (!new File(path).mkdirs()) {
            ETBMC.LOGGER.error("Failed to make directory :(");
        }
        for (GridGenerator generator : generator_registry) {
            FileWriter fileWriter = new FileWriter(path+generator.name+".dat");
            fileWriter.write(generator.getBufferString());
            fileWriter.close();
        }
    }

    public static void onLoad(MinecraftServer server) throws IOException {
        register(server);

        ETBMC.LOGGER.info("Staring server and loading data");
        String path = ETBMCData.IS_DEDICATED_SERVER ? "./world/data/backrooms/" : "./data/backrooms/";
        ETBMC.LOGGER.info("Loading backrooms files from {}", path);
        for (GridGenerator generator : generator_registry) {
            if (!Files.exists(Path.of(path+generator.name+".dat"))) { continue; }
            BufferedReader fileReader = new BufferedReader(new FileReader(path+generator.name+".dat"));
            generator.loadBuffer(new String[]{fileReader.readLine(), fileReader.readLine(), fileReader.readLine()});
        }
    }

    public static GridGeneratable[] registerGeneratablePool(String name, GridGeneratable... pool) {
        return pool_registry.put(name, pool);
    }

    public static void registerGenerator(Identifier id) {
        generator_entries.add(id);
    }

    public static GridGenerator registerGenerator(String name, GridGeneratable[] pool, GridBuffer buffer, SeedSupplier seed, int batch_size, RegistryKey<World> dimension_key) {
        GridGenerator generator = new GridGenerator(pool, buffer, seed, batch_size, dimension_key, name);
        generator_registry.add(generator);
        return generator;
    }

    public static GridGenerator registerGenerator(String name, GridGeneratable[] pool, SeedSupplier seed, int batch_size) {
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
