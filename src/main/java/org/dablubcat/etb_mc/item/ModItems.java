package org.dablubcat.etb_mc.item;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.dablubcat.etb_mc.ETBMC;

public class ModItems {
    public static final FabricItemSettings DEFAULT_SETTINGS = new FabricItemSettings();

    public static final Item WALLPAPER_ITEM = registerItem("wallpaper_item", new Item(new FabricItemSettings()));

    public static void register() {
        ETBMC.LOGGER.info("Registering items for " + ETBMC.MOD_ID);
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(ETBMC.MOD_ID, name), item);
    }


}
