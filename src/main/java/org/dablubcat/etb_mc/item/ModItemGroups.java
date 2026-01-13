package org.dablubcat.etb_mc.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.dablubcat.etb_mc.ETBMC;

public class ModItemGroups {
    public static final ItemGroup BLUBCATS_FURNITURE = Registry.register(Registries.ITEM_GROUP,
            new Identifier(ETBMC.MOD_ID, "etb_mc"),
            FabricItemGroup.builder().displayName(Text.translatable("itemgroup.etb_mc.main"))
                    .icon(() -> new ItemStack(Blocks.STRIPPED_BIRCH_LOG))
                    .entries((displayContext, entries) -> {
                        entries.add(Items.DIAMOND);
                    })
                    .build());

    public static void register() {

    }
}
