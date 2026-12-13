package org.dablubcat.etb_mc.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.block.ModBlocks;

public class ModItemGroups {
    public static final ItemGroup ETBMC_ITEM_GROUP = Registry.register(Registries.ITEM_GROUP,
            ETBMC.getId("etb_mc"),
            FabricItemGroup.builder().displayName(Text.translatable("itemgroup.etb_mc.main"))
                    .icon(() -> new ItemStack(ModBlocks.BACKROOMS_WALL))
                    .entries((displayContext, entries) -> {
                        // Backrooms blocks
                        entries.add(ModBlocks.BACKROOMS_CEILING_TILE);
                        entries.add(ModBlocks.BACKROOMS_CEILING_LIGHT);
                        entries.add(ModBlocks.BACKROOMS_WALL);
                        entries.add(ModBlocks.BACKROOMS_CARPET);
                        // Special Backrooms blocks
                        entries.add(ModBlocks.BACKROOMS_PITFALLS);
                        entries.add(ModBlocks.NOCLIP_BLOCK);

                        // Backrooms Items
                        entries.add(ModItems.WALLPAPER_ITEM);


                        // Poolrooms Blocks
                        entries.add(ModBlocks.POOLROOMS_TILES);
                    })
                    .build());

    public static final RegistryKey<ItemGroup> ETBMC_ITEM_GROUP_KEY = Registries.ITEM_GROUP.getKey(ETBMC_ITEM_GROUP).get();

    public static void register() {

    }
}
