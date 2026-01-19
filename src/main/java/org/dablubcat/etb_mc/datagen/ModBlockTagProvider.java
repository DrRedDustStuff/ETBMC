package org.dablubcat.etb_mc.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.BlockTags;
import org.dablubcat.etb_mc.block.ModBlocks;
import org.dablubcat.etb_mc.atlas.TagAtlas;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends FabricTagProvider.BlockTagProvider {
    public ModBlockTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(RegistryWrapper.WrapperLookup arg) {
        getOrCreateTagBuilder(TagAtlas.Tool.PICKAXE_MINABLE)
                .add(ModBlocks.BACKROOMS_WALL);

        getOrCreateTagBuilder(TagAtlas.Tool.NEEDS_STONE_TOOL)
                .add(ModBlocks.BACKROOMS_WALL);

        getOrCreateTagBuilder(BlockTags.NEEDS_IRON_TOOL);

        getOrCreateTagBuilder(BlockTags.NEEDS_DIAMOND_TOOL);


    }
}
