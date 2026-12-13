package org.dablubcat.etb_mc.datagen.language_providers;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.registry.RegistryWrapper;
import org.dablubcat.etb_mc.block.ModBlocks;
import org.dablubcat.etb_mc.item.ModItemGroups;
import org.dablubcat.etb_mc.item.ModItems;

import java.util.concurrent.CompletableFuture;

public class ModENProvider extends FabricLanguageProvider {
    public ModENProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(dataOutput, "en_us", registryLookup);
    }

    public void generateItemTranslations(TranslationBuilder builder) {
        builder.add(ModItems.WALLPAPER_ITEM, "Torn Wallpaper");
    }

    public void generateBlockTranslations(TranslationBuilder builder) {
        builder.add(ModBlocks.BACKROOMS_WALL, "Backrooms Wall");
        builder.add(ModBlocks.BACKROOMS_CARPET, "Backrooms Carpet");
        builder.add(ModBlocks.BACKROOMS_PITFALLS, "Pitfalls Block");
        builder.add(ModBlocks.BACKROOMS_CEILING_TILE, "Ceiling Tile");
        builder.add(ModBlocks.BACKROOMS_CEILING_LIGHT, "Ceiling Light");

        builder.add(ModBlocks.POOLROOMS_TILES, "Poolrooms Tiles");
    }

    public void generateMiscTranslations(TranslationBuilder builder) {
        builder.add(ModItemGroups.ETBMC_ITEM_GROUP_KEY, "Escape the Backrooms");
        builder.add("command.etb_mc.showcase_text", "Showcase set to {}");
        builder.add("sounds.etb_mc.backrooms_light_noise", "Light hum");
    }

    @Override
    public void generateTranslations(RegistryWrapper.WrapperLookup lookup, TranslationBuilder builder) {
        generateItemTranslations(builder);
        generateBlockTranslations(builder);
        generateMiscTranslations(builder);
    }
}
