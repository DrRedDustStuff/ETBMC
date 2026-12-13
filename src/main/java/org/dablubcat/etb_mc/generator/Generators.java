package org.dablubcat.etb_mc.generator;

import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.block.ModBlocks;
import org.dablubcat.etb_mc.generator.custom.PoolroomsGenerator;
import org.dablubcat.etb_mc.util.ETBMCRegistries;
import org.dablubcat.etb_mc.world.dimension.ModDimensions;
import org.dablubcat.etb_mc.world.generator.Generator;
import org.dablubcat.etb_mc.generator.custom.LobbyGenerator;
import org.dablubcat.etb_mc.world.generator.properties.GeneratorBlockPool;
import org.dablubcat.etb_mc.world.generator.properties.GeneratorStructure;
import org.dablubcat.etb_mc.world.generator.properties.GeneratorStructures;

public final class Generators {
    public static final Generator LOBBY_GENERATOR = registerGenerator("lobby", new LobbyGenerator(
            1,
            ModDimensions.BACKROOMS_LEVEL_KEY,
            GeneratorBlockPool.create()
                    .add("floor_block",        ModBlocks.BACKROOMS_CARPET      .getDefaultState())
                    .add("wall_block",         ModBlocks.BACKROOMS_WALL        .getDefaultState())
                    .add("ceiling_block",      ModBlocks.BACKROOMS_CEILING_TILE.getDefaultState())
                    .add("ceiling_light_block",ModBlocks.BACKROOMS_CEILING_LIGHT.getDefaultState()),
            GeneratorStructures.create()
                    .add("pitfalls", GeneratorStructure.create(ETBMC.getId("pitfalls"), 32,32, -18, 1.0f, true, false))
    ));

    public static final Generator POOLROOMS_GENERATOR = registerGenerator("poolrooms", new PoolroomsGenerator(
            1,
            ModDimensions.POOLROOMS_LEVEL_KEY
    ));

    private static Generator registerGenerator(String id, Generator generator) {
        return ETBMCRegistries.register(ETBMCRegistries.GENERATOR, ETBMC.getId(id), generator);
    }

    public static void register() {
    }
}
