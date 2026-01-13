package org.dablubcat.etb_mc.block;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.dablubcat.etb_mc.ETBMC;

public class ModBlocks {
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
