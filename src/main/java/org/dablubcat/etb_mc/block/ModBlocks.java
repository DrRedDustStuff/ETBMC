package org.dablubcat.etb_mc.block;

import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.*;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.block.custom.*;

import java.util.function.ToIntFunction;

public class ModBlocks {
    private static final Item.Settings ITEM_SETTINGS = new Item.Settings();

    public static final AbstractBlock.Settings BACKROOMS_WOODEN_BLOCK_SETTINGS = AbstractBlock.Settings.create()
            .sounds(Blocks.OAK_PLANKS.getDefaultState().getSoundGroup())
            .strength(2.0F, 3.0F)
            .mapColor(MapColor.PALE_YELLOW)
            .requiresTool();
    public static final AbstractBlock.Settings BACKROOMS_STONE_BLOCK_SETTINGS = AbstractBlock.Settings.create()
            .sounds(Blocks.SMOOTH_STONE.getDefaultState().getSoundGroup())
            .strength(4f, 6f)
            .mapColor(MapColor.PALE_YELLOW)
            .requiresTool();

    public static final Block BACKROOMS_WALL = registerBlock("backrooms_wall", new BackroomsWallBlock(BACKROOMS_WOODEN_BLOCK_SETTINGS));

    public static final Block BACKROOMS_CARPET = registerBlock("backrooms_carpet", new BackroomsBlock(
            AbstractBlock.Settings.create()
                    .sounds(Blocks.WHITE_WOOL.getDefaultState().getSoundGroup())
                    .strength(1f)
                    .mapColor(MapColor.PALE_YELLOW)
    ));
    public static final Block BACKROOMS_PITFALLS = registerBlock("backrooms_pitfalls", new BackroomsPitfallsBlock(AbstractBlock.Settings.copy(BACKROOMS_CARPET)));

    public static final Block BACKROOMS_CEILING_TILE = registerBlock("backrooms_ceiling_tile", new BackroomsBlock(BACKROOMS_STONE_BLOCK_SETTINGS));
    public static final Block BACKROOMS_CEILING_LIGHT = registerBlock("backrooms_ceiling_light", new BackroomsBlock(BACKROOMS_STONE_BLOCK_SETTINGS.luminance(state -> 15)));

    public static void register() {
        ETBMC.LOGGER.info("Registering blocks for" + ETBMC.MOD_ID);
    }

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, ETBMC.getId(name), block);
    }

    private static Item registerBlockItem(String name, Block block) {
        return Registry.register(Registries.ITEM, ETBMC.getId(name),
                new BlockItem(block, ITEM_SETTINGS));
    }
}
