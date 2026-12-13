package org.dablubcat.etb_mc.item;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.dablubcat.etb_mc.ETBMC;

public class ModItems {
    public static final Item.Settings DEFAULT_SETTINGS = new Item.Settings();

    public static final Item WALLPAPER_ITEM = registerItem("wallpaper_item", new Item(DEFAULT_SETTINGS));
    public static final Item CAPIBARRA_ITEM = registerItem("capibarra_item", new Item(DEFAULT_SETTINGS));

    public static void register() {
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, ETBMC.getId(name), item);
    }
}
