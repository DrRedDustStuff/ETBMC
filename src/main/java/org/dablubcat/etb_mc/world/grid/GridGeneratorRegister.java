package org.dablubcat.etb_mc.world.grid;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.ETBMCData;
import org.dablubcat.etb_mc.world.dimension.ModDimensions;
import org.dablubcat.etb_mc.world.grid.structures.GridPath;
import org.dablubcat.etb_mc.world.grid.structures.GridStackingStructure;
import org.dablubcat.etb_mc.world.grid.structures.GridStructure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Optional;

public final class GridGeneratorRegister {
    // Misc first because we like it like that yeah oh hell yeah omg frfr so good bro i like it its soo good i could write a song about it!
    private static final class StructureLoading {
        public static final Logger LOGGER = LoggerFactory.getLogger(ETBMC.MOD_NAME + "/StructureLoading");
        public static final Logger FAILSAVE_LOGGER = LoggerFactory.getLogger(ETBMC.MOD_NAME + "/StructureLoading/FailSave");
    }

    // constants
    public static final float IMPOSSIBLE = 0f;
    public static final float VERY_LIKELY = 100f;

    public static final ArrayList<GridGenerator> generator_registry = new ArrayList<>();

    public static final GridGeneratable[] BACKROOMS_POOL = {
            path("backrooms_path_debug", IMPOSSIBLE),
            path("backrooms_path_1", 15f),

            structure("backrooms_structure_1", 2,2, 12f),

            // stackingStructure("backrooms_pillars", 1, 1, 5, 5, 6f),

            structure("backrooms_pitfalls",  4,4, -11,0.2f),
            structure("backrooms_pitfalls_bottom", 4, 4, 0.4f)
    };
    public static final GridGenerator BACKROOMS_GENERATOR = registerGenerator("backrooms", BACKROOMS_POOL, 1, 1);

    private static void loadData(MinecraftServer server, ResourceManager rm) {
        StructureLoading.LOGGER.info("Loading server world! starting structure loading");

        StructureTemplateManager stm = server.getStructureTemplateManager();

        for (GridGenerator generator : generator_registry) {
            StructureLoading.LOGGER.info("loading structures for generator {}", generator.name);
            for (GridGeneratable generatable : generator.pool) {
                Optional<StructureTemplate> template = stm.getTemplate(generatable.structure);
                StructureLoading.LOGGER.info("- trying to load '{}' for generator {}", generatable.structure, generator.name);
                if (template.isEmpty()) {
                    if (failSave(generatable, rm, stm)) {
                        StructureLoading.FAILSAVE_LOGGER.error("Failed to do failsafe! structure will not be loaded");
                        generatable.structureTemplate = null;
                    } else {
                        StructureLoading.FAILSAVE_LOGGER.info("Succeeded to do fail-save");
                    }
                } else {
                    generatable.structureTemplate = template.get();
                }
            }
        }
    }

    private static boolean failSave(GridGeneratable generatable, ResourceManager rm, StructureTemplateManager stm) {
        StructureLoading.LOGGER.error("- Failed to load structure '{}', template is empty",
                generatable.structure);
        StructureLoading.FAILSAVE_LOGGER.info("- trying fail-save");
        Identifier id = Identifier.of(generatable.structure.getNamespace(), "structures/"+ generatable.structure.getPath() +".nbt");
        try {
            Optional<Resource> resource = rm.getResource(id);
            if (resource.isEmpty()) {
                StructureLoading.FAILSAVE_LOGGER.error("- Resource not found :(");
                return true;
            }
            InputStream stream = resource.get().getInputStream();

            NbtCompound nbt = NbtIo.readCompressed(stream, NbtSizeTracker.ofUnlimitedBytes());

            generatable.structureTemplate = stm.createTemplate(nbt);
            return false;
        } catch (IOException e) {
            StructureLoading.FAILSAVE_LOGGER.warn("- could not find file");
            generatable.structureTemplate = null;
            return true;
        }

    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> loadData(server, server.getResourceManager()));

        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, rm, success) -> {
            if (!success) return;
            loadData(server, rm);
        });

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (GridGenerator generator : generator_registry) {
                if (ModDimensions.isMyDimension(world, generator.DIMENSION_KEY)) {
                    // Chunk adding phase
                    for (ServerPlayerEntity player : world.getPlayers()) {
                        generator.addSurroundingChunks(world, world.getWorldChunk(player.getBlockPos()), world.getServer().getPlayerManager().getViewDistance());
                    }
                    // Debug block phase
                    if (!generator.debug_block_queue.isEmpty()) {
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
