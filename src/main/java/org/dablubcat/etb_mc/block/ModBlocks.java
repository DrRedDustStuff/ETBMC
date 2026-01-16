package org.dablubcat.etb_mc.block;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.block.custom.*;

public class ModBlocks {
    public static final FabricBlockSettings BACKROOMS_BLOCK_SETTINGS = FabricBlockSettings.create()
            .sounds(Blocks.OAK_PLANKS
                    .getSoundGroup(Blocks.OAK_PLANKS
                            .getDefaultState()))
            .strength(2.0F, 3.0F)
            .mapColor(MapColor.PALE_YELLOW);

    public static final Block BACKROOMS_WALL_BOTTOM = registerBlock("backrooms_wall_bottom", new BackroomsBlock(BACKROOMS_BLOCK_SETTINGS));

    public static void register() {
        ETBMC.LOGGER.info("Registering blocks for" + ETBMC.MOD_ID);
    }

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, new Identifier(ETBMC.MOD_ID, name), block);
    }
    private static Item registerBlockItem(String name, Block block) {
        return Registry.register(Registries.ITEM, new Identifier(ETBMC.MOD_ID, name),
                new BlockItem(block, new FabricItemSettings()));
    }
}
